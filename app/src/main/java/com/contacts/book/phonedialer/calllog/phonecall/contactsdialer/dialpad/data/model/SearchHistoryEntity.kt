package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date

@Keep
@Entity(tableName = "searchHistory")
class SearchHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val contactId: Long,
    val displayName: String,
    val displayAlternativeName: String,
    val searchTimestamp: Long,
    val number: String,
    val normalizedNumber: String,
) {

    fun getDateHeading(): String {
        val inputDate = Date(searchTimestamp)

        val inputCalendar = Calendar.getInstance().apply {
            timeInMillis = searchTimestamp
        }

        val currentDate = Calendar.getInstance()

        return when {
            isSameDay(inputCalendar, currentDate) -> SimpleDateFormat("hh:mm aa").format(inputDate)
            else -> SimpleDateFormat("dd MMMM yyyy").format(inputDate)
        }
    }

    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH) &&
                cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH)
    }
}