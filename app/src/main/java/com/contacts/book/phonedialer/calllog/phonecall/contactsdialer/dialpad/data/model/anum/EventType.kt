package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.anum

import androidx.annotation.Keep

@Keep
enum class EventType(var eventType: String) {
    BIRTH_DAY("Birthday"), ANNIVERSARY("Anniversary"), OTHER("Other")
}