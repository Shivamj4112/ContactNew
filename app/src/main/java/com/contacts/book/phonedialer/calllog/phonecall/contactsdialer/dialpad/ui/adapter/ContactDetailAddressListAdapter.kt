package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.AddressEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.AdapterContactDetailAddresslistBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertEnglishLabelToAnyLanguage
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.visible
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalTypeAddressEnum

class ContactDetailAddressListAdapter(
    private val context: Context,
    private val addressList: List<AddressEntity>,
) : RecyclerView.Adapter<ContactDetailAddressListAdapter.MyViewHolder>() {

    inner class MyViewHolder(val binding: AdapterContactDetailAddresslistBinding) :
        ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        return MyViewHolder(
            AdapterContactDetailAddresslistBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return addressList.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        holder.binding.apply {
            if (addressList.size - 1 == position) {
                viewLine.gone()
            } else {
                viewLine.visible()
            }
            label.text = convertEnglishLabelToAnyLanguage(
                context,
                getOriginalTypeAddressEnum(addressList[position].type).type
            )
            address.text = addressList[position].formattedAddress
        }
    }
}