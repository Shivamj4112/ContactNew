package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NewContactDetail
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.AdapterSpeeddialContactListBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.setHighLightedText

class SpeedDialContactListAdapter(
    private val context: Context,
    private var contactList: List<NewContactDetail>,
    private val callback: (NewContactDetail) -> Unit,
) : RecyclerView.Adapter<SpeedDialContactListAdapter.KeypadViewHolder>() {

    private var queryName: String = ""
    private var queryNo: String = ""

    inner class KeypadViewHolder(val binding: AdapterSpeeddialContactListBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KeypadViewHolder {
        return KeypadViewHolder(
            AdapterSpeeddialContactListBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return contactList.size
    }

    override fun onBindViewHolder(holder: KeypadViewHolder, position: Int) {
        holder.binding.apply {
            val contact = contactList[position]
            txtName.text = contact.contact.displayName

            txtNumber.text = String.format(
                context.getString(
                    R.string.number_format
                ),
                if (contact.numbers.isEmpty()) contact.contact.number else if (contact.numbers.any { it.isPrimary == 1 }) contact.numbers.first { it.isPrimary == 1 }.normalizedNumber else contact.numbers.first().normalizedNumber

            )

            if (contact.contact.displayName.contains(
                    queryName,
                    true
                ) || contact.contact.displayName.contains(queryName)
            ) {
                txtName.setHighLightedText(queryName, context.getColor(R.color.green))
            } else {
                txtName.setHighLightedText("", context.getColor(R.color.green))
            }

            if (contact.numbers.any {
                    it.number.contains(queryNo)
                }
            ) {
                txtNumber.setHighLightedText(queryNo, context.getColor(R.color.green))
            } else {
                txtNumber.setHighLightedText("", context.getColor(R.color.green))
            }
            root.setOnClickListener {
                callback.invoke(contact)
            }
        }
    }


    fun submitList(list: List<NewContactDetail>, queryNo: String) {
        val hasText = queryNo.any { it.isLetter() }
        val hasNumber = queryNo.any { it.isDigit() }

        this.queryName = if (hasText) queryNo else ""
        this.queryNo = if (hasNumber) queryNo else ""
        contactList = list
        notifyDataSetChanged()
    }
}