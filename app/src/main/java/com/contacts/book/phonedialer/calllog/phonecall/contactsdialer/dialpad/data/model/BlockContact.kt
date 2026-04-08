package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model

import androidx.annotation.Keep

@Keep
data class BlockContact(
    var id: String = "",
    var originalNumber: String = "",
    var e164Number: String = "",
    var contactName: String = "",
)