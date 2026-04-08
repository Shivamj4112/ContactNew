package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ContactApp

object SharedPref {
    private const val SyncTime = "SyncTime"
    private const val SyncTimeUpdate = "SyncTimeUpdate"
    private const val SyncTimeNumber = "SyncTimeNumber"
    private const val SyncTimeName = "SyncTimeName"
    private const val ShowBlock = "ShowBlock"
    private const val ShowKeyboardView = "ShowKeyboardView"
    private const val ShowLastView = "ShowLastView"
    private const val ShowSortRecyclerList = "ShowSortRecyclerList"
    private const val ShowRecyclerList = "ShowRecyclerList"
    private const val ShowMissedCallEndView = "ShowMissedCallEndView"
    private const val ShowIncomingCallEndView = "ShowIncomingCallEndView"
    private const val ShowOutgoingCallEndView = "ShowOutgoingCallEndView"
    private const val ShowNoAnsCallEndView = "ShowNoAnsCallEndView"
    private const val ShowRejectedCallEndView = "ShowRejectedCallEndView"
    private const val ShowCallEndView = "ShowCallEndView"
    private const val ShowFrequentlyList = "ShowFrequentlyList"
    private const val SortByContact = "SortByContact"
    private const val NameFormat = "NameFormat"
    private const val ShowRecentSearch = "ShowRecentSearch"
    private const val UNKNOWN_BLOCK = "unknown_block"
    private const val CallBgFromDrawable = "CallBgFromDrawable"
    private const val CallBgFromGallery = "CallBgFromGallery"
    private const val CallBgFromType = "CallBgFromType"
    private const val ButtonType = "ButtonType"
    private const val ReverseButtonType = "ReverseButtonType"
    private const val ProfilePicSize = "ProfilePicSize"
    private const val ShowContactNo = "ShowContactNo"
    private const val ShowExtraDetail = "ShowExtraDetail"
    private const val IsFirstTime = "IsFirstTime"
    private const val LANGUAGE = "language"
    private const val LANGUAGE_SHOWN = "languageShown"
    private const val LastNumber = "LastNumber"
    private const val MISSED_COUNT = "missed_count"
    private const val PLAY_SOUND = "PlaySound"
    private const val PLAY_VIBRATION = "PlayVibration"
    private const val FLASH_CALL = "flashCall"
    private const val CALL_ANNOUNCER = "callAnnouncer"
    private const val AUTO_ANSWER = "auto_ans"
    private const val SHAKE_AS = "shake_as"
    private const val AUTO_COUNT = "auto_count"
    private const val RATE_US = "rate_us"
    private const val RATE_DATE = "rate_time"
    private const val DEFAULT_POPUP = "DEFAULT_POPUP"
    private const val THEME = "theme"

    private fun getPref(): SharedPreferences {
        return ContactApp.getAppClass().getSharedPreferences("Contact", Context.MODE_PRIVATE)
    }

    var isFirstTime: Boolean
        get() = getPref().getBoolean(IsFirstTime, true)
        set(value) {
            getPref().edit().putBoolean(IsFirstTime, value).apply()
        }

    var syncTime: Long
        get() = getPref().getLong(SyncTime, 0L) - 5000L
        set(value) {
            getPref().edit().putLong(SyncTime, value).apply()
        }

    var syncTimeUpdate: Long
        get() = getPref().getLong(SyncTimeUpdate, 0L)
        set(value) {
            getPref().edit().putLong(SyncTimeUpdate, value).apply()
        }

    var syncTimeNumber: Long
        get() = getPref().getLong(SyncTimeNumber, 0L) - 5000L
        set(value) {
            getPref().edit().putLong(SyncTimeNumber, value).apply()
        }

    var syncTimeName: Long
        get() = getPref().getLong(SyncTimeName, 0L) - 5000L
        set(value) {
            getPref().edit().putLong(SyncTimeName, value).apply()
        }

    var showBlockList: Boolean
        get() = getPref().getBoolean(ShowBlock, true)
        set(value) {
            getPref().edit().putBoolean(ShowBlock, value).apply()
        }

    var showKeyboardView: Boolean
        get() = getPref().getBoolean(ShowKeyboardView, false)
        set(value) {
            getPref().edit().putBoolean(ShowKeyboardView, value).apply()
        }

    var showLastView: Int
        get() = getPref().getInt(ShowLastView, 1)
        set(value) {
            getPref().edit().putInt(ShowLastView, value).apply()
        }

