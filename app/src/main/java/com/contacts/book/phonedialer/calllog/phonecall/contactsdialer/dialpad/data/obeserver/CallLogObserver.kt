package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.obeserver

import android.database.ContentObserver
import android.net.Uri
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.ContactViewModel

class CallLogObserver(
    private val contactViewModel: ContactViewModel,
) : ContentObserver(null) {

    override fun onChange(selfChange: Boolean, uri: Uri?) {
        super.onChange(selfChange, uri)
        if (uri != null) {
            contactViewModel.fetchRecentData()
        }
    }
}