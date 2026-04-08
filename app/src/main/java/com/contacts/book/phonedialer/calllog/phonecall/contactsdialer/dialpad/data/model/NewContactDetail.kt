package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model

import androidx.room.Embedded
import androidx.room.Relation

data class NewContactDetail(
    @Embedded val contact: ContactEntity,
    @Relation(
        parentColumn = "rawId",
        entityColumn = "rawId"
    )
    val conicalNames: ConicalNamesEntity? = null,

    @Relation(
        parentColumn = "rawId",
        entityColumn = "rawId"
    )
    val numbers: List<PhoneNumberEntity> = emptyList(),
)