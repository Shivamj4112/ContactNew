package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension

import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.widget.TextView

fun TextView.setHighLightedText(textToHighlight: String, color: Int) {
    val tvt = this.text.toString()
    val ofe = tvt.indexOf(textToHighlight, 0, true)

    if (ofe != -1) {
        val wordToSpan = SpannableString(this.text)
        wordToSpan.setSpan(
            ForegroundColorSpan(color), ofe, ofe + textToHighlight.length,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        this.setText(wordToSpan, TextView.BufferType.SPANNABLE)
    }
}