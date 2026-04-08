package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telecom.Call
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.CallManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.getStateCompat
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity.CallingActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.ACCEPT_CALL
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.DECLINE_CALL

class CallActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACCEPT_CALL -> {
                val calls = CallManager.calls

                val isCallRinging = calls.any { it.getStateCompat() == Call.STATE_RINGING }
                val isCallOnHold = calls.any { it.getStateCompat() == Call.STATE_HOLDING }
                val isCallRunning = calls.any { it.getStateCompat() == Call.STATE_ACTIVE }
                if (isCallRinging && isCallOnHold && isCallRunning && (calls.size - CallManager.getConferenceCalls().size) > 2) {
                    context.startActivity(CallingActivity.getStartIntent(context))
                } else {
                    context.startActivity(CallingActivity.getStartIntent(context))
                    CallManager.accept()
                }
            }

            DECLINE_CALL -> {
                CallService.isCallCutByMe = true
                CallManager.reject()
            }
        }
    }
}
