package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper

import android.view.View
import android.widget.RemoteViews

fun RemoteViews.setText(id: Int, text: String) {
    setTextViewText(id, text)
}

fun RemoteViews.setVisibleIf(id: Int, beVisible: Boolean) {
    val visibility = if (beVisible) View.VISIBLE else View.GONE
    setViewVisibility(id, visibility)
}