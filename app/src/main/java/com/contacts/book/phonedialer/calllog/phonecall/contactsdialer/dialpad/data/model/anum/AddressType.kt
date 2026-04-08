package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.anum

import androidx.annotation.Keep

@Keep
enum class AddressType(var type: String) {
    HOME("Home"),
    WORK("Work"),
    OTHER("Other")
}