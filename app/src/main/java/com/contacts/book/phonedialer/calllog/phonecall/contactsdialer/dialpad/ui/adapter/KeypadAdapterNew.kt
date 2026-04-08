package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.content.Context
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NewContactDetail
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ItemAddToContactBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ItemDialPadListBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ItemNewContactBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.removeSymbol

class KeypadAdapterNew(
    private val context: Context,
    private var contactList: List<NewContactDetail>,
    private val callback: (Int, NewContactDetail) -> Unit,
    private val footerCallback: (Int) -> Unit,
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var queryList: List<String> = listOf()
    private var queryNo: String = ""
    private var showNewContact = false
    private var showAddToContact = false


    companion object {
        private const val TYPE_CONTACT = 0
        private const val TYPE_NEW_CONTACT = 1
        private const val TYPE_ADD_TO_CONTACT = 2
    }

    private val digitToLetters = mapOf(
        '2' to listOf("a", "b", "c"),
        '3' to listOf("d", "e", "f"),
        '4' to listOf("g", "h", "i"),
        '5' to listOf("j", "k", "l"),
        '6' to listOf("m", "n", "o"),
        '7' to listOf("p", "q", "r", "s"),
        '8' to listOf("t", "u", "v"),
        '9' to listOf("w", "x", "y", "z")
    )

    inner class ContactViewHolder(val binding: ItemDialPadListBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class NewContactViewHolder(val binding: ItemNewContactBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class AddToContactViewHolder(val binding: ItemAddToContactBinding) :
        RecyclerView.ViewHolder(binding.root)


    override fun getItemCount(): Int {
        val footerCount =
            (if (showNewContact) 1 else 0) +
                    (if (showAddToContact) 1 else 0)

        return contactList.size + footerCount
    }

    override fun getItemViewType(position: Int): Int {

        // CONTACTS
        if (position < contactList.size) {
            return TYPE_CONTACT
        }

        // FOOTERS
        var index = contactList.size

        if (showNewContact) {
            if (position == index) return TYPE_NEW_CONTACT
            index++
        }

        if (showAddToContact) {
            if (position == index) return TYPE_ADD_TO_CONTACT
        }

        throw IllegalStateException("Invalid position")
    }

    fun updateFooterVisibility(
        showNewContact: Boolean,
        showAddToContact: Boolean
    ) {
        this.showNewContact = showNewContact
        this.showAddToContact = showAddToContact
        notifyDataSetChanged()
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {

            TYPE_CONTACT -> {
                ContactViewHolder(
                    ItemDialPadListBinding.inflate(
                        LayoutInflater.from(context), parent, false
                    )
                )
            }

            TYPE_NEW_CONTACT -> {
                NewContactViewHolder(
                    ItemNewContactBinding.inflate(
                        LayoutInflater.from(context), parent, false
                    )
                )
            }

            TYPE_ADD_TO_CONTACT -> {
                AddToContactViewHolder(
                    ItemAddToContactBinding.inflate(
                        LayoutInflater.from(context), parent, false
                    )
                )
            }

            else -> throw IllegalArgumentException("Unknown view type")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {

        when (holder.itemViewType) {

            TYPE_CONTACT -> {
                val contact = contactList[position]
                bindContact(holder as ContactViewHolder, contact)
            }

            TYPE_NEW_CONTACT -> {
                val h = holder as NewContactViewHolder
                h.binding.root.setOnClickListener {
                    footerCallback(10)
                }
            }

            TYPE_ADD_TO_CONTACT -> {
                val h = holder as AddToContactViewHolder
                h.binding.root.setOnClickListener {
                    footerCallback(11)
                }
            }
        }
    }

    private fun bindContact(holder: ContactViewHolder, contact: NewContactDetail) {
        holder.binding.apply {

            txtName.text = highlightT9Match(contact.contact.displayName, queryNo)

            val numberToDisplay =
                if (contact.numbers.isEmpty()) contact.contact.number.removeSymbol()
                else contact.numbers.firstOrNull { it.isPrimary == 1 }?.number?.removeSymbol()
                    ?: contact.numbers.first().number.removeSymbol()

            txtNumber.text = highlightPhoneNumberMatch(numberToDisplay, queryNo)

            root.setOnClickListener { callback(0, contact) }
            ivMessage.setOnClickListener { callback(1, contact) }
            ivCall.setOnClickListener { callback(2, contact) }
        }
    }

    private fun highlightT9Match(fullName: String, digits: String): SpannableString {
        val spannable = SpannableString(fullName)
        if (digits.isEmpty()) return spannable

        val regexList = digits.mapNotNull { digit ->
            digitToLetters[digit]?.joinToString("")?.let { "[$it]" }
        }

        var startIndex = 0
        regexList.forEach { pattern ->
            val regex = Regex(pattern, RegexOption.IGNORE_CASE)
            val match = regex.find(fullName, startIndex)
            match?.let {
                spannable.setSpan(
                    ForegroundColorSpan(ContextCompat.getColor(context, R.color.green)),
                    it.range.first,
                    it.range.last + 1,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                startIndex = it.range.last + 1
            }
        }

        return spannable
    }

    private fun highlightPhoneNumberMatch(number: String, query: String): SpannableString {
        val spannable = SpannableString(number)
        if (query.isEmpty() || !number.contains(query)) return spannable

        val start = number.indexOf(query)
        spannable.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(context, R.color.green)),
            start,
            start + query.length,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        return spannable
    }

    fun submitList(list: List<NewContactDetail>, queryList: List<String>, queryNo: String) {
        this.queryList = queryList
        this.queryNo = queryNo
        this.contactList = list
        notifyDataSetChanged()
    }
}
