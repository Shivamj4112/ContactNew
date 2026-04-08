package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Keep
@Entity(
    tableName = "website",
    foreignKeys = [ForeignKey(
        entity = ContactEntity::class,
        parentColumns = ["rawId"],
        childColumns = ["rawId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["rawId"])]
)
data class WebsiteEntity(
    @PrimaryKey
    val id: Long = 0L,
    val rawId: Long,
    val website: String,
)