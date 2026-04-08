package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.anum

import androidx.annotation.Keep

@Keep
enum class PhoneNumberType(var phoneType: String) {
    NO_LABEL("No label"),
    MOBILE("Mobile"),
    WORK("Work"),
    HOME("Home"),
    MAIN("Main"),
    WORK_FAX("Work fax"),
    HOME_FAX("Home fax"),
    PAGER("Pager"),
    OTHER("Other"),
    CUSTOM("Custom")
}