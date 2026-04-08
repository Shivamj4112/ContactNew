package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import android.widget.Toast
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NewContactDetail
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed.NewContactItem
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ItemContactBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ItemContactHeaderBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.ContactDiffCallback
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref

class SelectContactAdapter(
    private val context: Context,
    private var contactList: List<NewContactItem>,
    private val selectedListCallback: (MutableSet<NewContactDetail>, Int) -> Unit,
) : RecyclerView.Adapter<RecyclerView.ViewHolder>(), Filterable {
    private var selectedList = mutableSetOf<NewContactDetail>()
    private var filteredList: List<NewContactItem> = contactList

    init {
        setHasStableIds(true)
    }

    override fun getItemViewType(position: Int): Int {
        return when (filteredList[position]) {
            is NewContactItem.Header -> VIEW_TYPE_HEADER
            is NewContactItem.Contact -> VIEW_TYPE_CONTACT
            else -> VIEW_TYPE_CONTACT
        }
    }

    inner class HeaderViewHolder(private val binding: ItemContactHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(letter: String) {
            binding.headerTitle.text = letter
        }
    }

    inner class SingleItemViewHolder(private val binding: ItemContactBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(contact: NewContactDetail) {
            binding.apply {
                setupUi(contact, absoluteAdapterPosition, binding)
            }
        }
    }

    private fun setupUi(
        contact: NewContactDetail, position: Int, binding: ItemContactBinding
    ) {
        binding.txtContactName.text =
            if (SharedPref.nameFormat) contact.contact.displayName else contact.contact.displayAlternativeName

        binding.clMain.setOnClickListener {
            setSelection(contact, position)
        }
    }

    private fun setSelection(contact: NewContactDetail, position: Int) {
        val isAdded = selectedList.any { it.contact.rawId == contact.contact.rawId }
        if (!isAdded) {
            selectedList.add(contact)
            if (selectedList.size > 25) {
                Toast.makeText(
                    context, context.getString(R.string.max_selection), Toast.LENGTH_SHORT
                ).show()
                selectedList.remove(contact)
                return
            }
            notifyItemChanged(position)
            selectedListCallback.invoke(selectedList, 1)
        } else {
            selectedList.remove(contact)
            notifyItemChanged(position)
            selectedListCallback.invoke(selectedList, 2)
        }

    }

    fun removeItemFromList(contact: NewContactDetail) {
        val isAdded = selectedList.any { it.contact.rawId == contact.contact.rawId }
        if (isAdded) {
            selectedList.remove(contact)
        }
        notifyDataSetChanged()
        selectedListCallback.invoke(selectedList, 2)
    }

    fun updateSelection(list: Set<NewContactDetail>) {
        selectedList = list.toMutableSet()
        selectedListCallback.invoke(selectedList, 1)
    }

    fun getPositionText(position: Int): String {
        return when (val item = filteredList[position]) {
            is NewContactItem.Contact -> {
                item.contact.contact.displayName[0].toString()
            }

            is NewContactItem.Header -> {
                item.letter
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_HEADER -> HeaderViewHolder(
                ItemContactHeaderBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
            )

            VIEW_TYPE_CONTACT -> SingleItemViewHolder(
                ItemContactBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
            )

            else -> SingleItemViewHolder(
                ItemContactBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
            )
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is HeaderViewHolder -> {
                val date = filteredList[position] as NewContactItem.Header
                holder.bind(date.letter)
            }

            is SingleItemViewHolder -> {
                val date = filteredList[position] as NewContactItem.Contact
                holder.bind(date.contact)
            }
        }
    }

    override fun getItemId(position: Int): Long {
        return filteredList[position].hashCode().toLong()
    }

    private fun isLastItemInSection(position: Int): Boolean {
        if (position + 1 < filteredList.size - 1) {
            return filteredList[position + 1] is NewContactItem.Header
        }
        return position == filteredList.size - 1
    }

    private fun isFirstItemInSection(position: Int): Boolean {
        if (position - 1 >= 0) {
            return filteredList[position - 1] is NewContactItem.Header
        }
        return true
    }

    fun updateList(newList: List<NewContactItem>) {
        val diffCallback = ContactDiffCallback(filteredList, newList)
        val diffResult = DiffUtil.calculateDiff(diffCallback)
        contactList = newList
        filteredList = contactList
        diffResult.dispatchUpdatesTo(this)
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
                    filterResults.values = contactList
                } else {
                    val filteredItems = contactList.filter { items ->
                        when (items) {
                            is NewContactItem.Contact -> {
                                items.contact.contact.displayName.contains(
                                    constraint, true
                                ) || if (items.contact.numbers.isNotEmpty()) {
                                    items.contact.numbers.any {
                                        it.number.contains(constraint, true)
                                    }
                                } else {
                                    items.contact.contact.number.contains(constraint, true)
                                }
                            }

                            else -> false
                        }
                    }
                    filterResults.values = filteredItems
                }
                return filterResults
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                filteredList = results?.values as List<NewContactItem>? ?: mutableListOf()
                notifyDataSetChanged()
            }
        }
    }
}