package com.hustlebook.app

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import java.util.Locale
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.hustlebook.app.data.AppPreferences
import com.hustlebook.app.ui.onboarding.OnboardingScreen
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hustlebook.app.ai.ReceiptScanner
import com.hustlebook.app.ai.VoiceParser
import com.hustlebook.app.billing.BillingManager
import com.hustlebook.app.billing.ProAccess
import com.hustlebook.app.ui.theme.HustleBookTheme
import com.hustlebook.app.ui.MainViewModel
import com.hustlebook.app.ui.add.AddEntryScreen
import com.hustlebook.app.ui.home.HomeScreen
import com.hustlebook.app.ui.paywall.PaywallScreen
import com.hustlebook.app.ui.summary.SummaryScreen
import com.hustlebook.app.ui.history.HistoryScreen
import com.hustlebook.app.ui.lock.LockScreen
import com.hustlebook.app.ui.recurring.RecurringScreen
import com.hustlebook.app.ui.lock.SetPinScreen
import com.hustlebook.app.ui.settings.AccountScreen
import com.hustlebook.app.ui.settings.SettingsScreen
import com.hustlebook.app.security.PinLockManager
import com.hustlebook.app.utils.ExportHelper
import com.hustlebook.app.utils.InviteHelper
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        AppPreferences.init(newBase)
        val lang = AppPreferences.getLanguage(newBase)
        val locale = Locale(lang)
        val config = Configuration(newBase.resources.configuration)
        config.setLocale(locale)
        super.attachBaseContext(newBase.createConfigurationContext(config))
    }

    private val voiceParser = VoiceParser()
    private val receiptScanner = ReceiptScanner()
    private lateinit var billingManager: BillingManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        billingManager = BillingManager(this)
        billingManager.connect { }

        setContent {
            val viewModel: MainViewModel = viewModel()
            val state by viewModel.uiState.collectAsState()
            val darkTheme = when (state.theme) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }
            HustleBookTheme(darkTheme = darkTheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val activity = this@MainActivity
                    var showOnboarding by remember {
                        mutableStateOf(!AppPreferences.isOnboardingDone(activity))
                    }
                    if (showOnboarding) {
                        OnboardingScreen(onFinish = {
                            AppPreferences.setOnboardingDone()
                            showOnboarding = false
                        })
                    } else if (PinLockManager.isPinSet(activity) && state.lockedForPin) {
                        LockScreen(
                            onVerify = { PinLockManager.verifyPin(activity, it) },
                            onUnlocked = { viewModel.setUnlockedForPin() }
                        )
                    } else {
                        val snackbarHostState = remember { SnackbarHostState() }
                        Scaffold(
                            snackbarHost = { SnackbarHost(snackbarHostState) }
                        ) { innerPadding ->
                            Box(Modifier.padding(innerPadding)) {
                                val navController = rememberNavController()
                                LaunchedEffect(state.lastAddedId, state.lastAddedAmount, state.currencySymbol) {
                                    val id = state.lastAddedId
                                    val amount = state.lastAddedAmount
                                    val currency = state.currencySymbol
                                    if (id != null && amount != null) {
                                        val result = snackbarHostState.showSnackbar(
                                            message = "Added $currency ${"%.2f".format(amount)}",
                                            actionLabel = "Undo",
                                            duration = SnackbarDuration.Short
                                        )
                                        if (result == SnackbarResult.ActionPerformed) {
                                            viewModel.deleteTransaction(id)
                                        }
                                        viewModel.clearLastAdded()
                                    }
                                }
                                val speechLauncher = rememberLauncherForActivityResult(
                        ActivityResultContracts.StartActivityForResult()
                    ) { result ->
                        val data = result.data
                        if (result.resultCode == RESULT_OK && data != null) {
                            val results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                            results?.firstOrNull()?.let { text ->
                                val tx = voiceParser.parse(text)
                                viewModel.setPendingTransaction(tx)
                                navController.navigate("add")
                            }
                        }
                    }

                    val activity = this@MainActivity
                    val imagePicker = rememberLauncherForActivityResult(
                        ActivityResultContracts.GetContent()
                    ) { uri: Uri? ->
                        uri?.let { activity.processImageUri(it, viewModel, navController) }
                    }
                                val restorePicker = rememberLauncherForActivityResult(
                                    ActivityResultContracts.OpenDocument()
                                ) { uri: Uri? ->
                                    uri?.let { viewModel.restoreFromUri(activity, it) }
                                }

                                NavHost(
                                    navController = navController,
                                    startDestination = "home"
                                ) {
                        composable("home") {
                            HomeScreen(
                                greeting = state.greeting,
                                summary = state.summary,
                                recent = state.recent,
                                monthLabel = state.monthLabel,
                                currencySymbol = state.currencySymbol,
                                onVoiceAdd = {
                                    if (ProAccess.hasPro(activity)) {
                                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        }
                                        speechLauncher.launch(intent)
                                    } else {
                                        navController.navigate("paywall")
                                    }
                                },
                                onScanReceipt = {
                                    if (ProAccess.hasPro(activity)) {
                                        imagePicker.launch("image/*")
                                    } else {
                                        navController.navigate("paywall")
                                    }
                                },
                                onManualAdd = {
                                    viewModel.setPendingTransaction(null)
                                    navController.navigate("add")
                                },
                                onViewHistory = { navController.navigate("history") },
                                onShareSummary = {
                                    viewModel.loadData()
                                    navController.navigate("summary")
                                },
                                onSettings = { navController.navigate("settings") },
                                onInvite = { InviteHelper.shareApp(activity) },
                                onRecurring = { navController.navigate("recurring") }
                            )
                        }
                        composable("add") {
                            AddEntryScreen(
                                prefilled = state.pendingTransaction,
                                categories = state.categories,
                                currencySymbol = state.currencySymbol,
                                onSave = { tx, repeat -> viewModel.saveTransaction(tx, repeat) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("paywall") {
                            PaywallScreen(
                                onMonthly = {
                                    billingManager.launchPurchase(activity, "bizassist_pro_monthly") { }
                                },
                                onAnnual = {
                                    billingManager.launchPurchase(activity, "bizassist_pro_annual") { }
                                },
                                onClose = { navController.popBackStack() }
                            )
                        }
                        composable("summary") {
                            androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.loadData(); viewModel.setSummaryToThisMonth() }
                            SummaryScreen(
                                summary = state.summary,
                                monthLabel = state.monthLabel,
                                estimatedTax = viewModel.estimatedTax(),
                                currencySymbol = state.currencySymbol,
                                onShare = { viewModel.shareSummary(activity) },
                                onThisMonth = { viewModel.setSummaryToThisMonth() },
                                onLastMonth = { viewModel.setSummaryToLastMonth() },
                                onExportCsv = {
                                    viewModel.exportCsv(activity)?.let { uri ->
                                        ExportHelper.shareFile(activity, uri, "text/csv", "Export CSV")
                                    }
                                },
                                onExportPdf = {
                                    viewModel.exportPdf(activity)?.let { uri ->
                                        ExportHelper.shareFile(activity, uri, "application/pdf", "Export PDF")
                                    }
                                }
                            )
                        }
                        composable("recurring") {
                            androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.loadRecurringTemplates() }
                            RecurringScreen(
                                templates = state.recurringTemplates,
                                currencySymbol = state.currencySymbol,
                                onBack = { navController.popBackStack() },
                                onAddNow = { viewModel.createTransactionFromTemplate(it) },
                                onDelete = { viewModel.deleteRecurringTemplate(it) }
                            )
                        }
                        composable("history") {
                            androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.loadData() }
                            HistoryScreen(
                                transactions = state.allTransactions,
                                currencySymbol = state.currencySymbol,
                                onBack = { navController.popBackStack() },
                                onEdit = { tx -> viewModel.setPendingTransaction(tx); navController.navigate("add") },
                                onDelete = { viewModel.deleteTransaction(it) }
                            )
                        }
                        composable("settings") {
                            androidx.compose.runtime.LaunchedEffect(Unit) { viewModel.loadCategories(); viewModel.loadPreferences() }
                            SettingsScreen(
                                currencySymbol = state.currencySymbol,
                                countryCode = state.countryCode,
                                theme = state.theme,
                                categories = state.categories,
                                restoreSuccess = state.restoreSuccess,
                                onBack = { viewModel.clearRestoreResult(); navController.popBackStack() },
                                onCurrencySelect = { symbol, code -> viewModel.setCurrency(symbol, code) },
                                onCountrySelect = { viewModel.setCountryCode(it) },
                                onThemeSelect = { viewModel.setTheme(it) },
                                onAddCategory = { name, type -> viewModel.addCategory(name, type) },
                                onBackup = {
                                    val json = viewModel.backupToJson(activity)
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, json)
                                        putExtra(Intent.EXTRA_TITLE, "hustlebook_backup.json")
                                    }
                                    activity.startActivity(Intent.createChooser(intent, "Save backup"))
                                },
                                onRestore = { restorePicker.launch(arrayOf("*/*")) },
                                onClearRestoreResult = { viewModel.clearRestoreResult() },
                                onInvite = { InviteHelper.shareApp(activity) },
                                pinIsSet = PinLockManager.isPinSet(activity),
                                onNavigateSetPin = { navController.navigate("setPin") },
                                onNavigateDisablePin = { navController.navigate("disablePin") },
                                languageCode = state.languageCode,
                                onLanguageSelect = { code ->
                                    viewModel.setLanguage(code)
                                    activity.recreate()
                                },
                                lifeOpsLoggedIn = state.lifeOpsLoggedIn,
                                lifeOpsEmail = state.lifeOpsEmail,
                                onNavigateAccount = { navController.navigate("account") },
                                onSignOutLifeOps = { viewModel.signOutLifeOps() }
                            )
                        }
                        composable("account") {
                            AccountScreen(
                                onSuccess = {
                                    viewModel.refreshLifeOpsAuth()
                                    navController.popBackStack()
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("setPin") {
                            SetPinScreen(
                                onSetPin = { pin -> PinLockManager.setPin(activity, pin) },
                                onPinSet = { navController.popBackStack() },
                                onCancel = { navController.popBackStack() }
                            )
                        }
                        composable("disablePin") {
                            LockScreen(
                                onVerify = { PinLockManager.verifyPin(activity, it) },
                                onUnlocked = {
                                    PinLockManager.clearPin(activity)
                                    navController.popBackStack()
                                }
                            )
                        }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        if (::billingManager.isInitialized && PinLockManager.isPinSet(this)) {
            val vm = androidx.lifecycle.ViewModelProvider(this)[MainViewModel::class.java]
            vm.setLockedForPin()
        }
    }

    fun processImageUri(uri: Uri, viewModel: MainViewModel, navController: androidx.navigation.NavController) {
        try {
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            val inputStream = contentResolver.openInputStream(uri)
            val bitmap = android.graphics.BitmapFactory.decodeStream(inputStream)
            inputStream?.close()
            val image = InputImage.fromBitmap(bitmap, 0)
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    val tx = receiptScanner.parse(visionText.text)
                    viewModel.setPendingTransaction(tx)
                    navController.navigate("add") {
                        popUpTo("home") { inclusive = false }
                    }
                }
        } catch (_: Exception) { }
    }
}
