package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service

import android.annotation.SuppressLint
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.telecom.TelecomManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CALL_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getHandleToUse
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.hasPermissions
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isDefaultDialer
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.telecomManager

class NotificationActionReceiver : BroadcastReceiver() {
    @SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == "ACTION_CALL_FUNCTION") {
            val phoneNumber = intent.getStringExtra("phoneNumber") ?: return
            if (context.isDefaultDialer()) {
                if (context.hasPermissions(*CALL_PERMISSION)) {
                    context.getHandleToUse(intent, phoneNumber) { handle ->
                        if (handle != null) {
                            Bundle().apply {
                                putParcelable(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, handle)
                                putBoolean(TelecomManager.EXTRA_START_CALL_WITH_VIDEO_STATE, false)
                                putBoolean(TelecomManager.EXTRA_START_CALL_WITH_SPEAKERPHONE, false)
                                context.telecomManager.placeCall(
                                    Uri.fromParts("tel", phoneNumber, null),
                                    this
                                )
                            }
                        }
                    }
                }
            }
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(625)
        }
    }
}