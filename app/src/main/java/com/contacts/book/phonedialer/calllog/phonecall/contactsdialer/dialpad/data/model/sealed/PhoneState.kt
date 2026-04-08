package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed

import android.telecom.Call

sealed class PhoneState {
    object NoCall : PhoneState()
    class SingleCall(val call: Call) : PhoneState()
    class TwoCalls(val active: Call, val onHold: Call) : PhoneState()
}