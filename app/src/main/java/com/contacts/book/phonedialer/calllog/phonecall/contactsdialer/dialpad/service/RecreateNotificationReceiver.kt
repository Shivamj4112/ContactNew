package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.database.ContactDatabase
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.CallNotificationManager

class RecreateNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, p1: Intent?) {
        context?.let {
            CallNotificationManager(
                it, ContactDatabase.getDatabase(it).contactDao()
            ).setupNotification()
        }
    }
}