package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper

import android.content.ComponentName
import android.content.Context
import android.telecom.PhoneAccountHandle
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.REMEMBER_SIM_PREFIX
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getSharedPrefs

class Config (context: Context) {
    private val prefs = context.getSharedPrefs()

    companion object {
        fun newInstance(context: Context) = Config(context)
    }

    fun getCustomSIM(number: String): PhoneAccountHandle? {
        val myPhoneAccountHandle =
            prefs.getPhoneAccountHandleModel(REMEMBER_SIM_PREFIX + number, null)
        return if (myPhoneAccountHandle != null) {
            val packageName = myPhoneAccountHandle.packageName
            val className = myPhoneAccountHandle.className
            val componentName = ComponentName(packageName, className)
            val id = myPhoneAccountHandle.id
            PhoneAccountHandle(componentName, id)
        } else {
            null
        }
    }

    fun saveCustomSIM(number: String, handle: PhoneAccountHandle) {
        prefs.edit().putPhoneAccountHandle(REMEMBER_SIM_PREFIX + number, handle).apply()
    }
}