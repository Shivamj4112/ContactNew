package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import android.widget.SectionIndexer
import androidx.appcompat.content.res.AppCompatResources
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.SIMCard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed.RecentItem
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ItemRecentBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.RecentHeaderItemBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.PHONE_STATE_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getAvailableSIMCardLabelsForSimInRecents
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getDateHeading
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.visible
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.hasPermissions

class RecentAdapter(
    private val context: Context,
    private var recentList: List<RecentItem>,
    private val moreItemCallback: (RecentItem.Recent) -> Unit,
) : RecyclerView.Adapter<RecyclerView.ViewHolder>(), SectionIndexer, Filterable {
    private var filteredList: List<RecentItem> = recentList
    private var checkBoxVisible = false
    private var selectedList = mutableSetOf<RecentItem.Recent>()
    private var mSectionPositions: ArrayList<Int>? = null

    private var simInfoMap = mapOf<Int, Int>()
    private var mapHandleSimInfo = HashMap<String, Int>()
    private var activeSubscriptionInfoList = mutableListOf<SubscriptionInfo>()
    private var simList: List<SIMCard> = mutableListOf()

    init {
        setHasStableIds(true)
        getSimInfo()
    }

    @SuppressLint("MissingPermission")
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

            simList = context.getAvailableSIMCardLabelsForSimInRecents()
            simList.forEachIndexed { index, simCard ->
                if (!simCard.subscriptionId.contains("null")) {
                    mapHandleSimInfo[simCard.subscriptionId] = index
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            activeSubscriptionInfoList = mutableListOf()
            simInfoMap = emptyMap()
            simList = emptyList()
            mapHandleSimInfo.clear()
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

    inner class RecentViewHolder(private val binding: ItemRecentBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(recent: RecentItem.Recent) {
            if (absoluteAdapterPosition == 1) {
                SharedPref.lastNumber = recent.recent.phoneNumber
                if (simInfoMap.isEmpty() && mapHandleSimInfo.isEmpty()) {
                    getSimInfo()
                }
            }

            binding.txtName.text = "${recent.recent.name.ifEmpty { recent.recent.phoneNumber.ifEmpty { context.getString(R.string.unknown_caller) } }} ${if (recent.count > 1) "(${recent.count})" else ""}"

            if (simInfoMap.isEmpty() && mapHandleSimInfo.isEmpty()) {
                binding.simConstraint.gone()
            } else {
                if (simInfoMap.size > 1 || mapHandleSimInfo.size > 1) {
                    var simNo = simInfoMap[recent.recent.simSlot] ?: -1
                    if (simNo == -1) {
                        simNo = mapHandleSimInfo[recent.recent.simSlot1] ?: -1
                    }
                    if (simNo >= 0) {
                        binding.simConstraint.visible()
                        binding.simTxt.text = "${simNo + 1}"
                    } else {
                        binding.simConstraint.gone()
                    }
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
                moreItemCallback.invoke(recent)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        when (viewType) {
            VIEW_TYPE_HEADER -> {
                val itemBinding = RecentHeaderItemBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                return HeaderViewHolder(itemBinding)
            }

            VIEW_TYPE_RECENT -> {
                val itemBinding =
                    ItemRecentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                return RecentViewHolder(itemBinding)
            }

            else -> {
                val itemBinding =
                    ItemRecentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                return RecentViewHolder(itemBinding)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is HeaderViewHolder -> {
                val date = filteredList[position] as RecentItem.Header
                holder.bind(date.date)
            }

            is RecentViewHolder -> {
                val item = filteredList[position] as RecentItem.Recent
                holder.bind(item)
            }
        }
    }

    fun getPositionText(position: Int): String {
        return when (val item = filteredList[position]) {
            is RecentItem.Recent -> {
                context.getDateHeading(item.recent.callDate)
            }

            is RecentItem.Header -> ""
        }
    }

    override fun getItemId(position: Int): Long {
        return filteredList[position].hashCode().toLong()
    }

    companion object {
        const val VIEW_TYPE_HEADER = 0
        const val VIEW_TYPE_RECENT = 1
    }

    fun updateList(newList: List<RecentItem>) {
        recentList = newList
        filteredList = recentList
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        return filteredList.size
    }

    fun getItemByPosition(position: Int): RecentItem {
        return filteredList[position]
    }


    override fun getSections(): Array<String> {
        val sections = ArrayList<String>()
        mSectionPositions = ArrayList()
        for (i in filteredList.indices) {
            val item = filteredList[i]
            if (item is RecentItem.Header) {
                val displayName = item.date
                if (!sections.contains(displayName)) {
                    sections.add(displayName)
                    mSectionPositions!!.add(i)
                }
            }
        }
        return sections.toTypedArray()
    }

    override fun getPositionForSection(p0: Int): Int {
        return mSectionPositions!![p0]
    }

    override fun getSectionForPosition(p0: Int): Int {
        return 0
    }

    fun getItem(position: Int): RecentItem? {
        return if (position in filteredList.indices) filteredList[position] else null
    }

    private var selected: HashSet<Int> = hashSetOf()

    fun getSelection(): HashSet<Int> = selected

    fun selectRange(start: Int, end: Int, selected: Boolean) {
        for (i in start..end) {
            val item = getItem(i)
            if (item is RecentItem.Recent) {
                val isAdded = selectedList.any { it.recent.callId == item.recent.callId }
                if (!isAdded) {
                    this.selected.add(i)
                    selectedList.add(item)
                } else {
                    this.selected.remove(i)
                    selectedList.remove(item)
                }
            }
        }
        checkBoxVisible = true
        if (selectedList.size == 1) {
            notifyDataSetChanged()
        }
        notifyItemRangeChanged(start, end - start + 1, selected)
    }

    fun isLastItemPos(position: Int): Int {
        var finalPos = 0
        for (i in 0 until position - 1) {
            if (filteredList[i] is RecentItem.Recent) {
                ++finalPos
            }
        }
        return finalPos
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val filterResults = FilterResults()
                if (constraint.isNullOrEmpty()) {
                    filterResults.values = recentList
                } else {
                    val filteredContacts = recentList.filter { item ->
                        item is RecentItem.Recent &&
                                (item.recent.name.contains(constraint, true) ||
                                        item.recent.phoneNumber.contains(constraint, true))
                    }
                    val filteredItems = mutableListOf<RecentItem>()
                    var lastHeader: RecentItem.Header? = null

                    recentList.forEach { item ->
                        when (item) {
                            is RecentItem.Header -> lastHeader = item
                            is RecentItem.Recent -> {
                                if (filteredContacts.contains(item)) {
                                    if (lastHeader != null && !filteredItems.contains(lastHeader!!)) {
                                        filteredItems.add(lastHeader!!)
                                    }
                                    filteredItems.add(item)
                                }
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