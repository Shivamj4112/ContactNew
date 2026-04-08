package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.content.Context
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import android.widget.Toast
import androidx.appcompat.content.res.AppCompatResources
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed.RecentItem
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ItemRecentBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.RecentHeaderItemBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.PHONE_STATE_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getDateHeading
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.visible
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.hasPermissions

class SelectRecentAdapter(
    private val context: Context,
    private var recentList: List<RecentItem>,
    private val selectedListCallback: (MutableSet<RecentItem.Recent>, Int) -> Unit,
) : RecyclerView.Adapter<RecyclerView.ViewHolder>(), Filterable {
    private var filteredList: List<RecentItem> = recentList
    private var selectedList = arrayListOf<RecentItem.Recent>()
    private var selectedSet = mutableSetOf<RecentItem.Recent>()

    private var simInfoMap = mapOf<Int, Int>()
    private var activeSubscriptionInfoList = mutableListOf<SubscriptionInfo>()

    init {
        setHasStableIds(true)
        getSimInfo()
    }

    private fun getSimInfo() {
        try {
            if (context.hasPermissions(*PHONE_STATE_PERMISSION)) {
                val subManager =
                    context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? SubscriptionManager
                activeSubscriptionInfoList =
                    subManager?.activeSubscriptionInfoList ?: mutableListOf()
            } else {
                activeSubscriptionInfoList = mutableListOf()
            }

            simInfoMap =
                activeSubscriptionInfoList.associate { it.subscriptionId to it.simSlotIndex }


        } catch (e: Exception) {
            e.printStackTrace()
            activeSubscriptionInfoList = mutableListOf()
            simInfoMap = emptyMap()

        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (filteredList[position]) {
            is RecentItem.Header -> VIEW_TYPE_HEADER
            is RecentItem.Recent -> VIEW_TYPE_RECENT
            else -> VIEW_TYPE_RECENT
        }
    }

    inner class HeaderViewHolder(private val binding: RecentHeaderItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(letter: String) {
            binding.headerTitle.text = context.getDateHeading(letter.toLong())
        }
    }

    inner class SingleItemViewHolder(private val binding: ItemRecentBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(contact: RecentItem.Recent) {
            binding.apply {
                setupUi(
                    contact, absoluteAdapterPosition, binding
                )
            }
        }
    }

    private fun setupUi(
        recent: RecentItem.Recent, position: Int, binding: ItemRecentBinding
    ) {
        if (position == 1) {
            if (simInfoMap.isEmpty()) {
                getSimInfo()
            }
        }
        binding.txtName.text =
            "${recent.recent.name.ifEmpty { recent.recent.phoneNumber }} ${if (recent.count > 1) "(${recent.count})" else ""}"

        if (simInfoMap.isEmpty() || activeSubscriptionInfoList.isEmpty() || activeSubscriptionInfoList.size == 1) {
            binding.simConstraint.gone()
        } else {
            val simNo = simInfoMap[recent.recent.simSlot] ?: -1
            if (simNo >= 0) {
                binding.simConstraint.visible()
                binding.simTxt.text = "${simNo + 1}"
            } else {
                binding.simConstraint.gone()
            }
        }

        var callType = ""
        var callDuration = ""

        when (recent.recent.callType) {
            1 -> {
                binding.ivCallType.setImageDrawable(
                    AppCompatResources.getDrawable(
                        context,
                        R.drawable.ic_incoming
                    )
                )
                callType = context.getString(R.string.incoming_call_type)
                callDuration = recent.recent.getCallDuration(context)
            }

            2 -> {
                binding.ivCallType.setImageDrawable(
                    AppCompatResources.getDrawable(
                        context,
                        R.drawable.ic_outgoing
                    )
                )
                callType = context.getString(R.string.outgoing_call_type)
                callDuration = recent.recent.getCallDuration(context)
            }

            3 -> {
                binding.ivCallType.setImageDrawable(
                    AppCompatResources.getDrawable(
                        context,
                        R.drawable.ic_misseed_call
                    )
                )
                callType = context.getString(R.string.missed_call)
                callDuration = ""
            }

            5 -> {
                binding.ivCallType.setImageDrawable(
                    AppCompatResources.getDrawable(
                        context,
                        R.drawable.ic_incoming
                    )
                )
                callType = context.getString(R.string.declined_call)
                callDuration = ""
            }

            else -> {
                binding.ivCallType.setImageDrawable(
                    AppCompatResources.getDrawable(
                        context,
                        R.drawable.ic_misseed_call
                    )
                )
                callType = context.getString(R.string.block_call)
                callDuration = ""
            }
        }

        val subDetail = "${recent.recent.getTimeValue()} $callType $callDuration"
        binding.txtDetail.text = subDetail

        binding.clMain.setOnClickListener {
            setSelection(recent)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_HEADER -> HeaderViewHolder(
                RecentHeaderItemBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
            )

            VIEW_TYPE_RECENT -> SingleItemViewHolder(
                ItemRecentBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
            )

            else -> SingleItemViewHolder(
                ItemRecentBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
            )
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is HeaderViewHolder -> {
                val date = filteredList[position] as RecentItem.Header
                holder.bind(date.date)
            }

            is SingleItemViewHolder -> {
                val date = filteredList[position] as RecentItem.Recent
                holder.bind(date)
            }
        }
    }

    private fun setSelection(recent: RecentItem.Recent) {
        val filteredList = filteredList.filter {
            when (it) {
                is RecentItem.Recent -> {
                    it.recent.phoneNumber == recent.recent.phoneNumber ||
                            it.recent.phoneNumber == recent.recent.normalizeNumber ||
                            it.recent.normalizeNumber == recent.recent.phoneNumber
                }

                else -> false
            }
        }
        if (selectedList.any {
                it.recent.phoneNumber == recent.recent.phoneNumber ||
                        it.recent.phoneNumber == recent.recent.normalizeNumber ||
                        it.recent.normalizeNumber == recent.recent.phoneNumber
            }) {
            filteredList.forEach { item ->
                if (item is RecentItem.Recent) {
                    selectedList.remove(item)
                }
            }
            setCallBack(recent, 2)
        } else {
            filteredList.forEach { item ->
                if (item is RecentItem.Recent) {
                    selectedList.add(item)
                }
            }
            setCallBack(recent, 1)
        }
    }

    private fun setCallBack(recent: RecentItem.Recent, type: Int) {
        selectedSet = selectedList.distinctBy { it.recent.phoneNumber }.toMutableSet()
        selectedSet = selectedSet.distinctBy { it.recent.normalizeNumber }.toMutableSet()
        if (selectedSet.size > 25) {
            Toast.makeText(
                context, context.getString(R.string.max_selection), Toast.LENGTH_SHORT
            ).show()
            setSelection(recent)
            return
        }
        notifyDataSetChanged()
        selectedListCallback.invoke(selectedSet, type)
    }

    fun removeItemFromList(recent: RecentItem.Recent) {
        val filteredList = filteredList.filter {
            when (it) {
                is RecentItem.Recent -> {
                    it.recent.phoneNumber == recent.recent.phoneNumber ||
                            it.recent.phoneNumber == recent.recent.normalizeNumber ||
                            it.recent.normalizeNumber == recent.recent.phoneNumber
                }

                else -> false
            }
        }
        filteredList.forEach { item ->
            if (item is RecentItem.Recent) {
                selectedList.remove(item)
            }
        }

        selectedSet = selectedList.distinctBy { it.recent.phoneNumber }.toMutableSet()
        selectedSet = selectedSet.distinctBy { it.recent.normalizeNumber }.toMutableSet()

        notifyDataSetChanged()
        selectedListCallback.invoke(selectedSet, 2)
    }

    fun updateSelection(list: Set<RecentItem.Recent>) {
        val filteredList = filteredList.filter {
            when (it) {
                is RecentItem.Recent -> {
                    list.any { listItem -> listItem.recent.phoneNumber == it.recent.phoneNumber } ||
                            list.any { listItem -> listItem.recent.phoneNumber == it.recent.normalizeNumber } ||
                            list.any { listItem -> listItem.recent.normalizeNumber == it.recent.phoneNumber }
                }

                else -> false
            }
        }
        filteredList.forEach { item ->
            if (item is RecentItem.Recent) {
                selectedList.add(item)
            }
        }
        selectedSet = selectedList.distinctBy { it.recent.phoneNumber }.toMutableSet()
        selectedListCallback.invoke(selectedSet, 1)
    }

    override fun getItemId(position: Int): Long {
        return filteredList[position].hashCode().toLong()
    }

    fun getPositionText(position: Int): String {
        return when (val item = filteredList[position]) {
            is RecentItem.Recent -> {
                context.getDateHeading(item.recent.callDate)
            }

            is RecentItem.Header -> {
                context.getDateHeading(item.date.toLong())
            }
        }
    }

    private fun isLastItemInSection(position: Int): Boolean {
        if (position + 1 < filteredList.size - 1) {
            return filteredList[position + 1] is RecentItem.Header
        }
        return position == filteredList.size - 1
    }

    private fun isFirstItemInSection(position: Int): Boolean {
        if (position - 1 >= 0) {
            return filteredList[position - 1] is RecentItem.Header
        }
        return true
    }

    fun updateList(newList: List<RecentItem>) {
        recentList = newList
        filteredList = recentList
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        return filteredList.size
    }

    companion object {
        const val VIEW_TYPE_HEADER = 0
        const val VIEW_TYPE_RECENT = 1
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val filterResults = FilterResults()
                if (constraint.isNullOrEmpty()) {
                    filterResults.values = recentList
                } else {
                    val filteredItems = recentList.filter { items ->
                        when (items) {
                            is RecentItem.Recent -> {
                                items.recent.name.contains(constraint, true)
                                        || items.recent.phoneNumber.contains(constraint, true)
                            }

                            else -> {
                                false
                            }
                        }
                    }
                    filterResults.values = filteredItems
                }
                return filterResults
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                filteredList = results?.values as List<RecentItem>? ?: mutableListOf()
                notifyDataSetChanged()
            }
        }
    }
}