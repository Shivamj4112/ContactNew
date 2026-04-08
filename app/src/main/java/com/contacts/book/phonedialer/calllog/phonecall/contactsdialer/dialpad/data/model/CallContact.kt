package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model

import androidx.annotation.Keep

@Keep
data class CallContact(
    var rawId: Long,
    var name: String,
    var photoUri: String,
    var number: String,
    var numberLabel: String,
    var mostRecent: String,
    var isWhatsApp: Boolean,
    var isConference: Boolean,
)

@Keep
data class CallerInfo(
    var rawId: Long?,
    var name: String,
    var photoUri: String,
    var number: String,
    var numberLabelType: Int,
)
