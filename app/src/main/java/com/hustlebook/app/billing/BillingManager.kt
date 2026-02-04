package com.hustlebook.app.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.BillingFlowParams.ProductDetailsParams

class BillingManager(private val context: Context) {

    private val billingClient: BillingClient = BillingClient.newBuilder(context)
        .setListener { _, purchases ->
            purchases?.forEach {
                if (it.purchaseState == Purchase.PurchaseState.PURCHASED) {
                    ProAccess.setPro(true)
                }
            }
        }
        .enablePendingPurchases()
        .build()

    fun connect(onReady: () -> Unit) {
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    onReady()
                }
            }
            override fun onBillingServiceDisconnected() {}
        })
    }

    fun launchPurchase(activity: Activity, productId: String, onResult: (Boolean) -> Unit) {
        val productList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(productId)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        )
        val params = QueryProductDetailsParams.newBuilder().setProductList(productList).build()

        billingClient.queryProductDetailsAsync(params) { result, productDetailsList ->
            if (result.responseCode != BillingClient.BillingResponseCode.OK || productDetailsList.isNullOrEmpty()) {
                onResult(false)
                return@queryProductDetailsAsync
            }
            val product = productDetailsList.first()
            val offerToken = product.subscriptionOfferDetails?.firstOrNull()?.offerToken ?: run {
                onResult(false)
                return@queryProductDetailsAsync
            }
            val productDetailsParamsList = listOf(
                ProductDetailsParams.newBuilder()
                    .setProductDetails(product)
                    .setOfferToken(offerToken)
                    .build()
            )
            val flowParams = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(productDetailsParamsList)
                .build()
            val billingResult = billingClient.launchBillingFlow(activity, flowParams)
            onResult(billingResult.responseCode == BillingClient.BillingResponseCode.OK)
        }
    }
}
