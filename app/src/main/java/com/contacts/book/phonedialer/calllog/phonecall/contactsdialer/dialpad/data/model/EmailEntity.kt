package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Keep
@Entity(
    tableName = "email",
    foreignKeys = [ForeignKey(
        entity = ContactEntity::class,
        parentColumns = ["rawId"],
        childColumns = ["rawId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["rawId"])]
)
data class EmailEntity(
    @PrimaryKey
    val id: Long = 0L,
    val rawId: Long,
    val emailAddress: String,
    val type: Int,
    val label: String,
)