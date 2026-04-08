package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.PrimaryKey

@Keep
@Entity(tableName = "quickResponse")
class QuickResponseModel(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val message: String,
)