package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.subscription

import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.ProductDetails
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.SubscriptionActivityBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity.SplashActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.visible
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AdsUtility.isNetworkConnected
import plugin.adsdk.service.AppOpenManager

class SubscriptionActivity : BaseBindActivity<SubscriptionActivityBinding>() {

    override fun getViewBinding(): SubscriptionActivityBinding =
        SubscriptionActivityBinding.inflate(layoutInflater)

    private var subscriptionAdapter: SubscriptionAdapter? = null
    private lateinit var billingManager: BillingManager
    private var availableProducts: ArrayList<ProductDetails> = ArrayList()
    private var selectedProduct: ProductDetails? = null

    private var networkChangeReceiver: NetworkChangeReceiver? = null
    private var networkChangeListenr = NetworkChangeReceiver.NetworkChangeListener {
        if (isNetworkConnected(this)) {
            initBilling()
        }
    }

    override fun initData() {
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        window.statusBarColor = ContextCompat.getColor(this, R.color.mainBackground)
        windowInsetsController.isAppearanceLightStatusBars = false

        initUI()

        billingManager = BillingManager(this)
        subscriptionAdapter = SubscriptionAdapter(this, arrayListOf()) { item ->
            selectedProduct = item
            when (item.productId) {
                "sub_monthly" -> {
                    binding.txtSelectedProductDetails.visible()
                    binding.clCancelAnyTime.visible()
                    val formattedPrice =
                        (item.subscriptionOfferDetails?.get(0)?.pricingPhases?.pricingPhaseList?.get(
                            0
                        )?.formattedPrice ?: "").substringBeforeLast(".")
                    binding.txtSelectedProductDetails.text =
                        getString(R.string.cancel_anytime_m, formattedPrice)
                }

                "sub_yearly" -> {
                    binding.txtSelectedProductDetails.visible()
                    binding.clCancelAnyTime.visible()
                    val pricingList =
                        (item.subscriptionOfferDetails?.get(0)?.pricingPhases?.pricingPhaseList)
                    val formattedPrice =
                        (pricingList?.get(0)?.formattedPrice ?: "").substringBeforeLast(".")
                    binding.txtSelectedProductDetails.text =
                        getString(R.string.cancel_anytime_s, formattedPrice)
                }

                "no_ads" -> {
                    binding.txtSelectedProductDetails.visibility = View.INVISIBLE
                    binding.clCancelAnyTime.visibility = View.INVISIBLE
                }
            }
        }

        binding.rvPlan.layoutManager = LinearLayoutManager(this@SubscriptionActivity)

        binding.rvPlan.adapter = subscriptionAdapter

        binding.txtTermCondition.setOnClickListener {
            AdsUtility.googleTerms(this)
        }
        binding.txtPrivacyPolicy.setOnClickListener {
            AdsUtility.privacyPolicy(this)
        }
        // Fetch product details
        initBilling()
        binding.btnSubscribeNow.setOnClickListener {
            selectedProduct?.productId?.let { it1 -> buyProduct(it1) }
        }
        networkChangeReceiver = NetworkChangeReceiver(networkChangeListenr)
    }

    private fun initBilling() {
        runOnUiThread {
            binding.rvPlan.visibility = View.VISIBLE
            binding.txtSelectedProductDetails.visible()
            binding.clCancelAnyTime.visibility = View.INVISIBLE
            binding.btnSubscribeNow.visible()
            binding.btnRetry.gone()
            binding.txtNoInterNet.visibility = View.GONE
            binding.btnSubscribeNow.text = getString(R.string.subscribe_now)
            if (isNetworkConnected(this)) {
                binding.progress.visibility = View.VISIBLE
            } else {
                binding.progress.visibility = View.GONE
            }
        }
        billingManager.destroy()
        billingManager.initBilling(
            onSubscriptionFetched = { productDetailsList ->
                runOnUiThread {
                    binding.progress.visibility = View.GONE
                    availableProducts.addAll(productDetailsList)
                    subscriptionAdapter?.update(availableProducts)
                }
            },
            onInAppFetched = { productDetailsList ->
                runOnUiThread {
                    binding.progress.visibility = View.GONE
                    availableProducts.addAll(productDetailsList)
                    subscriptionAdapter?.update(availableProducts)

                    selectedProduct = productDetailsList[0]
                    val formattedPrice =
                        (selectedProduct?.oneTimePurchaseOfferDetails?.formattedPrice
                            ?: "").substringBeforeLast(".")
                    binding.txtSelectedProductDetails.text =
                        getString(R.string.pay_once, formattedPrice)
                }
            })
        billingManager.setPurchaseListener { purchases ->
            if (purchases.skus.contains("no_ads")) {
                purchaseSuccess()
                billingManager.setHasPurchased(purchases)
            } else {
                purchaseSuccess()
                billingManager.handleSubscriptionPurchase(purchases)
            }

        }
    }

    private fun purchaseSuccess() {
        runOnUiThread {
            Handler(Looper.getMainLooper()).postDelayed({
                finishAffinity()
                Intent(this, SplashActivity::class.java).apply { startActivity(this) }
            }, 2000)
        }
    }

    override fun onResume() {
        super.onResume()
        AppOpenManager.blockAppOpen(this)
        if (isNetworkConnected(applicationContext)) {
            binding.rvPlan.visibility = View.VISIBLE
            binding.txtNoInterNet.visibility = View.GONE
            binding.btnSubscribeNow.visible()
            binding.btnRetry.gone()
        } else {
            binding.rvPlan.visibility = View.GONE
            binding.txtNoInterNet.visibility = View.VISIBLE
            binding.btnSubscribeNow.visibility = View.INVISIBLE
            binding.btnRetry.visible()
            binding.progress.visibility = View.GONE
        }
    }

    private fun initUI() {
        binding.ivClose.setOnClickListener { finish() }

        binding.btnRetry.setOnClickListener {
            if (isNetworkConnected(this)) {
                initBilling()
            } else {
                Toast.makeText(
                    this,
                    getString(R.string.you_are_offline_check_internet),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun buyProduct(productId: String) {
        val productDetails = availableProducts.find { it.productId == productId }
        productDetails?.let {
            val bill = if (it.productType == BillingClient.ProductType.SUBS) {
                BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setOfferToken(productDetails.subscriptionOfferDetails?.get(0)?.offerToken.toString())
                    .setProductDetails(productDetails)
                    .build()
            } else {
                BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(productDetails)
                    .build()
            }
            billingManager.purchaseProduct(this, bill)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::billingManager.isInitialized) {
            billingManager.destroy()
        }
    }
}
