package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper

import android.content.SharedPreferences
import android.telecom.PhoneAccountHandle
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.model.PhoneAccountHandleModel
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException

inline fun <reified T : PhoneAccountHandleModel?> SharedPreferences.getPhoneAccountHandleModel(
    key: String, default: T,
): T {
    val json = getString(key, null)
    return try {
        if (json != null) {
            Gson().fromJson(json, T::class.java)
        } else {
            default
        }
    } catch (_: JsonSyntaxException) {
        default
    }
}

fun SharedPreferences.Editor.putPhoneAccountHandle(
    key: String, parcelable: PhoneAccountHandle,
): SharedPreferences.Editor {
    val componentName = parcelable.componentName
    val myPhoneAccountHandleModel = PhoneAccountHandleModel(
        componentName.packageName, componentName.className, parcelable.id
    )
    val json = Gson().toJson(myPhoneAccountHandleModel)
    return putString(key, json)
}