    var themPref: Int
        get() = getPref().getInt(THEME, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        set(value) {
            getPref().edit().putInt(THEME, value).apply()
        }

    var showRecyclerList: Boolean
        get() = getPref().getBoolean(ShowRecyclerList, true)
        set(value) {
            getPref().edit().putBoolean(ShowRecyclerList, value).apply()
        }

    var showCallEndView: Boolean
        get() = getPref().getBoolean(ShowCallEndView, true)
        set(value) {
            getPref().edit().putBoolean(ShowCallEndView, value).apply()
        }
    var showFrequentlyList: Boolean
        get() = getPref().getBoolean(ShowFrequentlyList, false)
        set(value) {
            getPref().edit().putBoolean(ShowFrequentlyList, value).apply()
        }

    var showSortRecyclerList: String
        get() = getPref().getString(ShowSortRecyclerList, "Name") ?: "Name"
        set(value) {
            getPref().edit().putString(ShowSortRecyclerList, value).apply()
        }

    //true - First name || false - Last name
    var sortByContact: Boolean
        get() = getPref().getBoolean(SortByContact, true)
        set(value) {
            getPref().edit().putBoolean(SortByContact, value).apply()
        }

    //true - First, last || false - Last, first
    var nameFormat: Boolean
        get() = getPref().getBoolean(NameFormat, true)
        set(value) {
            getPref().edit().putBoolean(NameFormat, value).apply()
        }

    var showRecentSearch: Boolean
        get() = getPref().getBoolean(ShowRecentSearch, true)
        set(value) {
            getPref().edit().putBoolean(ShowRecentSearch, value).apply()
        }

    var unknownBlock: Boolean
        get() = getPref().getBoolean(UNKNOWN_BLOCK, false)
        set(value) {
            getPref().edit().putBoolean(UNKNOWN_BLOCK, value).apply()
        }

    var callBgFromDrawable: String
        get() = getPref().getString(CallBgFromDrawable, "bg8") ?: "bg8"
        set(value) {
            getPref().edit().putString(CallBgFromDrawable, value).apply()
        }

    var callBgFromGallery: String
        get() = getPref().getString(CallBgFromGallery, "") ?: ""
        set(value) {
            getPref().edit().putString(CallBgFromGallery, value).apply()
        }

    //0 - default background
    //1 - gallery image
    //2 - video background
    //3 - default background color
    var callBgFromType: Int
        get() = getPref().getInt(CallBgFromType, 3)
        set(value) {
            getPref().edit().putInt(CallBgFromType, value).apply()
        }
    var reverseButtonType: Boolean
        get() = getPref().getBoolean(ReverseButtonType, false)
        set(value) {
            getPref().edit { putBoolean(ReverseButtonType, value) }
        }
    var buttonType: Int
        get() = getPref().getInt(ButtonType, 1)
        set(value) {
            getPref().edit { putInt(ButtonType, value) }
        }
    var profilePicSize: Int
        get() = getPref().getInt(ProfilePicSize, 0)
        set(value) {
            getPref().edit().putInt(ProfilePicSize, value).apply()
        }

    var showContactNo: Boolean
        get() = getPref().getBoolean(ShowContactNo, true)
        set(value) {
            getPref().edit().putBoolean(ShowContactNo, value).apply()
        }

    var showExtraDetail: Boolean
        get() = getPref().getBoolean(ShowExtraDetail, false)
        set(value) {
            getPref().edit().putBoolean(ShowExtraDetail, value).apply()
        }

    var lastNumber: String
        get() = getPref().getString(LastNumber, "") ?: ""
        set(value) {
            getPref().edit().putString(LastNumber, value).apply()
        }

    var language: String
        get() = getPref().getString(LANGUAGE, "en") ?: "en"
        set(value) {
            getPref().edit().putString(LANGUAGE, value).apply()
        }

    var languageShown: Boolean
        get() = getPref().getBoolean(LANGUAGE_SHOWN, false)
        set(value) {
            getPref().edit().putBoolean(LANGUAGE_SHOWN, value).apply()
        }

    var missedCount: Int
        get() = getPref().getInt(MISSED_COUNT, 0)
        set(value) {
            getPref().edit().putInt(MISSED_COUNT, value).apply()
        }

    var playSound: Boolean
        get() = getPref().getBoolean(PLAY_SOUND, true)
        set(value) {
            getPref().edit().putBoolean(PLAY_SOUND, value).apply()
        }
    var playVibration: Boolean
        get() = getPref().getBoolean(PLAY_VIBRATION, true)
        set(value) {
            getPref().edit().putBoolean(PLAY_VIBRATION, value).apply()
        }
    var flashOnCall: Boolean
        get() = getPref().getBoolean(FLASH_CALL, false)
        set(value) {
            getPref().edit().putBoolean(FLASH_CALL, value).apply()
        }
    var callAnnouncer: Boolean
        get() = getPref().getBoolean(CALL_ANNOUNCER, false)
        set(value) {
            getPref().edit().putBoolean(CALL_ANNOUNCER, value).apply()
        }

    var autoAns: Boolean
        get() = getPref().getBoolean(AUTO_ANSWER, false)
        set(value) {
            getPref().edit().putBoolean(AUTO_ANSWER, value).apply()
        }
    var shakeAs: Boolean
        get() = getPref().getBoolean(SHAKE_AS, false)
        set(value) {
            getPref().edit().putBoolean(SHAKE_AS, value).apply()
        }

    var autoCount: Int
        get() = getPref().getInt(AUTO_COUNT, 2)
        set(value) {
            getPref().edit().putInt(AUTO_COUNT, value).apply()
        }

    var rateUs: Boolean
        get() = getPref().getBoolean(RATE_US, false)
        set(value) {
            getPref().edit().putBoolean(RATE_US, value).apply()
        }
    var rateDate: Long
        get() = getPref().getLong(RATE_DATE, 0L)
        set(value) {
            getPref().edit().putLong(RATE_DATE, value).apply()
        }
    var defaultPopup: Boolean
        get() = getPref().getBoolean(DEFAULT_POPUP, false)
        set(value) {
            getPref().edit().putBoolean(DEFAULT_POPUP, value).apply()
        }
}