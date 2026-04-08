package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed.RecentItem
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.AdapterContactRecentSelectedItemBinding

class RecentSelectMiniAdapter(
    private val context: Context,
    private val removeCallback: (RecentItem.Recent) -> Unit,
) : RecyclerView.Adapter<RecentSelectMiniAdapter.ViewHolder>() {

    private val contactList = mutableListOf<RecentItem.Recent>()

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

    override fun getItemCount(): Int {
        return contactList.size
    }

    override fun getItemId(position: Int): Long {
        return contactList[position].recent.callId.hashCode().toLong()
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.selectName.text =
            contactList[holder.bindingAdapterPosition].recent.name.ifEmpty { contactList[holder.bindingAdapterPosition].recent.phoneNumber }
        holder.binding.removeNumber.setOnClickListener {
            removeCallback.invoke(contactList[holder.bindingAdapterPosition])
        }
    }

    fun updateList(newList: List<RecentItem.Recent>) {
        val diffCallback = object : DiffUtil.Callback() {
            override fun getOldListSize() = contactList.size
            override fun getNewListSize() = newList.size

            override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                return contactList[oldItemPosition].recent.callId == newList[newItemPosition].recent.callId
            }

            override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                return contactList[oldItemPosition] == newList[newItemPosition]
            }
        }

        val diffResult = DiffUtil.calculateDiff(diffCallback)

        contactList.clear()
        contactList.addAll(newList)
        diffResult.dispatchUpdatesTo(this)
        notifyDataSetChanged()
    }
}