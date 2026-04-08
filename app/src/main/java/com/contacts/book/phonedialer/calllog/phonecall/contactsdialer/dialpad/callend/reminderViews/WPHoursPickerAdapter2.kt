package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.reminderViews

import android.annotation.SuppressLint
import android.content.Context
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import java.util.Calendar

class WPHoursPickerAdapter2 : WheelAdapter() {

    override fun getValue(context: Context, position: Int): String {
        return when (position) {
            1 ->  String.format(context.getString(R.string.numberPick), 1)
            2 -> String.format(context.getString(R.string.numberPick), 2)
            3 -> String.format(context.getString(R.string.numberPick), 3)
            4 -> String.format(context.getString(R.string.numberPick), 4)
            5 -> String.format(context.getString(R.string.numberPick), 5)
            6 -> String.format(context.getString(R.string.numberPick), 6)
            7 -> String.format(context.getString(R.string.numberPick), 7)
            8 -> String.format(context.getString(R.string.numberPick), 8)
            9 -> String.format(context.getString(R.string.numberPick), 9)
            10 -> String.format(context.getString(R.string.numberPick), 10)
            11 -> String.format(context.getString(R.string.numberPick), 11)
            12 -> String.format(context.getString(R.string.numberPick), 12)
            13 -> String.format(context.getString(R.string.numberPick), 13)
            14 -> String.format(context.getString(R.string.numberPick), 14)
            15 -> String.format(context.getString(R.string.numberPick), 15)
            16 -> String.format(context.getString(R.string.numberPick), 16)
            17 -> String.format(context.getString(R.string.numberPick), 17)
            18 -> String.format(context.getString(R.string.numberPick), 18)
            19 -> String.format(context.getString(R.string.numberPick), 19)
            20 -> String.format(context.getString(R.string.numberPick), 20)
            21 -> String.format(context.getString(R.string.numberPick), 21)
            22 -> String.format(context.getString(R.string.numberPick), 22)
            23 -> String.format(context.getString(R.string.numberPick), 23)
            else -> String.format(context.getString(R.string.numberPick), 0)
        }
    }

    override fun getPosition(vale: String): Int {
        return when (vale) {
            "1" -> 1
            "2" -> 2
            "3" -> 3
            "4" -> 4
            "5" -> 5
            "6" -> 6
            "7" -> 7
            "8" -> 8
            "9" -> 9
            "10" ->10
            "11" ->11
            "12" ->12
            "13" ->13
            "14" ->14
            "15" ->15
            "16" ->16
            "17" ->17
            "18" ->18
            "19" ->19
            "20" ->20
            "21" ->21
            "22" ->22
            "23" ->23
            else -> 0
        }
    }

    override fun getTextWithMaximumLength(): String {
        return "12"
    }

    @SuppressLint("DefaultLocale")
    fun setCurrentHour(wheelPicker: WheelPicker?) {
        if (wheelPicker == null) return
        val currentHour = Calendar.getInstance()[Calendar.HOUR_OF_DAY]
        val position = getPosition(currentHour.toString())
        if (position != -1) {
            wheelPicker.post { wheelPicker.scrollTo(position) }
        }
    }
}