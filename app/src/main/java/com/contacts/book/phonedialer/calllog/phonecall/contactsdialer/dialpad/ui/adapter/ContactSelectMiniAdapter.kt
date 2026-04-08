package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NewContactDetail
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.AdapterContactRecentSelectedItemBinding

class ContactSelectMiniAdapter(
    private val context: Context,
    private val removeCallback: (NewContactDetail) -> Unit,
) : RecyclerView.Adapter<ContactSelectMiniAdapter.ViewHolder>() {

    private val contactList = mutableListOf<NewContactDetail>()

    init {
        setHasStableIds(true)
    }

    inner class ViewHolder(val binding: AdapterContactRecentSelectedItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            AdapterContactRecentSelectedItemBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun getItemId(position: Int): Long {
        return contactList[position].contact.rawId.hashCode().toLong()
    }

    override fun getItemCount(): Int {
        return contactList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.selectName.text =
            contactList[holder.bindingAdapterPosition].contact.displayName
        holder.binding.removeNumber.setOnClickListener {
            removeCallback.invoke(contactList[holder.bindingAdapterPosition])
        }
    }

    fun updateList(newList: List<NewContactDetail>) {
        val diffCallback = object : DiffUtil.Callback() {
            override fun getOldListSize() = contactList.size
            override fun getNewListSize() = newList.size

            override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                return contactList[oldItemPosition].contact.rawId == newList[newItemPosition].contact.rawId
            }

            override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                return contactList[oldItemPosition] == newList[newItemPosition]
            }
        }

        val diffResult = DiffUtil.calculateDiff(diffCallback)

        contactList.clear()
        contactList.addAll(newList)

        diffResult.dispatchUpdatesTo(this)
    }
}