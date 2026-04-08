package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model

import android.telecom.PhoneAccountHandle
import androidx.annotation.Keep

@Keep
data class SIMAccount(
    val id: Int,
    val handle: PhoneAccountHandle,
    val label: String,
    val phoneNumber: String
)
