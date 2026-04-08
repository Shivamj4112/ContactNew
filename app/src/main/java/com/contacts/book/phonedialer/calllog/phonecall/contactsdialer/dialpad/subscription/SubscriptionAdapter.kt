package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.subscription

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.android.billingclient.api.ProductDetails
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ItemSubscriptionBinding
import plugin.adsdk.service.AdsUtility
import kotlin.math.roundToInt

class SubscriptionAdapter(
    private val context: Context,
    private var list: ArrayList<ProductDetails>,
    private val callback: (ProductDetails) -> Unit
) : RecyclerView.Adapter<SubscriptionAdapter.ViewHolder>() {

    var selectedPos = 0

    inner class ViewHolder(val binding: ItemSubscriptionBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ProductDetails) {

            binding.txtCurrentPlan.isVisible = AdsUtility.activeSku(context) == item.productId
//            binding.txtCurrentPlan.isVisible = "sub_yearly" == item.productId

            when (item.productId) {
                "sub_monthly" -> {
                    val formattedPrice =
                        (item.subscriptionOfferDetails?.get(0)?.pricingPhases?.pricingPhaseList?.get(
                            0
                        )?.formattedPrice ?: "").substringBeforeLast(".")
                    val price =
                        item.subscriptionOfferDetails?.get(0)?.pricingPhases?.pricingPhaseList?.get(
                            0
                        )?.priceAmountMicros ?: 1
                    val monthlyPrice = (price / 1000000) / 4

                    binding.txtProductName.text = "${context.getString(R.string.monthly)} : $formattedPrice"
                    binding.txtOffValue.text = "39% ${context.getString(R.string.off)}"
                    binding.txtRecommend.text = context.getString(R.string.recommend)
                    binding.txtPricePerWeek.text = context.getString(R.string.per_week, (formattedPrice.first().toString() + monthlyPrice))
                }

                "sub_yearly" -> {

                    val pricingList = (item.subscriptionOfferDetails?.get(0)?.pricingPhases?.pricingPhaseList)

                    var formattedPrice = (pricingList?.get(0)?.formattedPrice ?: "").substringBeforeLast(".")
                    var price = pricingList?.get(0)?.priceAmountMicros ?: 1
                    if (pricingList != null && pricingList.size >= 2) {
                        formattedPrice = (pricingList[1]?.formattedPrice ?: "").substringBeforeLast(".")
                        price = pricingList[1]?.priceAmountMicros ?: 1
                    }

                    val monthProduct = list.find { it.productId == "sub_monthly" }
                    val monthPrice = monthProduct?.subscriptionOfferDetails?.get(0)?.pricingPhases?.pricingPhaseList?.get(
                        0
                    )?.priceAmountMicros ?: 1

                    val actualMonthPrice = monthPrice / 1000000
                    val actualYearlyPrice = price / 1000000
                    val month12Price = (actualMonthPrice*12).toFloat()
                    val yearOffPercentage = (((month12Price - actualYearlyPrice)/month12Price)*100).roundToInt()

                    val monthlyPrice = ((price / 1000000) / 12) / 4
                    binding.txtProductName.text = "${context.getString(R.string.yearly)} : $formattedPrice"
                    binding.txtOffValue.text = "${yearOffPercentage}% ${context.getString(R.string.off)}"
                    binding.txtRecommend.text = context.getString(R.string.most_popular)
                    binding.txtPricePerWeek.text = context.getString(R.string.per_week, (formattedPrice.first().toString() + monthlyPrice))
                }

                "no_ads" -> {
                    val formattedPrice = (item.oneTimePurchaseOfferDetails?.formattedPrice
                        ?: "").substringBeforeLast(".")
                    binding.txtProductName.text = "${context.getString(R.string.lifetime)} : $formattedPrice"
                    binding.txtOffValue.text = "80% ${context.getString(R.string.off)}"
                    binding.txtPricePerWeek.text = context.getString(R.string.pay_once_enjoy_forever)
                    binding.txtRecommend.text = context.getString(R.string.best_value)
                }
            }

            binding.root.setOnClickListener {
                selectedPos = absoluteAdapterPosition
                callback.invoke(item)
                notifyDataSetChanged()
            }

            if (selectedPos == absoluteAdapterPosition) {
                binding.viewSelection.isVisible = true
                binding.txtProductName.setTextColor(ContextCompat.getColor(binding.root.context, R.color.green))
            } else {
                binding.viewSelection.isVisible = false
                binding.txtProductName.setTextColor(ContextCompat.getColor(binding.root.context, R.color.white))
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val layoutInflater = LayoutInflater.from(parent.context)
        val binding = ItemSubscriptionBinding.inflate(layoutInflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position])

    }

    override fun getItemCount(): Int {
        return list.size
    }

    fun update(productList: List<ProductDetails>) {
        list.clear()

        val priorityOrder = listOf("no_ads", "sub_yearly", "sub_monthly")

        priorityOrder.forEach { productId ->
            productList.find { it.productId == productId }?.let {
                list.add(it)
            }
        }

        notifyDataSetChanged()
    }
}
