package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

sealed class SettingsItem {
    data object Subscription : SettingsItem()
    data class Header(@StringRes val title: Int) : SettingsItem()
    data class Setting(
        val id: Int,
        @DrawableRes val iconRes: Int,
        @StringRes val title: Int,
        val subName: String = "",
        val hasSwitch: Boolean = false,
        var switchState: Boolean = false
    ) : SettingsItem()
}
