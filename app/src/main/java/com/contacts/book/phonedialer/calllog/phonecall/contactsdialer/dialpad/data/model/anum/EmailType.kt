package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.anum

import androidx.annotation.Keep

@Keep
enum class EmailType(var type: String) {
    MOBILE("Mobile"), WORK("Work"), HOME("Home"), MAIN("Main"), OTHER("Other")
}