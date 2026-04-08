package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Keep
@Entity(
    tableName = "phone_numbers",
    foreignKeys = [ForeignKey(
        entity = ContactEntity::class,
        parentColumns = ["rawId"],
        childColumns = ["rawId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["rawId"])]
)
data class PhoneNumberEntity(
    @PrimaryKey
    val id: Long = 0L,
    val rawId: Long,
    val accountType: String,
    val accountName: String,
    val number: String,
    val normalizedNumber: String,
    val labelType: Int,
    var isWhatsapp: Boolean,
    val labelText: String,
    val isPrimary: Int,
)