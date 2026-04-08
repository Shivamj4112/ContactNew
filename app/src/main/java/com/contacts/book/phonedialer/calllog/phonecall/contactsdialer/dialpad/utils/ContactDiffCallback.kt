package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils

import androidx.recyclerview.widget.DiffUtil
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed.ContactItem

class ContactDiffCallback(
    private val oldList: List<Any>,
    private val newList: List<Any>,
) : DiffUtil.Callback() {
    override fun getOldListSize(): Int {
        return oldList.size
    }

    override fun getNewListSize(): Int {
        return newList.size
    }

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        val oldItem = oldList[oldItemPosition]
        val newItem = newList[newItemPosition]

        return if (oldItem is ContactItem.Header && newItem is ContactItem.Header) {
            oldItem == newItem
        } else if (oldItem is ContactItem.Contact && newItem is ContactItem.Contact) {
            oldItem.contact.contact.rawId == newItem.contact.contact.rawId
        } else {
            false
        }
    }

    override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        val oldItem = oldList[oldItemPosition]
        val newItem = newList[newItemPosition]

        return if (oldItem is ContactItem.Header && newItem is ContactItem.Header) {
            oldItem == newItem
        } else if (oldItem is ContactItem.Contact && newItem is ContactItem.Contact) {
            oldItem.contact.contact.rawId == newItem.contact.contact.rawId
        } else {
            false
        }
    }
}