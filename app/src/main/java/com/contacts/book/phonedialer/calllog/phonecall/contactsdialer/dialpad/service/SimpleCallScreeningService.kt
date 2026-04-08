package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service

import android.content.Context
import android.telecom.Call
import android.telecom.CallScreeningService
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.hasPermissions

class SimpleCallScreeningService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        if (hasPermissions(*CONTACT_PERMISSION)) {
            val number = callDetails.handle?.schemeSpecificPart
            when {
                number != null && SharedPref.unknownBlock -> {
                    if (isUnknownNumber(this, number)) {
                        respondToCall(callDetails, isBlocked = true)
                    }
                }

                else -> {
                    respondToCall(callDetails, isBlocked = false)
                }
            }
        }
    }

    private fun respondToCall(callDetails: Call.Details, isBlocked: Boolean) {
        val response = CallResponse.Builder()
            .setDisallowCall(isBlocked)
            .setRejectCall(isBlocked)
            .setSkipCallLog(isBlocked)
            .setSkipNotification(isBlocked)
            .build()
        respondToCall(callDetails, response)
    }

    private fun isUnknownNumber(context: Context, number: String): Boolean {
        val resolver = context.contentResolver
        val uri = android.provider.ContactsContract.PhoneLookup.CONTENT_FILTER_URI.buildUpon()
            .appendPath(number).build()
        val cursor = resolver.query(
            uri, arrayOf(android.provider.ContactsContract.PhoneLookup._ID),
            null, null, null
        )
        return cursor?.use { it.count == 0 } ?: true
    }
}