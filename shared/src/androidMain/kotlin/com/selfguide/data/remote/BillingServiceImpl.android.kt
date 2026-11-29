package com.selfguide.data.remote

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails as AndroidProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.queryProductDetails
import com.selfguide.domain.model.ProductType
import com.selfguide.domain.repository.BillingService
import kotlinx.coroutines.flow.MutableStateFlow
import com.selfguide.domain.model.ProductDetails as CommonProductDetails

/** Activity that hosts the checkout; set by MainActivity, since the Koin context is the Application. */
object BillingActivityHolder {
    var activity: Activity? = null
}

actual class BillingServiceImpl(
    private val context: Context
) : BillingService, PurchasesUpdatedListener {

    private val billingClient: BillingClient = BillingClient.newBuilder(context)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .build()

    private val _products = MutableStateFlow<List<AndroidProductDetails>>(emptyList())

    init {
        startConnection()
    }

    private fun startConnection() {
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                }
            }

            override fun onBillingServiceDisconnected() {
            }
        })
    }

    actual override suspend fun getAvailableProducts(): List<CommonProductDetails> {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId("cidade_unica")
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build(),
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId("passe_vitalicio")
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                )
            )
            .build()

        val result = billingClient.queryProductDetails(params)
        val details = result.productDetailsList ?: emptyList()
        _products.value = details
        return details.map { it.toCommon() }
    }

    actual override suspend fun startInAppPurchase(
        productId: String,
        onResult: (success: Boolean, error: String?) -> Unit
    ) {
        val productDetailsList = _products.value
        val product = productDetailsList.find { it.productId == productId }
            ?: run {
                onResult(false, "Product not found")
                return
            }

        val activity = BillingActivityHolder.activity
            ?: run {
                onResult(false, "No Activity available")
                return
            }

        val billingParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(product)
                        .build()
                )
            )
            .build()

        val billingResult = billingClient.launchBillingFlow(activity, billingParams)
        if (billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
            onResult(false, "Error opening checkout: ${billingResult.debugMessage}")
        }
    }

    actual override fun finalizePurchase(purchaseToken: String) {
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchaseToken)
            .build()
        billingClient.acknowledgePurchase(params) {}
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?
    ) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (purchase in purchases) {
                finalizePurchase(purchase.purchaseToken)
            }
        } else if (billingResult.responseCode == BillingClient.BillingResponseCode.USER_CANCELED) {
        }
    }

    actual override fun dispose() {
        billingClient.endConnection()
    }

    private fun AndroidProductDetails.toCommon(): CommonProductDetails {
        val priceStr = oneTimePurchaseOfferDetails?.formattedPrice
            ?: subscriptionOfferDetails?.firstOrNull()?.pricingPhases?.pricingPhaseList?.firstOrNull()?.formattedPrice
            ?: ""

        return CommonProductDetails(
            productId = productId,
            name = title,
            description = description,
            price = priceStr,
            type = when (productId) {
                "cidade_unica" -> ProductType.IAP_CITY
                "passe_vitalicio" -> ProductType.IAP_LIFETIME
                else -> ProductType.IAP_CITY
            }
        )
    }
}
