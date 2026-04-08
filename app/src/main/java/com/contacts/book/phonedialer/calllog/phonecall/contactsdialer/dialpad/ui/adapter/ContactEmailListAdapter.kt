package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.EmailEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.AdapterContactEmaillistBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertEnglishLabelToAnyLanguage
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalTypeEmailEnum

class ContactEmailListAdapter(
    private val context: Context,
    private val emailList: List<EmailEntity>,
    private val callBack: (String) -> Unit,
) : RecyclerView.Adapter<ContactEmailListAdapter.MyViewHolder>() {

    inner class MyViewHolder(val binding: AdapterContactEmaillistBinding) :
        ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        return MyViewHolder(
            AdapterContactEmaillistBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return emailList.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        holder.binding.apply {
            email.text = emailList[position].emailAddress
            label.text =
                convertEnglishLabelToAnyLanguage(
                    context,
                    getOriginalTypeEmailEnum(emailList[position].type).type
                )
        }
        holder.itemView.setOnClickListener {
            callBack.invoke(emailList[position].emailAddress)
        }
    }
}