package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.RelationsEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.AdapterContactDetailRelationlistBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertEnglishLabelToAnyLanguage
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.visible
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalTypeRelationEnum

class ContactDetailRelationListAdapter(
    private val context: Context,
    private val relationList: List<RelationsEntity>,
) : RecyclerView.Adapter<ContactDetailRelationListAdapter.MyViewHolder>() {

    inner class MyViewHolder(val binding: AdapterContactDetailRelationlistBinding) :
        ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        return MyViewHolder(
            AdapterContactDetailRelationlistBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return relationList.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        holder.binding.apply {
            if (relationList.size - 1 == position) {
                viewLine.gone()
            } else {
                viewLine.visible()
            }
            label.text = convertEnglishLabelToAnyLanguage(
                context,
                getOriginalTypeRelationEnum(relationList[position].type).type
            )

            relationName.text = relationList[position].name
        }
    }
}