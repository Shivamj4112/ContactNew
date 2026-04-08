package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref

class CountNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, p1: Intent?) {
        SharedPref.missedCount = 0
    }
}