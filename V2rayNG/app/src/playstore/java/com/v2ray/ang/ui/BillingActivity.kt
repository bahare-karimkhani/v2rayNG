package com.v2ray.ang.ui

import android.os.Bundle
import android.util.Log
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.v2ray.ang.R
import com.v2ray.ang.databinding.ActivityBillingBinding

class BillingActivity : BaseActivity(), PurchasesUpdatedListener {

    private lateinit var binding: ActivityBillingBinding
    private var billingClient: BillingClient? = null
    private val productDetailsMap: MutableMap<String, ProductDetails> = mutableMapOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBillingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        title = getString(R.string.title_billing)

        binding.monthlyButton.setOnClickListener { launchPurchase(PRODUCT_ID_MONTHLY) }
        binding.yearlyButton.setOnClickListener { launchPurchase(PRODUCT_ID_YEARLY) }

        initBilling()
    }

    private fun initBilling() {
        billingClient = BillingClient.newBuilder(this)
            .enablePendingPurchases()
            .setListener(this)
            .build()

        billingClient?.startConnection(object : BillingClientStateListener {
            override fun onBillingServiceDisconnected() {
                // reconnect on next action
            }

            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    queryProductDetails()
                } else {
                    Log.w(TAG, "Billing setup failed: $billingResult")
                }
            }
        })
    }

    private fun queryProductDetails() {
        val products = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PRODUCT_ID_MONTHLY)
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PRODUCT_ID_YEARLY)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        )
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()
        billingClient?.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                productDetailsMap.clear()
                productDetailsList.forEach { details ->
                    productDetailsMap[details.productId] = details
                }
            } else {
                Log.w(TAG, "Query product details failed: $billingResult")
            }
        }
    }

    private fun launchPurchase(productId: String) {
        val client = billingClient ?: return
        val productDetails = productDetailsMap[productId] ?: run {
            queryProductDetails()
            return
        }
        val offerToken = productDetails.subscriptionOfferDetails?.firstOrNull()?.offerToken ?: return

        val productDetailsParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(productDetails)
            .setOfferToken(offerToken)
            .build()

        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParams))
            .build()

        client.launchBillingFlow(this, billingFlowParams)
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: MutableList<Purchase>?) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            // In production: acknowledge purchases
        }
    }

    override fun onDestroy() {
        billingClient?.endConnection()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "BillingActivity"
        private const val PRODUCT_ID_MONTHLY = "vpn_abo_monthly"
        private const val PRODUCT_ID_YEARLY = "vpn_abo_yearly"
    }
}
