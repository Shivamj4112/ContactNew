package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model

import android.content.Context
import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Keep
@Entity(tableName = "recent")
data class RecentEntity(
    @PrimaryKey
    val callId: String,
    val phoneNumber: String,
    val callDate: Long,
    val callType: Int,
    val callDuration: Long,
    var simSlot: Int,
    var simSlot1: String,
    val name: String,
    val normalizeNumber: String,
    val profilePic: String,
) {
    fun getTimeValue(): String {
        val inputDate = Date(callDate)
        return SimpleDateFormat("hh:mm a", Locale(SharedPref.language)).format(inputDate)
    }

    fun getCallDuration(context: Context): String {
        if (callDuration == 0L) {
            return ""
        } else {
            val hours = callDuration.toInt() / 3600
            val minutes = (callDuration.toInt() % 3600) / 60
            val remainingSeconds = callDuration.toInt() % 60
            return if (hours > 0) {
                ", $hours ${context.getString(R.string.hr)} $minutes ${context.getString(R.string.mins)} $remainingSeconds ${
                    context.getString(
                        R.string.secs
                    )
                }"
            } else if (minutes > 0) {
                ", $minutes ${context.getString(R.string.mins)} $remainingSeconds ${
                    context.getString(
                        R.string.secs
                    )
                }"
            } else {
                ", $remainingSeconds ${
                    if (remainingSeconds == 1)
                        context.getString(
                            R.string.sec
                        ) else context.getString(
                        R.string.secs
                    )
                }"
            }
        }
    }
}