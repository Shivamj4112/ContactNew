package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Keep
@Entity(
    tableName = "address",
    foreignKeys = [ForeignKey(
        entity = ContactEntity::class,
        parentColumns = ["rawId"],
        childColumns = ["rawId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["rawId"])]
)
data class AddressEntity(
    @PrimaryKey
    val id: Long = 0L,
    val rawId: Long = -1L,
    val street: String = "",
    val poBox: String = "",
    val neighborhood: String = "",
    val city: String = "",
    val region: String = "",
    val postcode: String = "",
    val country: String = "",
    val formattedAddress: String = "",
    val type: Int = -1,
)