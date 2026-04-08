package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Int.getFormattedDuration(forceShowHours: Boolean = false): String {
    val sb = StringBuilder(8)
    val hours = this / 3600
    val minutes = this % 3600 / 60
    val seconds = this % 60

    if (this >= 3600) {
        sb.append(String.format(Locale.getDefault(), "%02d", hours)).append(":")
    } else if (forceShowHours) {
        sb.append("0:")
    }

    sb.append(String.format(Locale.getDefault(), "%02d", minutes))
    sb.append(":").append(String.format(Locale.getDefault(), "%02d", seconds))
    return sb.toString()
}

fun Long.convertToTime(pattern: String = "hh:mm a"): String {
    val inputTime = Date(this)
    return try {
        SimpleDateFormat(pattern, Locale.getDefault()).format(inputTime)
    } catch (e: Exception) {
        SimpleDateFormat(pattern, Locale.ENGLISH).format(inputTime)
    }
}