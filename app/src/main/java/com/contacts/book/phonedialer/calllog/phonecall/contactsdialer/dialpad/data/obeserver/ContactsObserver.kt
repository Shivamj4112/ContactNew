package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.obeserver

import android.database.ContentObserver
import android.net.Uri
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.ContactViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isChangeMy

class ContactsObserver(
    private val contactViewModel: ContactViewModel,
) : ContentObserver(null) {

    private var lastChangeTimestamp = 0L
    private val debounceTime = 1000L
    override fun onChange(selfChange: Boolean, uri: Uri?) {
        super.onChange(selfChange, uri)

        val now = System.currentTimeMillis()
        if (now - lastChangeTimestamp < debounceTime) return
        lastChangeTimestamp = now

        if (selfChange || uri != null) {
            val contactIds = contactViewModel.deleteUri()
            if (contactIds.isNotEmpty()) {
                if (SharedPref.showRecyclerList) {
                    contactViewModel.insertAll(contactIds)
                } else {
                    contactViewModel.deleteContact(contactIds)
                }
            }
            if (!isChangeMy) {
                contactViewModel.getCursorData()
            }
            if (SharedPref.showRecyclerList) {
                contactViewModel.deleteContactForRecyclerBin()
            }
        }
    }
}