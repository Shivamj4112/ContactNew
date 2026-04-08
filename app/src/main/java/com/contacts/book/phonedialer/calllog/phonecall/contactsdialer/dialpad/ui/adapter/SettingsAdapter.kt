package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.SettingsItem
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ItemSettingBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ItemSettingHeaderBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ItemSettingTopSubsBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.subscription.SubscriptionActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref

class SettingsAdapter(
    private var items: List<SettingsItem>,
    private val onClick: (item: SettingsItem.Setting) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val VIEW_TYPE_SUBSCRIPTION = 0
        private const val VIEW_TYPE_HEADER = 1
        private const val VIEW_TYPE_SETTING = 2
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is SettingsItem.Subscription -> VIEW_TYPE_SUBSCRIPTION
            is SettingsItem.Header -> VIEW_TYPE_HEADER
            is SettingsItem.Setting -> VIEW_TYPE_SETTING
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_SUBSCRIPTION -> {
                val itemBinding = ItemSettingTopSubsBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                SubscriptionViewHolder(itemBinding)
            }
            VIEW_TYPE_HEADER -> {
                val itemBinding = ItemSettingHeaderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                HeaderViewHolder(itemBinding)
            }
            VIEW_TYPE_SETTING -> {
                val itemBinding = ItemSettingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                SettingItemViewHolder(itemBinding)
            }
            else -> {
                val itemBinding = ItemSettingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                SettingItemViewHolder(itemBinding)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is SettingsItem.Subscription -> (holder as SubscriptionViewHolder).bind()
            is SettingsItem.Header -> (holder as HeaderViewHolder).bind(item)
            is SettingsItem.Setting -> (holder as SettingItemViewHolder).bind(item)
        }
    }

    override fun getItemCount(): Int = items.size

    inner class SubscriptionViewHolder(private  val binding: ItemSettingTopSubsBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind() {
            binding.root.setOnClickListener {
                Intent(binding.root.context, SubscriptionActivity::class.java).apply { binding.root.context.startActivity(this) }
            }
        }
    }

    inner class HeaderViewHolder(private val binding: ItemSettingHeaderBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: SettingsItem.Header) {
            binding.txtHeader.text = binding.root.context.getString(item.title)
        }
    }

    inner class SettingItemViewHolder(private val binding: ItemSettingBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: SettingsItem.Setting) {
            binding.txtName.text = binding.root.context.getString(item.title)
            binding.ivSettingImage.setImageResource(item.iconRes)
            if (item.subName.isEmpty()) {
                binding.txtSubName.visibility = View.GONE
            } else {
                binding.txtSubName.visibility = View.VISIBLE
                binding.txtSubName.text = item.subName
            }

            if (item.hasSwitch) {
                binding.ivSwitch.visibility = View.VISIBLE
                binding.ivSwitch.isSelected = item.switchState
                binding.ivNext.visibility = View.GONE
            } else {
                binding.ivSwitch.visibility = View.GONE
                binding.ivNext.visibility = View.VISIBLE
            }

            binding.clMain.setOnClickListener {
                if (item.hasSwitch) {
                    SharedPref.playSound = !SharedPref.playSound
                    binding.ivSwitch.isSelected = SharedPref.playSound
                } else {
                    onClick.invoke(item)
                }
            }
        }
    }

    fun updateList(list: List<SettingsItem>) {
        this.items = list
        notifyDataSetChanged()
    }
}
