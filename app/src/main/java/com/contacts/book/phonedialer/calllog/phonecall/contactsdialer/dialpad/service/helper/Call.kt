package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper

import android.telecom.Call
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isQPlus
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isSPlus

private val OUTGOING_CALL_STATES = arrayOf(
    Call.STATE_CONNECTING,
    Call.STATE_DIALING,
    Call.STATE_SELECT_PHONE_ACCOUNT
)

fun Call?.isConference(): Boolean =
    this?.details?.hasProperty(Call.Details.PROPERTY_CONFERENCE) == true

fun Call?.getStateCompat(): Int {
    return when {
        this == null -> Call.STATE_DISCONNECTED
        isSPlus() -> details.state
        else -> state
    }
}

fun Call.hasCapability(capability: Int): Boolean = (details.callCapabilities and capability) != 0

fun Call.isOutgoing(): Boolean {
    return if (isQPlus()) {
        details.callDirection == Call.Details.DIRECTION_OUTGOING
    } else {
        OUTGOING_CALL_STATES.contains(getStateCompat())
    }
}

fun Call?.getCallDuration(): Int {
    return if (this != null) {
        val connectTimeMillis = details.connectTimeMillis
        if (connectTimeMillis == 0L) {
            return 0
        }
        ((System.currentTimeMillis() - connectTimeMillis) / 1000).toInt()
    } else {
        0
    }
}