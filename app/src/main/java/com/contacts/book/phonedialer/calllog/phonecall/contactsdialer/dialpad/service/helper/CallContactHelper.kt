package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper

import android.annotation.SuppressLint
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.CallLog
import android.provider.ContactsContract
import android.telecom.Call
import androidx.core.database.getStringOrNull
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.database.ContactDao
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.CallContact
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.CallerInfo
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.LOG_PERMISSION_GRANTED
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.changeLanguage
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.ensureBackgroundThread
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.callConvertEnglishLabelToAnyLanguage
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getCallDate
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalTypeEnum
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.hasPermissions
import io.michaelrocks.libphonenumber.android.PhoneNumberUtil

fun getCallContact(
    context: Context, call: Call?, contactDao: ContactDao,
    callback: (CallContact) -> Unit,
) {
    if (call.isConference()) {
        val lang = context.changeLanguage(SharedPref.language)
        callback(
            CallContact(
                -1, lang.getString(R.string.conference), "", "", "", "", false,
                isConference = true
            )
        )
        return
    }

    ensureBackgroundThread {
        val callContact = CallContact(-1, "", "", "", "", "", false, isConference = false)
        val handle = try {
            call?.details?.handle?.toString()
        } catch (e: NullPointerException) {
            null
        }

        if (handle == null) {
            callback(callContact)
            return@ensureBackgroundThread
        }

        val uri = Uri.decode(handle)
        if (uri.startsWith("tel:")) {
            val number = uri.substringAfter("tel:")
            var normalizedPhoneNumber = number
            val phoneNumberUtil: PhoneNumberUtil = PhoneNumberUtil.createInstance(context)
            try {
                val number1 = phoneNumberUtil.parse(number, null)
                normalizedPhoneNumber = number1.nationalNumber.toString()
            } catch (e: Exception) {
                e.printStackTrace()
            }
            if (context.hasPermissions(*CONTACT_PERMISSION)) {
                var callerInfo = getContactDetailsByPhoneNumber(context, number)
                if (callerInfo == null) {
                    callerInfo = getContactDetailsByPhoneNumber(context, normalizedPhoneNumber)
                }

                if (callerInfo != null) {
                    callContact.rawId = callerInfo.rawId ?: -1
                    callContact.name = callerInfo.name
                    callContact.number = number
                    callContact.photoUri = callerInfo.photoUri
                    callContact.numberLabel = callConvertEnglishLabelToAnyLanguage(
                        context, getOriginalTypeEnum(
                            callerInfo.numberLabelType
                        ).phoneType
                    )
                    callContact.isWhatsApp = isWhatsAppContact(context, number)
                    getMostRecentCallTime(context, number)?.let {
                        callContact.mostRecent = context.getCallDate(it)
                    } ?: run {
                        callContact.mostRecent = ""
                    }
                } else {
                    callContact.rawId = -1
                    callContact.name = ""
                    callContact.number = number
                    callContact.photoUri = ""
                    callContact.numberLabel = ""
                    getMostRecentCallTime(context, number)?.let {
                        callContact.mostRecent = context.getCallDate(it)
                    } ?: run {
                        callContact.mostRecent = ""
                    }
                    callContact.isWhatsApp = false
                }
            } else {
                val contactDetail = contactDao.getContactByNumber(normalizedPhoneNumber)

                if (contactDetail != null) {
                    callContact.rawId = contactDetail.contact.rawId ?: -1
                    callContact.name = contactDetail.contact.displayName
                    callContact.number = number
                    callContact.photoUri = contactDetail.contact.photoUri ?: ""
                    callContact.numberLabel = callConvertEnglishLabelToAnyLanguage(
                        context,
                        getOriginalTypeEnum(
                            contactDetail.numbers.find { it.normalizedNumber == normalizedPhoneNumber }?.labelType
                                ?: 0
                        ).phoneType
                    )
                    getMostRecentCallTime(context, number)?.let {
                        callContact.mostRecent = context.getCallDate(it)
                    } ?: run {
                        callContact.mostRecent = ""
                    }
                    callContact.isWhatsApp = contactDetail.numbers.any { it.isWhatsapp }
                } else {
                    callContact.rawId = -1
                    callContact.name = ""
                    callContact.number = number
                    callContact.photoUri = ""
                    callContact.numberLabel = ""
                    getMostRecentCallTime(context, number)?.let {
                        callContact.mostRecent = context.getCallDate(it)
                    } ?: run {
                        callContact.mostRecent = ""
                    }
                    callContact.isWhatsApp = false
                }
            }
            callback(callContact)
        }
    }
}

