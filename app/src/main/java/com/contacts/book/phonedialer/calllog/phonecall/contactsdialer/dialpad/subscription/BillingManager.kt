package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.subscription

import android.app.Activity
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import plugin.adsdk.service.AdsUtility
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId


class BillingManager(private val context: Context) {

    private var billingClient: BillingClient? = null
    private var purchaseListener: ((Purchase) -> Unit)? = null

    private val purchasesUpdatedListener =
        PurchasesUpdatedListener { billingResult, purchases ->
            when (billingResult.responseCode) {
                BillingClient.BillingResponseCode.OK -> {
                    purchases?.let {
                        for (purchase in purchases) {
                            handlePurchase(purchase)
                        }

                    }
                }

                BillingClient.BillingResponseCode.USER_CANCELED -> {

                }



                else -> {

                }
            }
        }

    fun initBilling(
        onSubscriptionFetched: (List<ProductDetails>) -> Unit,
        onInAppFetched: (List<ProductDetails>) -> Unit
    ) {
        billingClient = BillingClient.newBuilder(context)
            .setListener(purchasesUpdatedListener)
            .enablePendingPurchases()
            .build()

        billingClient?.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {


                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {


                    queryProductDetails(onSubscriptionFetched, onInAppFetched)
                }
            }

            override fun onBillingServiceDisconnected() {

                billingClient?.startConnection(this)
            }
        })
    }

    private fun queryProductDetails(
        onSubscriptionFetched: (List<ProductDetails>) -> Unit,
        onInAppFetched: (List<ProductDetails>) -> Unit
    ) {
        getInAppProductList { subList, inAppList ->


            val subProductDetailsParams = QueryProductDetailsParams.newBuilder()
                .setProductList(subList)
                .build()
            val inAppProductDetailsParams = QueryProductDetailsParams.newBuilder()
                .setProductList(inAppList)
                .build()
            billingClient?.queryProductDetailsAsync(subProductDetailsParams) { billingResult, productDetailsList ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    onSubscriptionFetched(productDetailsList)
                } else {


                }
            }
            billingClient?.queryProductDetailsAsync(inAppProductDetailsParams) { billingResult, productDetailsList ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    if(productDetailsList.isNotEmpty())
                        onInAppFetched(productDetailsList)
                } else {

                }
            }
        }


    }

    fun purchaseProduct(
        activity: Activity,
        productDetails: BillingFlowParams.ProductDetailsParams
    ) {
        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetails))
            .build()

        billingClient?.launchBillingFlow(activity, billingFlowParams)
    }

    fun checkActivePurchases(callbacks: (Purchase) -> Unit) {
        billingClient?.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        ) { billingResult, purchases ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                for (purchase in purchases) {
                    if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                        if (purchase.products.contains("no_ads")) {
                            callbacks.invoke(purchase)


                        }
                    }
                }
            }
        }
    }


    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            if (!purchase.isAcknowledged) {
                val acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                billingClient?.acknowledgePurchase(acknowledgePurchaseParams) { billingResult: BillingResult ->
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {

                        if (purchase.products.contains("no_ads")) {
                            purchaseListener?.invoke(purchase)
                            setHasPurchased(purchase)
                        } else {
                            handleSubscriptionPurchase(purchase)
                            purchaseListener?.invoke(purchase)
                        }
                    } else {


                    }
                }
            } else {

                if (purchase.products.contains("no_ads")) {
                    purchaseListener?.invoke(purchase)
                    setHasPurchased(purchase)

                } else {
                    handleSubscriptionPurchase(purchase)
                    purchaseListener?.invoke(purchase)

                }
            }
        } else {

//            purchaseListener?.invoke(purchase) `
//            notifyResult(false, "Purchase not completed")
        }
    }

    public fun setHasPurchased(purchase: Purchase) {
        AdsUtility.userSubscribed(
            context,
            purchase.purchaseToken,
            purchase.skus,
            0L,
            0L
        )
    }

    fun handleSubscriptionPurchase(purchase: Purchase) {

        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            val subscriptionId = purchase.products[0]
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                val purchaseTimeMillis = purchase.purchaseTime
                val expiryTimeMillis =
                    purchase.purchaseTime + getSubscriptionPeriodMillis(subscriptionId)
                AdsUtility.userSubscribed(
                    context,
                    purchase.purchaseToken,
                    purchase.skus,
                    purchaseTimeMillis,
                    expiryTimeMillis
                )


            } else {
                val purchaseTime = LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(purchase.purchaseTime),
                    ZoneId.systemDefault()
                )
                val purchaseTimeMillis =
                    purchaseTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                val expiryTime = getSubscriptionExpiryDate(subscriptionId, purchaseTime)
                val expiryTimeMillis =
                    expiryTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                AdsUtility.userSubscribed(
                    context,
                    purchase.purchaseToken,
                    purchase.skus,
                    purchaseTimeMillis,
                    expiryTimeMillis
                )
            }
        }

    }

    private fun getSubscriptionPeriodMillis(subscriptionId: String): Long {
        return when (subscriptionId) {
            "sub_monthly" -> 1L * 31 * 24 * 60 * 60 * 1000 // 1 months in milliseconds
            "sub_quarterly" -> 3L * 31 * 24 * 60 * 60 * 1000 // 3 months in milliseconds
            "sub_yearly" -> 12L * 31 * 24 * 60 * 60 * 1000 // 12 months in milliseconds
            else -> 0 // No change for unknown subscription types
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private fun getSubscriptionExpiryDate(
        subscriptionId: String,
        purchaseTime: LocalDateTime
    ): LocalDateTime {
        return when (subscriptionId) {
            "sub_monthly" -> purchaseTime.plusMonths(1)
            "sub_quarterly" -> purchaseTime.plusMonths(3)
            "sub_yearly" -> purchaseTime.plusYears(1)
            else -> purchaseTime
        }
    }

    fun setPurchaseListener(listener: (Purchase) -> Unit) {
        this.purchaseListener = listener
    }

    fun destroy() {
        billingClient?.endConnection()
        billingClient = null
    }

    private val inAppProductList = listOf(
        InAppProduct("no_ads", BillingClient.ProductType.INAPP),
        InAppProduct("sub_yearly", BillingClient.ProductType.SUBS),
        InAppProduct("sub_monthly", BillingClient.ProductType.SUBS),
    )

    private fun getInAppProductList(callbacks: (ArrayList<QueryProductDetailsParams.Product>, ArrayList<QueryProductDetailsParams.Product>) -> Unit) {
        val subscriptionList = ArrayList<QueryProductDetailsParams.Product>()
        val inAppList = ArrayList<QueryProductDetailsParams.Product>()

        inAppProductList.forEach { product ->
            if (product.productType == BillingClient.ProductType.INAPP) {
                inAppList.add(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(product.productId)
                        .setProductType(product.productType)
                        .build()
                )
            } else {
                subscriptionList.add(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(product.productId)
                        .setProductType(product.productType)
                        .build()
                )
            }
        }
        callbacks.invoke(subscriptionList, inAppList)
    }
}

