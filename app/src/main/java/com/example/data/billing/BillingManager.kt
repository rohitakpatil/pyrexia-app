package com.example.data.billing

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ProPlanOption(
    val productId: String,
    val title: String,
    val billingCycle: String,
    val referencePrice: String,
    val productType: String,
    val badge: String? = null,
    val formattedPrice: String? = null
)

sealed interface BillingStatus {
    data object Idle : BillingStatus
    data object Connecting : BillingStatus
    data object Ready : BillingStatus
    data class Unavailable(val reason: String) : BillingStatus
    data class PurchaseActive(val productId: String) : BillingStatus
    data class Error(val message: String) : BillingStatus
}

interface BillingRepository {
    val status: StateFlow<BillingStatus>
    val plans: StateFlow<List<ProPlanOption>>
    fun connect()
    fun launchPurchase(activity: Activity, productId: String)
    fun restorePurchases()
    fun disconnect()
}

/**
 * Production-structured Google Play Billing Library 7.x manager.
 * Replace product IDs below after creating them in Google Play Console,
 * and verify purchase tokens server-side before flipping Firestore planTier to PRO.
 */
class PlayBillingManager(context: Context) : BillingRepository, PurchasesUpdatedListener {

    private val appContext = context.applicationContext
    private val productDetailsMap = mutableMapOf<String, ProductDetails>()

    private val defaultPlans = listOf(
        ProPlanOption(
            productId = SKU_PRO_MONTHLY,
            title = "Pyrexia Pro Monthly",
            billingCycle = "per month",
            referencePrice = "₹299",
            productType = BillingClient.ProductType.SUBS
        ),
        ProPlanOption(
            productId = SKU_PRO_YEARLY,
            title = "Pyrexia Pro Yearly",
            billingCycle = "per year",
            referencePrice = "₹1,499",
            productType = BillingClient.ProductType.SUBS,
            badge = "Best Value"
        ),
        ProPlanOption(
            productId = SKU_PRO_LIFETIME,
            title = "NORCET Exam Pass (Lifetime)",
            billingCycle = "one-time",
            referencePrice = "₹2,499",
            productType = BillingClient.ProductType.INAPP
        )
    )

    private val _status = MutableStateFlow<BillingStatus>(BillingStatus.Idle)
    override val status: StateFlow<BillingStatus> = _status.asStateFlow()

    private val _plans = MutableStateFlow(defaultPlans)
    override val plans: StateFlow<List<ProPlanOption>> = _plans.asStateFlow()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()
        )
        .build()

    override fun connect() {
        if (billingClient.isReady) {
            queryCatalogAndActivePurchases()
            return
        }
        _status.value = BillingStatus.Connecting
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    _status.value = BillingStatus.Ready
                    queryCatalogAndActivePurchases()
                } else {
                    Log.w(TAG, "Play Billing unavailable: ${result.debugMessage}")
                    _status.value = BillingStatus.Unavailable(
                        "Google Play Billing is not configured for this build yet. " +
                            "Publish SKUs in Play Console to accept live payments."
                    )
                }
            }

            override fun onBillingServiceDisconnected() {
                _status.value = BillingStatus.Unavailable(
                    "Billing service disconnected. Tap Restore Purchases to reconnect."
                )
            }
        })
    }

    private fun queryCatalogAndActivePurchases() {
        val subsProducts = defaultPlans
            .filter { it.productType == BillingClient.ProductType.SUBS }
            .map {
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(it.productId)
                    .setProductType(BillingClient.ProductType.SUBS)
                    .build()
            }

        if (subsProducts.isNotEmpty()) {
            val params = QueryProductDetailsParams.newBuilder()
                .setProductList(subsProducts)
                .build()
            billingClient.queryProductDetailsAsync(params) { result, details ->
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    details.forEach { d -> productDetailsMap[d.productId] = d }
                    refreshPlanPrices()
                }
            }
        }

        val inAppProducts = defaultPlans
            .filter { it.productType == BillingClient.ProductType.INAPP }
            .map {
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(it.productId)
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build()
            }

        if (inAppProducts.isNotEmpty()) {
            val params = QueryProductDetailsParams.newBuilder()
                .setProductList(inAppProducts)
                .build()
            billingClient.queryProductDetailsAsync(params) { result, details ->
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    details.forEach { d -> productDetailsMap[d.productId] = d }
                    refreshPlanPrices()
                }
            }
        }

        restorePurchases()
    }

    private fun refreshPlanPrices() {
        _plans.value = defaultPlans.map { plan ->
            val details = productDetailsMap[plan.productId]
            val price = when (details?.productType) {
                BillingClient.ProductType.SUBS ->
                    details.subscriptionOfferDetails?.firstOrNull()
                        ?.pricingPhases?.pricingPhaseList?.lastOrNull()?.formattedPrice
                BillingClient.ProductType.INAPP ->
                    details.oneTimePurchaseOfferDetails?.formattedPrice
                else -> null
            }
            plan.copy(formattedPrice = price)
        }
    }

    override fun launchPurchase(activity: Activity, productId: String) {
        val details = productDetailsMap[productId]
        if (details == null) {
            _status.value = BillingStatus.Unavailable(
                "Product '$productId' is not live on Google Play Console yet. " +
                    "See README.md for Play Billing setup steps."
            )
            return
        }
        val paramsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (details.productType == BillingClient.ProductType.SUBS) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                _status.value = BillingStatus.Error("No active subscription offer found.")
                return
            }
            paramsBuilder.setOfferToken(offerToken)
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(paramsBuilder.build()))
            .build()
        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            _status.value = BillingStatus.Error(result.debugMessage.ifBlank { "Unable to start purchase." })
        }
    }

    override fun restorePurchases() {
        if (!billingClient.isReady) {
            connect()
            return
        }
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        billingClient.queryPurchasesAsync(subsParams) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                handlePurchases(purchases)
            }
        }
        val inAppParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        billingClient.queryPurchasesAsync(inAppParams) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                handlePurchases(purchases)
            }
        }
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (!purchases.isNullOrEmpty()) handlePurchases(purchases)
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _status.value = BillingStatus.Ready
            }
            else -> {
                _status.value = BillingStatus.Error(result.debugMessage.ifBlank { "Billing error." })
            }
        }
    }

    private fun handlePurchases(purchases: List<Purchase>) {
        purchases.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }.forEach { purchase ->
            if (!purchase.isAcknowledged) {
                val ack = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                billingClient.acknowledgePurchase(ack) { ackResult ->
                    if (ackResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        val sku = purchase.products.firstOrNull().orEmpty()
                        _status.value = BillingStatus.PurchaseActive(sku)
                    }
                }
            } else {
                val sku = purchase.products.firstOrNull().orEmpty()
                _status.value = BillingStatus.PurchaseActive(sku)
            }
        }
    }

    override fun disconnect() {
        if (billingClient.isReady) {
            billingClient.endConnection()
        }
    }

    companion object {
        private const val TAG = "PlayBilling"
        const val SKU_PRO_MONTHLY = "pyrexia_pro_monthly"
        const val SKU_PRO_YEARLY = "pyrexia_pro_yearly"
        const val SKU_PRO_LIFETIME = "pyrexia_pro_lifetime"
    }
}
