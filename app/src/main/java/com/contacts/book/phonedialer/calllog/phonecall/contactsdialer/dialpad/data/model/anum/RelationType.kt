package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.anum

import androidx.annotation.Keep

@Keep
enum class RelationType(var type: String) {
    PARENT("Parent"),
    MOTHER("Mother"),
    FATHER("Father"),
    BROTHER("Brother"),
    SISTER("Sister"),
    SPOUSE("Spouse"),
    CHILD("Child"),
    FRIEND("Friend"),
    RELATIVE("Relative"),
    DOMESTIC_PARTNER("Domestic partner"),
    PARTNER("Partner"),
    MANAGER("Manager"),
    ASSISTANT("Assistant"),
    REFERENCE("Reference")
}