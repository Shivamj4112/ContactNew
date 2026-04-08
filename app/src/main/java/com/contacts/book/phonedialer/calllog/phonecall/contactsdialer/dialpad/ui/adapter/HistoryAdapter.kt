package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.SectionIndexer
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.SIMCard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed.RecentItem
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ItemCallHistoryBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.RecentHeaderItemBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.PHONE_STATE_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getAvailableSIMCardLabelsForSimInRecents
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getDateHeading
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.visible
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.hasPermissions

class HistoryAdapter(
    private val context: Context,
    private var recentList: List<RecentItem>,
    private val longPress: (Int) -> Unit,
    private val selectedListCallback: (MutableSet<RecentItem.Recent>) -> Unit,
) : RecyclerView.Adapter<RecyclerView.ViewHolder>(), SectionIndexer {
    private var mSectionPositions: ArrayList<Int>? = null
    private var checkBoxVisible = false
    private var selectedList = mutableSetOf<RecentItem.Recent>()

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
                val subManager = context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? SubscriptionManager
                activeSubscriptionInfoList = subManager?.activeSubscriptionInfoList ?: mutableListOf()
            } else {
                activeSubscriptionInfoList = mutableListOf()
            }

            simInfoMap = activeSubscriptionInfoList.associate { it.subscriptionId to it.simSlotIndex }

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
        return when (recentList[position]) {
            is RecentItem.Header -> VIEW_TYPE_HEADER
            is RecentItem.Recent -> VIEW_TYPE_HISTORY
            else -> VIEW_TYPE_HISTORY
        }
    }

    inner class HeaderViewHolder(private val binding: RecentHeaderItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(letter: String) {
            binding.headerTitle.text = context.getDateHeading(letter.toLong())
        }
    }

    inner class SingleItemViewHolder(private val binding: ItemCallHistoryBinding) :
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
        recent: RecentItem.Recent, position: Int, binding: ItemCallHistoryBinding
    ) {
        binding.txtDateTime.text = recent.recent.getTimeValue()
        if (position == 1) {
            if (simInfoMap.isEmpty() && mapHandleSimInfo.isEmpty()) {
                getSimInfo()
            }
        }
        when (recent.recent.callType) {
            1 -> {
                binding.txtCallType.text =
                    String.format(context.getString(R.string.incoming_call), recent.recent.getCallDuration(context))
            }

            2 -> {
                binding.txtCallType.text =
                    String.format(context.getString(R.string.outgoing_call), recent.recent.getCallDuration(context))
            }

            3 -> {
                binding.txtCallType.text = context.getString(R.string.missed_call)
            }

            5 -> {
                binding.txtCallType.text = context.getString(R.string.declined_call)
            }

            else -> {
                binding.txtCallType.text = context.getString(R.string.block_call)
            }
        }

        val isSelected = selectedList.any { it.recent.callId == recent.recent.callId }
        binding.rdSelect.isSelected = isSelected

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

        if (checkBoxVisible) {
            binding.rdSelect.visible()
        } else {
            binding.rdSelect.gone()
        }
        binding.clMain.setOnClickListener {
            if (checkBoxVisible) {
                setSelection(recent, position)
            }
        }
        binding.clMain.setOnLongClickListener {
            checkBoxVisible = true
            setSelection(recent, position)
            longPress.invoke(position)
            true
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_HEADER -> HeaderViewHolder(
                RecentHeaderItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            )

            VIEW_TYPE_HISTORY -> SingleItemViewHolder(
                ItemCallHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            )

            else -> SingleItemViewHolder(
                ItemCallHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            )
        }
    }

    fun getPositionText(position: Int): String {
        return when (val item = recentList[position]) {
            is RecentItem.Recent -> item.recent.getTimeValue()
            is RecentItem.Header -> context.getDateHeading(item.date.toLong())
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is HeaderViewHolder -> {
                val date = recentList[position] as RecentItem.Header
                holder.bind(date.date)
            }

            is SingleItemViewHolder -> {
                val date = recentList[position] as RecentItem.Recent
                holder.bind(date)
            }
        }
    }

    private fun setSelection(recent: RecentItem.Recent, position: Int) {
        val isAdded = selectedList.any { it.recent.callId == recent.recent.callId }
        if (!isAdded) {
            selectedList.add(recent)
        } else {
            selectedList.remove(recent)
        }
        checkBoxVisible = true
        if (selectedList.size == 1) {
            notifyDataSetChanged()
        } else {
            notifyItemChanged(position)
        }
        selectedListCallback.invoke(selectedList)
    }

    fun setAllSelection(selection: Boolean, checkBoxVisibility: Boolean) {
        selectedList.clear()
        if (selection) {
            recentList.forEach { item ->
                if (item is RecentItem.Recent) {
                    selectedList.add(item)
                }
            }
        }
        checkBoxVisible = checkBoxVisibility
        selectedListCallback.invoke(selectedList)
        notifyDataSetChanged()
    }

    fun getRecentListSize(): Int {
        return recentList.count { it is RecentItem.Recent }
    }

    override fun getItemId(position: Int): Long {
        return recentList[position].hashCode().toLong()
    }

    private fun isLastItemInSection(position: Int): Boolean {
        if (position + 1 < recentList.size - 1) {
            return recentList[position + 1] is RecentItem.Header
        }
        return position == recentList.size - 1
    }

    private fun isFirstItemInSection(position: Int): Boolean {
        if (position - 1 >= 0) {
            return recentList[position - 1] is RecentItem.Header
        }
        return true
    }

    fun updateList(newList: List<RecentItem>) {
        recentList = newList
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        return recentList.size
    }

    override fun getSections(): Array<String> {
        val sections = ArrayList<String>()
        mSectionPositions = ArrayList()
        for (i in recentList.indices) {
            val item = recentList[i]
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

    companion object {
        const val VIEW_TYPE_HEADER = 0
        const val VIEW_TYPE_HISTORY = 1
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
        selectedListCallback.invoke(selectedList)
    }

    private fun getItem(position: Int): RecentItem? {
        return if (position in recentList.indices) recentList[position] else null
    }
}