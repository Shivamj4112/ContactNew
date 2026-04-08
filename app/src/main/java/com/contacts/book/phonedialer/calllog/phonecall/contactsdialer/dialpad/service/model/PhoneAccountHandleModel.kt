package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.model

import androidx.annotation.Keep

@Keep
data class PhoneAccountHandleModel(
    val packageName: String,
    val className: String,
    val id: String
)