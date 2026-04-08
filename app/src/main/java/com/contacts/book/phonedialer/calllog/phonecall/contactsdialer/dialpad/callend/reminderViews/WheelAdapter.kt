package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.reminderViews

import android.content.Context


abstract class WheelAdapter {
    abstract fun getValue(context: Context, position: Int): String

    abstract fun getPosition(vale: String): Int

    abstract fun getTextWithMaximumLength(): String

    open fun getSize(): Int = -1

    open fun getMinValidIndex(): Int? {
        return null
    }

    open fun getMaxValidIndex(): Int? {
        return null
    }

    var picker: WheelPicker? = null

    fun notifyDataSetChanged() {
        picker?.setAdapter(this)
        picker?.requestLayout()
    }
}