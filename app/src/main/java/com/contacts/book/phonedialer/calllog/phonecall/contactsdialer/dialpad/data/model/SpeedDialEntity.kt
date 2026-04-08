package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.PrimaryKey

@Keep
@Entity(tableName = "speedDial")
class SpeedDialEntity(
    @PrimaryKey
    val speedDialNo: Int,
    val contactId: Long,
    val rawId: Long,
    val accountType: String,
    val accountName: String,
    val number: String,
    val normalizedNumber: String,
    val displayName: String,
    val displayAlternativeName: String,
    val labelType: Int,
    val labelText: String,
    val colorType: String? = "gradiant_1",
    val photoUri: String,
    val starred: Int,
    val lookupKey: String?,
)