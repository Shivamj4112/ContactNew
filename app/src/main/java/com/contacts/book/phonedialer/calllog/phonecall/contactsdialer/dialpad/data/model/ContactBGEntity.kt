package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.PrimaryKey

@Keep
@Entity(tableName = "contactBG")
data class ContactBGEntity(
    @PrimaryKey
    val rawId: Long = -1L,
    val callBgFromType: Int = -1,
    val callBgFromGallery: String = "",
    val callBgFromDrawable: String = "bg8",
)