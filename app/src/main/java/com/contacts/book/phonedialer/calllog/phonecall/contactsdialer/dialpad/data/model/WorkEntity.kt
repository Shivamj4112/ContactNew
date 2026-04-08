package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Keep
@Entity(
    tableName = "workInfo",
    foreignKeys = [ForeignKey(
        entity = ContactEntity::class,
        parentColumns = ["rawId"],
        childColumns = ["rawId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["rawId"])]
)
data class WorkEntity(
    @PrimaryKey
    val rawId: Long = 0L,
    val company: String = "",
    val title: String = "",
    val department: String = "",
)