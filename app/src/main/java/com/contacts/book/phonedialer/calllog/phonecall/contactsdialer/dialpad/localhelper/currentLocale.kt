package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.localhelper

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import java.util.Locale

val Context.currentLocale: Locale
    get() = resources.configuration.currentLocale

val Configuration.currentLocale: Locale
    get() =
        locales.get(0)

fun Configuration.setCurrentLocale(locale: Locale) {
    this.setLocale(locale)
}
