package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactDetailModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed.ContactItem
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.AdapterRecyclerSingleItemBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.RecentHeaderItemBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.visible

class RecyclerAdapter(
    private val context: Context,
    private var list: List<ContactItem>,
    private val longPress: (Int) -> Unit,
    private val itemClick: (ContactItem.Contact) -> Unit,
    private val selectedListCallback: (MutableSet<ContactDetailModel>) -> Unit,
) : RecyclerView.Adapter<RecyclerView.ViewHolder>(), Filterable {
    private var selectedList = mutableSetOf<ContactDetailModel>()
    private var checkBoxVisible = false
    private var filteredList: List<ContactItem> = list

    init {
        setHasStableIds(true)
    }

    override fun getItemViewType(position: Int): Int {
        return when (filteredList[position]) {
            is ContactItem.Header -> VIEW_TYPE_HEADER
            is ContactItem.Contact -> VIEW_TYPE_CONTACT
        }
    }

    inner class HeaderViewHolder(private val binding: RecentHeaderItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(letter: String) {
            binding.headerTitle.text = letter
        }
    }

    inner class SingleItemViewHolder(private val binding: AdapterRecyclerSingleItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(contact: ContactItem.Contact) {
            binding.apply {
                setupUi(contact, absoluteAdapterPosition, binding)
            }
        }
    }

    private fun setupUi(
        contact: ContactItem.Contact, position: Int, binding: AdapterRecyclerSingleItemBinding
    ) {
        binding.txtName.text = contact.contact.contact.displayName
        binding.txtTime.text = contact.contact.contact.getFullDeleteDate()

        val isSelected = selectedList.any { it.contact.rawId == contact.contact.contact.rawId }
        binding.rdSelect.isSelected = isSelected

        if (isSelected) {
            binding.rdSelect.visible()
        } else {
            binding.rdSelect.gone()
        }

        binding.contactView.setOnClickListener {
            if (checkBoxVisible) {
                setSelection(contact, position)
            } else {
                itemClick.invoke(contact)
            }
        }

        binding.contactView.setOnLongClickListener {
            setSelection(contact, position)
            longPress.invoke(position)
            true
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_HEADER -> HeaderViewHolder(
                RecentHeaderItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            )

            VIEW_TYPE_CONTACT -> SingleItemViewHolder(
                AdapterRecyclerSingleItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            )

            else -> SingleItemViewHolder(
                AdapterRecyclerSingleItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            )
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is HeaderViewHolder -> {
                val date = filteredList[position] as ContactItem.Header
                holder.bind(date.letter)
            }

            is SingleItemViewHolder -> {
                val date = filteredList[position] as ContactItem.Contact
                holder.bind(date)
            }
        }
    }

    fun getPositionText(position: Int): String {
        return when (val item = filteredList[position]) {
            is ContactItem.Contact -> item.contact.contact.displayName[0].toString()
            is ContactItem.Header -> item.letter
        }
    }

    private fun setSelection(recent: ContactItem.Contact, position: Int) {
        val isAdded = selectedList.any { it.contact.rawId == recent.contact.contact.rawId }
        if (!isAdded) {
            selectedList.add(recent.contact)
        } else {
            selectedList.remove(recent.contact)
        }
        checkBoxVisible = true
        notifyItemChanged(position)
        selectedListCallback.invoke(selectedList)
    }

    fun setAllSelection(selection: Boolean, checkBoxVisibility: Boolean) {
        selectedList.clear()
        if (selection) {
            filteredList.forEach { item ->
                if (item is ContactItem.Contact) {
                    selectedList.add(item.contact)
                }
            }
        }
        checkBoxVisible = checkBoxVisibility
        selectedListCallback.invoke(selectedList)
        notifyDataSetChanged()
    }

    fun updateSelection(list: Set<ContactDetailModel>) {
        selectedList = list.toMutableSet()
        checkBoxVisible = true
        selectedListCallback.invoke(selectedList)
    }

    fun getRecentListSize(): Int {
        return list.count { it is ContactItem.Contact }
    }

    override fun getItemId(position: Int): Long {
        return filteredList[position].hashCode().toLong()
    }

    private fun isLastItemInSection(position: Int): Boolean {
        if (position + 1 < filteredList.size - 1) {
            return filteredList[position + 1] is ContactItem.Header
        }
        return position == filteredList.size - 1
    }

    private fun isFirstItemInSection(position: Int): Boolean {
        if (position - 1 >= 0) {
            return filteredList[position - 1] is ContactItem.Header
        }
        return true
    }

    fun updateList(newList: List<ContactItem>) {
        list = newList
        filteredList = list
        notifyDataSetChanged()
    }


    override fun getItemCount(): Int {
        return filteredList.size
    }

    companion object {
        const val VIEW_TYPE_HEADER = 0
        const val VIEW_TYPE_CONTACT = 1
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val filterResults = FilterResults()
                if (constraint.isNullOrEmpty()) {
                    filterResults.values = list
                } else {
                    val filteredItems = list.filter { items ->
                        when (items) {
                            is ContactItem.Contact -> {
                                items.contact.contact.displayName.contains(constraint, true)
                                        || if (items.contact.numbers.isNotEmpty()) {
                                    items.contact.numbers.any {
                                        it.number.contains(constraint, true)
                                    }
                                } else {
                                    items.contact.contact.number.contains(constraint, true)
                                }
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
                filteredList = results?.values as List<ContactItem>? ?: mutableListOf()
                notifyDataSetChanged()
            }
        }
    }

    private var selected: HashSet<Int> = hashSetOf()

    fun getSelection(): HashSet<Int> = selected

    fun selectRange(start: Int, end: Int, selected: Boolean) {
        for (i in start..end) {
            val item = getItem(i)
            if (item is ContactItem.Contact) {
                val isAdded = selectedList.any { it.contact.rawId == item.contact.contact.rawId }
                if (!isAdded) {
                    this.selected.add(i)
                    selectedList.add(item.contact)
                } else {
                    this.selected.remove(i)
                    selectedList.remove(item.contact)
                }
            }
        }
        checkBoxVisible = true
        notifyItemRangeChanged(start, end - start + 1, selected)
        selectedListCallback.invoke(selectedList)
    }

    private fun getItem(position: Int): ContactItem? {
        return if (position in list.indices) list[position] else null
    }
}