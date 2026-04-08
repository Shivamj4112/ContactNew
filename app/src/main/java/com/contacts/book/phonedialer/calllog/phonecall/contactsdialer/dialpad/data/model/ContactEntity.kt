package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.concurrent.TimeUnit

@Keep
@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey
    var rawId: Long? = -1,
    var contactId: Long,
    var accountType: String? = "",
    var accountName: String? = "",
    val displayName: String = "",
    val number: String,
    val normalizedNumber: String,
    val labelType: Int,
    val displayAlternativeName: String = "",
    val photoUri: String? = "",
    val colorType: String? = "gradiant_1",
    val starred: Int? = 0,
    val lookupKey: String? = "",
    val deleteDate: Long? = 0L,
    //0 - Not deleted || 1 - Deleted
    var isDeleted: Int? = 0,

    ) {
    fun getFullDeleteDate(): String {
        val inputDate = Date(deleteDate ?: 0L)
        return SimpleDateFormat("dd MMMM yyyy").format(inputDate)
    }


    fun getDeletionText(): Long {
        val dateFormat = SimpleDateFormat("dd-MM-yyyy")
        val deletionDate = dateFormat.parse(dateFormat.format(Date(deleteDate ?: 0L)))
        val currentDate = Calendar.getInstance().time
        val diffInMillis = currentDate.time - deletionDate.time
        val daysSinceDeletion = TimeUnit.MILLISECONDS.toDays(diffInMillis)
        return 30 - daysSinceDeletion
    }
}