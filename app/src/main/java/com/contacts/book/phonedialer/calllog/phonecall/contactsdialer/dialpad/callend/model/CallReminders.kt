package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.model

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.PrimaryKey

@Keep
@Entity(tableName = "callReminders")
data class CallReminders(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    var reminderTitle: String = "",
    var reminderTime: Long = -1L,
    var number: String = "",
)