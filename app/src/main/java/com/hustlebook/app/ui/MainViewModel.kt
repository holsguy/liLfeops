package com.hustlebook.app.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hustlebook.app.ai.TaxCalculator
import com.hustlebook.app.billing.ProAccess
import com.hustlebook.app.data.AppDatabase
import com.hustlebook.app.data.AppPreferences
import com.hustlebook.app.data.CategoryRepository
import com.hustlebook.app.data.MonthlySummary
import com.hustlebook.app.data.RecurringTemplateRepository
import com.hustlebook.app.data.TransactionRepository
import com.hustlebook.app.data.entity.CategoryEntity
import com.hustlebook.app.data.entity.RecurringTemplateEntity
import com.hustlebook.app.data.entity.TransactionEntity
import com.hustlebook.app.utils.BackupRestoreHelper
import com.hustlebook.app.utils.ExportHelper
import com.hustlebook.app.utils.ShareHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

data class MainUiState(
    val greeting: String = "Good morning 👋",
    val summary: MonthlySummary = MonthlySummary(),
    val recent: List<TransactionEntity> = emptyList(),
    val allTransactions: List<TransactionEntity> = emptyList(),
    val monthLabel: String = "",
    val summaryRangeStart: Long = 0L,
    val summaryRangeEnd: Long = 0L,
    val pendingTransaction: TransactionEntity? = null,
    val countryCode: String = "ZA",
    val currencySymbol: String = "R",
    val categories: List<CategoryEntity> = emptyList(),
    val restoreSuccess: Boolean? = null,
    val lastAddedId: Int? = null,
    val lastAddedAmount: Double? = null,
    val theme: String = "system", // "light" | "dark" | "system"
    val lockedForPin: Boolean = true,
    val recurringTemplates: List<RecurringTemplateEntity> = emptyList(),
    val languageCode: String = "en",
    val lifeOpsLoggedIn: Boolean = false,
    val lifeOpsEmail: String? = null,
    val lifeOpsSyncMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.build(application)
    private val repo = TransactionRepository(db.transactionDao())
    private val categoryRepo = CategoryRepository(db.categoryDao())
    private val recurringRepo = RecurringTemplateRepository(db.recurringTemplateDao())
    private val taxCalculator = TaxCalculator()

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState = _uiState.asStateFlow()

    fun setLockedForPin() {
        _uiState.update { it.copy(lockedForPin = true) }
    }

    fun setUnlockedForPin() {
        _uiState.update { it.copy(lockedForPin = false) }
    }

    init {
        ProAccess.init(application)
        AppPreferences.init(application)
        loadPreferences() // load theme/currency/country first
        refreshLifeOpsAuth()
        viewModelScope.launch {
            categoryRepo.seedDefaultsIfEmpty()
        }
        loadData()
        loadCategories()
        loadRecurringTemplates()
    }

    fun refreshLifeOpsAuth() {
        _uiState.update {
            it.copy(
                lifeOpsLoggedIn = AppPreferences.isLoggedIn(),
                lifeOpsEmail = AppPreferences.getUserEmail()
            )
        }
    }

    fun signOutLifeOps() {
        com.hustlebook.app.api.AuthRepository(application).logout()
        refreshLifeOpsAuth()
    }

    fun loadPreferences() {
        val ctx = getApplication<Application>()
        _uiState.update {
            it.copy(
                currencySymbol = AppPreferences.getCurrencySymbol(ctx),
                countryCode = AppPreferences.getCountryCode(ctx),
                theme = AppPreferences.getTheme(ctx),
                languageCode = AppPreferences.getLanguage(ctx)
            )
        }
    }

    fun setTheme(value: String) {
        AppPreferences.setTheme(value)
        _uiState.update { it.copy(theme = value) }
    }

    fun loadCategories() {
        viewModelScope.launch {
            val list = categoryRepo.getAll()
            _uiState.update { it.copy(categories = list) }
        }
    }

    fun loadData() {
        viewModelScope.launch {
            loadSummaryForRange(currentMonthStart(), System.currentTimeMillis())
            val recent = repo.recent()
            val all = repo.all()
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val greeting = when {
                hour < 12 -> "Good morning 👋"
                hour < 18 -> "Good afternoon 👋"
                else -> "Good evening 👋"
            }
            _uiState.update {
                it.copy(
                    greeting = greeting,
                    recent = recent,
                    allTransactions = all
                )
            }
        }
    }

    private fun currentMonthStart(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun loadSummaryForRange(start: Long, end: Long) {
        viewModelScope.launch {
            val summary = repo.monthlySummary(start, end)
            val cal = Calendar.getInstance().apply { timeInMillis = start }
            val label = java.text.SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
            _uiState.update {
                it.copy(
                    summary = summary,
                    monthLabel = label,
                    summaryRangeStart = start,
                    summaryRangeEnd = end
                )
            }
        }
    }

    fun setSummaryToThisMonth() {
        loadSummaryForRange(currentMonthStart(), System.currentTimeMillis())
    }

    fun setSummaryToLastMonth() {
        val cal = Calendar.getInstance()
        cal.add(Calendar.MONTH, -1)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        cal.add(Calendar.MONTH, 1)
        cal.add(Calendar.MILLISECOND, -1)
        val end = cal.timeInMillis
        loadSummaryForRange(start, end)
    }

    fun setPendingTransaction(tx: TransactionEntity?) {
        _uiState.update { it.copy(pendingTransaction = tx) }
    }

    fun saveTransaction(tx: TransactionEntity, repeatMonthly: Boolean = false) {
        viewModelScope.launch {
            if (tx.id > 0) {
                repo.update(tx)
                setPendingTransaction(null)
                loadData()
            } else {
                val id = repo.insert(tx).toInt()
                if (repeatMonthly) {
                    val day = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_MONTH).coerceIn(1, 28)
                    recurringRepo.insert(
                        RecurringTemplateEntity(
                            type = tx.type,
                            amount = tx.amount,
                            category = tx.category,
                            description = tx.description,
                            customerName = tx.customerName,
                            dayOfMonth = day
                        )
                    )
                    loadRecurringTemplates()
                }
                setPendingTransaction(null)
                loadData()
                _uiState.update {
                    it.copy(lastAddedId = id, lastAddedAmount = tx.amount)
                }
            }
        }
    }

    fun loadRecurringTemplates() {
        viewModelScope.launch {
            val list = recurringRepo.getAll()
            _uiState.update { it.copy(recurringTemplates = list) }
        }
    }

    fun deleteRecurringTemplate(id: Int) {
        viewModelScope.launch {
            recurringRepo.deleteById(id)
            loadRecurringTemplates()
        }
    }

    fun createTransactionFromTemplate(template: RecurringTemplateEntity) {
        viewModelScope.launch {
            val tx = TransactionEntity(
                type = template.type,
                amount = template.amount,
                category = template.category,
                description = template.description,
                customerName = template.customerName,
                timestamp = System.currentTimeMillis()
            )
            repo.insert(tx)
            loadData()
        }
    }

    fun clearLastAdded() {
        _uiState.update { it.copy(lastAddedId = null, lastAddedAmount = null) }
    }

    fun deleteTransaction(id: Int) {
        viewModelScope.launch {
            repo.deleteById(id)
            setPendingTransaction(null)
            loadData()
        }
    }

    fun addCategory(name: String, type: String) {
        viewModelScope.launch {
            categoryRepo.insert(CategoryEntity(name = name, type = type))
            loadCategories()
        }
    }

    fun shareSummary(context: Context) {
        val state = _uiState.value
        ShareHelper.shareSummary(context, state.summary, state.monthLabel, state.currencySymbol)
    }

    fun estimatedTax(): Double {
        val state = _uiState.value
        return taxCalculator.estimate(state.countryCode, state.summary.profit)
    }

    fun setCountryCode(code: String) {
        AppPreferences.setCountryCode(code)
        _uiState.update { it.copy(countryCode = code) }
    }

    fun setCurrency(symbol: String, code: String) {
        AppPreferences.setCurrency(symbol, code)
        _uiState.update { it.copy(currencySymbol = symbol) }
    }

    fun setLanguage(code: String) {
        AppPreferences.setLanguage(code)
        _uiState.update { it.copy(languageCode = code) }
    }

    fun getTransactionsInCurrentRange(): List<TransactionEntity> {
        val state = _uiState.value
        return state.allTransactions.filter {
            it.timestamp in state.summaryRangeStart..state.summaryRangeEnd
        }.sortedByDescending { it.timestamp }
    }

    fun exportCsv(context: Context): Uri? {
        val state = _uiState.value
        val list = getTransactionsInCurrentRange()
        return ExportHelper.exportToCsv(context, list, state.monthLabel.replace(" ", "_"), state.currencySymbol)
    }

    fun exportPdf(context: Context): Uri? {
        val state = _uiState.value
        val list = getTransactionsInCurrentRange()
        return ExportHelper.exportToPdf(context, list, state.summary, state.monthLabel.replace(" ", "_"), state.currencySymbol)
    }

    fun backupToJson(context: Context): String {
        val state = _uiState.value
        return BackupRestoreHelper.exportToJson(context, state.allTransactions, state.categories)
    }

    fun restoreFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            val ok = BackupRestoreHelper.restoreFromUri(context, uri, db.transactionDao())
            _uiState.update { it.copy(restoreSuccess = ok) }
            if (ok) loadData()
        }
    }

    fun clearRestoreResult() {
        _uiState.update { it.copy(restoreSuccess = null) }
    }
}
