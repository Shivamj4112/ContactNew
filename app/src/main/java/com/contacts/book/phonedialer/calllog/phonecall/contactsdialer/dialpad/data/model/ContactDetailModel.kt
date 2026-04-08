package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model

import androidx.room.Embedded
import androidx.room.Relation

data class ContactDetailModel(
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

    @Relation(
        parentColumn = "rawId",
        entityColumn = "rawId"
    )
    val emails: List<EmailEntity> = emptyList(),

    @Relation(
        parentColumn = "rawId",
        entityColumn = "rawId"
    )
    val websites: List<WebsiteEntity> = emptyList(),

    @Relation(
        parentColumn = "rawId",
        entityColumn = "rawId"
    )
    val events: List<EventEntity> = emptyList(),

    @Relation(
        parentColumn = "rawId",
        entityColumn = "rawId"
    )
    val notes: List<NoteEntity> = emptyList(),

    @Relation(
        parentColumn = "rawId",
        entityColumn = "rawId"
    )
    val relations: List<RelationsEntity> = emptyList(),

    @Relation(
        parentColumn = "rawId",
        entityColumn = "rawId"
    )
    val workInfo: WorkEntity? = null,

    @Relation(
        parentColumn = "rawId",
        entityColumn = "rawId"
    )
    val address: List<AddressEntity> = emptyList(),
)