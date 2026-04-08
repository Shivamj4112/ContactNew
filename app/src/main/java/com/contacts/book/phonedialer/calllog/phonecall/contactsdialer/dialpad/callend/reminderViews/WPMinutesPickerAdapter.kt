package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.reminderViews

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import java.util.Calendar

class WPMinutesPickerAdapter : WheelAdapter() {
    override fun getValue(context: Context, position: Int): String {
        if (position < 10)
            return String.format(context.getString(R.string.numberPick), position)

        return String.format(context.getString(R.string.numberPick), position)
    }

    override fun getPosition(vale: String): Int {
        return when (vale) {
            "00" -> 0
            "01" -> 1
            "02" -> 2
            "03" -> 3
            "04" -> 4
            "05" -> 5
            "06" -> 6
            "07" -> 7
            "08" -> 8
            "09" -> 9
            else -> vale.toInt()
        }
    }

    override fun getTextWithMaximumLength(): String {
        return "00"
    }

    @SuppressLint("DefaultLocale")
    fun setCurrentMin(wheelPicker: WheelPicker?) {
        if (wheelPicker == null) return

        val currentMinute = Calendar.getInstance()[Calendar.MINUTE]

        val position = getPosition(currentMinute.toString())
        Log.d("DEBUGAMUL", "Current Minute: $currentMinute, Position: $position")

        if (position != -1) {
            wheelPicker.post { wheelPicker.scrollTo(position) }
        }
    }
}