package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import android.widget.SectionIndexer
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NewContactDetail
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed.NewContactItem
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ItemContactBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ItemContactHeaderBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import java.util.Locale

class ContactAdapter(
    private var contactList: List<NewContactItem>,
    private val moreItemCallback: (NewContactDetail) -> Unit,
) : RecyclerView.Adapter<RecyclerView.ViewHolder>(), Filterable {

    private var filteredList: List<NewContactItem> = contactList

    override fun getItemViewType(position: Int): Int {
        return when (filteredList[position]) {
            is NewContactItem.Header -> VIEW_TYPE_HEADER
            is NewContactItem.Contact -> VIEW_TYPE_CONTACT
        }
    }

    inner class ContactViewHolder(private val binding: ItemContactBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(contact: NewContactDetail) {
            binding.apply {
                txtContactName.text = if (SharedPref.nameFormat) contact.contact.displayName else contact.contact.displayAlternativeName
                clMain.setOnClickListener {
                    moreItemCallback.invoke(contact)
                }
            }
        }
    }

    inner class HeaderViewHolder(private val binding: ItemContactHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(letter: String) {
            binding.headerTitle.text = letter
        }
    }

    fun updateList(newList: List<NewContactItem>) {
        contactList = newList
        filteredList = contactList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_HEADER -> HeaderViewHolder(
                ItemContactHeaderBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
            )

           VIEW_TYPE_CONTACT ->
               ContactViewHolder(
                   ItemContactBinding.inflate(LayoutInflater.from(parent.context), parent, false)
               )

            else -> ContactViewHolder(
                ItemContactBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            )
        }

    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is HeaderViewHolder -> {
                val date = filteredList[position] as NewContactItem.Header
                holder.bind(date.letter)
            }

            is ContactViewHolder -> {
                val date = filteredList[position] as NewContactItem.Contact
                holder.bind(date.contact)
            }
        }
    }

    fun getContactListSize(): Int {
        return filteredList.count { it is NewContactItem.Contact }
    }

    override fun getItemId(position: Int): Long {
        return filteredList[position].hashCode().toLong()
    }

    override fun getItemCount(): Int {
        return filteredList.size
    }

    fun getItemByPosition(position: Int): NewContactItem {
        return filteredList[position]
    }

    fun getPositionText(position: Int): String {
        return when (val item = filteredList[position]) {
            is NewContactItem.Contact -> {
                item.contact.contact.displayName[0].toString()
            }

            is NewContactItem.Header -> {
                item.letter
            }

            else -> ""
        }
    }


//    override fun getSections(): Array<String> {
//        val sections = ArrayList<String>()
//        mSectionPositions = ArrayList()
//        for (i in filteredList.indices) {
//            val item = filteredList[i]
//            if (item is NewContactItem.Contact) {
//                val displayName = item.contact.contact.displayName
//                val section = displayName[0].toString().uppercase(Locale.getDefault())
//                if (!sections.contains(section)) {
//                    sections.add(section)
//                    mSectionPositions!!.add(i)
//                }
//            }
//        }
//        return sections.toTypedArray()
//    }

    private var selected: HashSet<Int> = hashSetOf()

    fun getSelection(): HashSet<Int> = selected

//    fun selectRange(start: Int, end: Int, selected: Boolean) {
//        for (i in start..end) {
//            val item = getItem(i)
//            if (item is NewContactItem.Contact) {
//                val isAdded =
//                    selectedList.any { it.contact.rawId == item.contact.contact.rawId }
//                if (!isAdded) {
//                    this.selected.add(i)
//                    selectedList.add(item.contact)
//                } else {
//                    this.selected.remove(i)
//                    selectedList.remove(item.contact)
//                }
//            }
//        }
//        checkBoxVisible = true
//        notifyItemRangeChanged(start, end - start + 1, selected)
//        selectedListCallback.invoke(selectedList, checkBoxVisible)
//    }

//    override fun getPositionForSection(p0: Int): Int {
//        return mSectionPositions!![p0]
//    }

//    override fun getSectionForPosition(p0: Int): Int {
//        return 0
//    }

    companion object {
        const val VIEW_TYPE_HEADER = 0
        const val VIEW_TYPE_CONTACT = 1
    }

    fun getItem(position: Int): NewContactItem? {
        return if (position in filteredList.indices) filteredList[position] else null
    }

    fun isLastItemPos(position: Int): Int {
        var finalPos = 0
        for (i in 0 until position - 1) {
            if (filteredList[i] is NewContactItem.Contact) {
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
                    filterResults.values = contactList
                } else {
                    val filteredContacts = contactList.filter { item ->
                        item is NewContactItem.Contact &&
                                (item.contact.contact.displayName.contains(constraint, true) ||
                                        if (item.contact.numbers.isNotEmpty()) {
                                            item.contact.numbers.any {
                                                it.number.contains(constraint, true)
                                            }
                                        } else {
                                            item.contact.contact.number.contains(constraint, true)
                                        })
                    }
                    val filteredHeaders = mutableListOf<NewContactItem>()
                    var lastHeader: NewContactItem.Header? = null

                    contactList.forEach { item ->
                        when (item) {
                            is NewContactItem.Header -> lastHeader = item
                            is NewContactItem.Contact -> {
                                if (filteredContacts.contains(item) && lastHeader != null && !filteredHeaders.contains(
                                        lastHeader!!
                                    )
                                ) {
                                    filteredHeaders.add(lastHeader!!)
                                }
                                if (filteredContacts.contains(item)) {
                                    filteredHeaders.add(item)
                                }
                            }
                        }
                    }
                    filterResults.values = filteredHeaders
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