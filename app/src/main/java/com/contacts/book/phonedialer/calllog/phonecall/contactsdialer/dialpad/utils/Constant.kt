package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils

import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.LanguageModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.SettingsItem

const val ADDRESS = "address"
const val BITMAP = "bitmap"
const val BUTTON_TYPE = "buttonType"
const val CALL_CONTACT = "callContact"
const val CALL_DURATION = "callDuration"
const val CONTACT_TYPE = "contactType"
const val CONTACT_ID = "contactId"
const val CONTACT_NAME = "contactName"
const val CONTACT_BG = "contact_bg"
const val CONTACT_MODEL = "contact"
const val EXTRA_PKG = "extra_pkgname"
const val FRAGMENT_POS = "fragmentPos"
const val FROM_TYPE = "From"
const val FULL_NUMBER = "number"
const val IS_SPLASH = "isFromSplash"
const val MESSAGE_MODEL = "MessageModel"
const val NORMAL_NUMBER = "normNumber"
const val NUMBER = "Number"
const val RAW_ID = "id"
const val REMINDER_CONTENT = "reminder_content"
const val SMS_BODY = "sms_body"
const val SPEED_NO = "speedNo"
const val WALLPAPER = "wallpaper"
const val WALLPAPER_TYPE = "wallpaper_type"
const val FROM_WALLPAPER = "from_wallpaper"
const val PREFS_KEY = "Prefs"
const val REMEMBER_SIM_PREFIX = "remember_sim_"
const val CONTACT_SEARCH_OFF = "ContactSearchOff"
const val RECENT_SEARCH_OFF = "RecentSearchOff"
private const val PATH = "com.example.contact"
const val ACCEPT_CALL = PATH + "accept_call"
const val DECLINE_CALL = PATH + "decline_call"

val SETTING_LIST = listOf(
    SettingsItem.Subscription,
    SettingsItem.Header(R.string.personalization),
    SettingsItem.Setting(1,R.drawable.ic_setting_lang, R.string.language, "English"),
    SettingsItem.Setting(2,R.drawable.ic_setting_them, R.string.theme, "Systems Default"),
    SettingsItem.Setting(3,R.drawable.ic_setting_call_back, R.string.call_back_screen, ),
    SettingsItem.Setting(4,R.drawable.ic_setting_blocking, R.string.blocking, ),
    SettingsItem.Setting(5,R.drawable.ic_setting_bin, R.string.recycle_bin),
    SettingsItem.Header(R.string.appearance),
    SettingsItem.Setting(6,R.drawable.ic_setting_call_back, R.string.call_button_style),
    SettingsItem.Setting(7,R.drawable.ic_setting_wallpaper, R.string.wallpaper),
    SettingsItem.Header(R.string.general),
    SettingsItem.Setting(8,R.drawable.ic_setting_ringtone, R.string.ringtone),
    SettingsItem.Setting(9,R.drawable.ic_setting_impo_expo, R.string.import_export),
    SettingsItem.Setting(11,R.drawable.ic_setting_dsplay_option, R.string.display_option),
    SettingsItem.Header(R.string.advance_setting),
    SettingsItem.Setting(12,R.drawable.ic_setting_speed_dial, R.string.speed_dial),
    SettingsItem.Setting(13,R.drawable.ic_setting_quick_response, R.string.quick_response),
    SettingsItem.Setting(14,R.drawable.ic_setting_sound_and_vibration, R.string.sound_vibration),
    SettingsItem.Setting(15,R.drawable.ic_setting_keypad_sound, R.string.keypad_tone, hasSwitch = true),
    SettingsItem.Header(R.string.about_us),
    SettingsItem.Setting(16,R.drawable.ic_setting_privacy_policy, R.string.privacy_policy),
    SettingsItem.Setting(17,R.drawable.ic_setting_rate, R.string.rate_us),
    SettingsItem.Setting(18,R.drawable.ic_setting_share, R.string.share_app),
)

val LANG_LIST = arrayListOf(
    LanguageModel("en", R.drawable.flag_en, "English", "(English)"),
    LanguageModel("ar", R.drawable.flag_ar, "Arabic", "(عربي)"),
    LanguageModel("de", R.drawable.flag_de, "German", "(Deutsch)"),
    LanguageModel("es", R.drawable.flag_es, "Spanish", "(Español)"),
    LanguageModel("fr", R.drawable.flag_fr, "French", "(Français)"),
    LanguageModel("hi", R.drawable.flag_hi, "Hindi", "(हिंदी)"),
    LanguageModel("in", R.drawable.flag_in, "Indonesian", "(Indonesian)"),
    LanguageModel("ja", R.drawable.flag_ja, "Japanese", "(日本語)"),
    LanguageModel("ko", R.drawable.flag_ko, "Korean", "(한국어)"),
    LanguageModel("pt", R.drawable.flag_pt, "Portuguese", "(Português)"),
    LanguageModel("ru", R.drawable.flag_ru, "Russian", "(Русский)"),
    LanguageModel("tr", R.drawable.flag_tr, "Turkish", "(Türkçe)"),
    LanguageModel("vi", R.drawable.flag_vi, "Vietnamese", "(Tiếng Việt)"),
    LanguageModel("zh", R.drawable.flag_zh, "Chinese", "(中文)"),
)

val t9Map = mapOf(
    '2' to "abc",
    '3' to "def",
    '4' to "ghi",
    '5' to "jkl",
    '6' to "mno",
    '7' to "pqrs",
    '8' to "tuv",
    '9' to "wxyz"
)