fun getMostRecentCallTime(context: Context, phoneNumber: String): Long? {
    if (context.hasPermissions(*LOG_PERMISSION_GRANTED)) {
        val projection = arrayOf(
            CallLog.Calls.DATE,
            CallLog.Calls.NUMBER
        )

        val selection = "${CallLog.Calls.NUMBER} = ?"
        val selectionArgs = arrayOf(phoneNumber)

        val sortOrder = "${CallLog.Calls.DATE} DESC"

        val cursor: Cursor? = context.contentResolver.query(
            CallLog.Calls.CONTENT_URI, projection, selection, selectionArgs, sortOrder
        )

        cursor?.use {
            if (it.moveToFirst()) {
                val dateColumnIndex = it.getColumnIndex(CallLog.Calls.DATE)
                return it.getLong(dateColumnIndex)
            }
        }
    }

    return null
}

@SuppressLint("Range")
fun getContactDetailsByPhoneNumber(context: Context, phoneNumber: String): CallerInfo? {
    val uri = Uri.withAppendedPath(
        ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
        Uri.encode(phoneNumber)
    )

    val phoneLookupProjection = arrayOf(
        ContactsContract.PhoneLookup.DISPLAY_NAME,
        ContactsContract.PhoneLookup.PHOTO_URI,
        ContactsContract.PhoneLookup._ID
    )

    var contact: CallerInfo? = null
    var contactId: Long? = null
    var rawId: Long? = null

    val phoneLookupCursor = context.contentResolver.query(
        uri, phoneLookupProjection, null, null, null
    )

    phoneLookupCursor?.use { cursor ->
        if (cursor.moveToFirst()) {
            val name =
                cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.PhoneLookup.DISPLAY_NAME))
            val photoUri =
                cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.PhoneLookup.PHOTO_URI))
                    ?: ""
            contactId =
                cursor.getLong(cursor.getColumnIndexOrThrow(ContactsContract.PhoneLookup._ID))
            contact = CallerInfo(-1, name, photoUri, "", -1)
        }
    }

    phoneLookupCursor?.close()

    contactId?.let { id ->
        val phoneProjection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Phone.TYPE,
            ContactsContract.CommonDataKinds.Phone.LABEL
        )

        val phoneCursor = context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            phoneProjection,
            "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
            arrayOf(id.toString()),
            null
        )
        phoneCursor?.use { cursor ->
            if (cursor.moveToFirst()) {
                val number =
                    cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER))
                val type =
                    cursor.getInt(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.TYPE))

                contact?.number = number
                contact?.numberLabelType = type
            }
        }
        phoneCursor?.close()

        val rawProjection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.RAW_CONTACT_ID,
            ContactsContract.RawContacts.ACCOUNT_TYPE,
        )
        val rawCursor = context.contentResolver.query(
            ContactsContract.Data.CONTENT_URI,
            rawProjection,
            "${ContactsContract.RawContacts.CONTACT_ID} = ?",
            arrayOf(id.toString()),
            null
        )

        rawCursor?.use { cursor ->
            while (cursor.moveToNext()) {
                val accountType: String =
                    cursor.getStringOrNull(cursor.getColumnIndex(ContactsContract.RawContacts.ACCOUNT_TYPE))
                        .toString()
                if (!accountType.contains("whatsapp", ignoreCase = true)
                    && !accountType.contains("telegram", ignoreCase = true)
                    && !accountType.contains(
                        "com.google.android.apps.tachyon", ignoreCase = true
                    )
                ) {
                    rawId =
                        cursor.getLong(cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.RAW_CONTACT_ID))
                    contact?.rawId = rawId
                    break
                }
            }
        }
        rawCursor?.close()
    }
    return contact
}


@SuppressLint("Range")
fun isWhatsAppContact(context: Context, phoneNumber: String): Boolean {
    val uri = ContactsContract.Data.CONTENT_URI

    val projection = arrayOf(
        ContactsContract.RawContacts.ACCOUNT_TYPE,
        ContactsContract.CommonDataKinds.Phone.NUMBER
    )

    val selection =
        "${ContactsContract.CommonDataKinds.Phone.NUMBER} = ? AND ${ContactsContract.RawContacts.ACCOUNT_TYPE} = ?"
    val selectionArgs = arrayOf(phoneNumber, "com.whatsapp")

    val cursor = context.contentResolver.query(
        uri, projection, selection, selectionArgs, null
    )

    cursor?.use {
        if (it.moveToFirst()) {
            return true
        }
    }
    return false
}

