package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper

import android.content.Context
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.database.ContactDao
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.CallContact
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.ensureBackgroundThread
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.callConvertEnglishLabelToAnyLanguage
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getCallDate
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalTypeEnum
import io.michaelrocks.libphonenumber.android.PhoneNumberUtil

fun contactHelper(
    context: Context, callNumber: String, contactDao: ContactDao,
    callback: (CallContact) -> Unit,
) {
    ensureBackgroundThread {
        val callContact = CallContact(-1, "", "", "", "", "", false, isConference = false)

        var normalizedPhoneNumber = callNumber
        val phoneNumberUtil: PhoneNumberUtil = PhoneNumberUtil.createInstance(context)
        try {
            val number1 = phoneNumberUtil.parse(callNumber, null)
            normalizedPhoneNumber = number1.nationalNumber.toString()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val contactDetail = contactDao.getContactByNumber(normalizedPhoneNumber)

        if (contactDetail != null) {
            callContact.rawId = contactDetail.contact.rawId ?: -1
            callContact.name = contactDetail.contact.displayName
            callContact.number = callNumber
            callContact.photoUri = contactDetail.contact.photoUri ?: ""
            callContact.numberLabel = callConvertEnglishLabelToAnyLanguage(
                context,
                getOriginalTypeEnum(
                    contactDetail.numbers.find { it.normalizedNumber == normalizedPhoneNumber }?.labelType
                        ?: 0
                ).phoneType
            )
            getMostRecentCallTime(context, callNumber)?.let {
                callContact.mostRecent = context.getCallDate(it)
            } ?: run {
                callContact.mostRecent = ""
            }
            callContact.isWhatsApp = contactDetail.numbers.any { it.isWhatsapp }
        } else {
            callContact.rawId = -1
            callContact.name = ""
            callContact.number = callNumber
            callContact.photoUri = ""
            callContact.numberLabel = ""
            getMostRecentCallTime(context, callNumber)?.let {
                callContact.mostRecent = context.getCallDate(it)
            } ?: run {
                callContact.mostRecent = ""
            }
            callContact.isWhatsApp = false
        }

        callback(callContact)
    }
}