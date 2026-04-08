package com.example.contact.utils

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.BlockedNumberContract
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactDetailModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NewContactDetail
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NumberModelNew
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.removeCountryCode
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isDefaultDialer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

fun Context.isBlockContactNumber(number: String): Boolean {
    if (!isDefaultDialer()) {
        return false
    }
    if (BlockedNumberContract.isBlocked(applicationContext, number)) {
        return true
    }
    return false
}

fun Context.isBlockContact(contactModel: NewContactDetail): Boolean {
    if (!isDefaultDialer()) {
        return false
    }
    val numberList = extractNumberModels(contactModel)
    for (i in numberList) {
        if (BlockedNumberContract.isBlocked(applicationContext, i.number)) {
            return true
        }
    }
    return false
}

fun Context.isBlockContactDetail(contactModel: ContactDetailModel): Boolean {
    if (!isDefaultDialer()) {
        return false
    }
    val numberList = extractNumberModels(contactModel)
    for (i in numberList) {
        if (!BlockedNumberContract.isBlocked(applicationContext, i.number)) {
            return false
        }
    }
    return true
}

fun Context.blockContact(contactModel: ContactDetailModel, callback: () -> Unit) {
    if (!isDefaultDialer()) {
        return
    }
    val numberList = extractNumberModels(contactModel)
    for (i in numberList) {
        if (i.number.trim().isNotEmpty()) {
            if (!BlockedNumberContract.isBlocked(applicationContext, i.number)) {
                val values = ContentValues().apply {
                    put(
                        BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER, i.number
                    )
                }

                contentResolver.insert(
                    BlockedNumberContract.BlockedNumbers.CONTENT_URI, values
                )
            }
        }
    }
    callback.invoke()
}
fun Context.blockContact(contactModel: NewContactDetail, callback: () -> Unit) {
    if (!isDefaultDialer()) {
        return
    }
    val numberList = extractNumberModels(contactModel)
    for (i in numberList) {
        if (i.number.trim().isNotEmpty()) {
            if (!BlockedNumberContract.isBlocked(applicationContext, i.number)) {
                val values = ContentValues().apply {
                    put(
                        BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER, i.number
                    )
                }

                contentResolver.insert(
                    BlockedNumberContract.BlockedNumbers.CONTENT_URI, values
                )
            }
        }
    }
    callback.invoke()
}

fun Context.unblockContact(contactModel: ContactDetailModel, callback: () -> Unit) {
    if (!isDefaultDialer()) {
        return
    }
    val numberList = extractNumberModels(contactModel)

    for (i in numberList) {
        if (i.number.trim().isNotEmpty()) {
            if (BlockedNumberContract.isBlocked(applicationContext, i.number)) {
                val values = ContentValues()
                values.put(
                    BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER, i.number
                )
                val uri: Uri = contentResolver.insert(
                    BlockedNumberContract.BlockedNumbers.CONTENT_URI, values
                )!!

                contentResolver.delete(uri, null, null)
            }

            if (BlockedNumberContract.isBlocked(applicationContext, i.normalizerNumber)) {
                val values = ContentValues()
                values.put(
                    BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER, i.normalizerNumber
                )
                val uri1: Uri = contentResolver.insert(
                    BlockedNumberContract.BlockedNumbers.CONTENT_URI, values
                )!!
                contentResolver.delete(uri1, null, null);
            }
            updateBlockList(i.number) {
                CoroutineScope(Dispatchers.Main).launch {
                    callback.invoke()
                }
            }
        }
    }
    callback.invoke()
}
fun Context.unblockContact(contactModel: NewContactDetail, callback: () -> Unit) {
    if (!isDefaultDialer()) {
        return
    }
    val numberList = extractNumberModels(contactModel)

    for (i in numberList) {
        if (i.number.trim().isNotEmpty()) {
            if (BlockedNumberContract.isBlocked(applicationContext, i.number)) {
                val values = ContentValues()
                values.put(
                    BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER, i.number
                )
                val uri: Uri = contentResolver.insert(
                    BlockedNumberContract.BlockedNumbers.CONTENT_URI, values
                )!!

                contentResolver.delete(uri, null, null)
            }

            if (BlockedNumberContract.isBlocked(applicationContext, i.normalizerNumber)) {
                val values = ContentValues()
                values.put(
                    BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER, i.normalizerNumber
                )
                val uri1: Uri = contentResolver.insert(
                    BlockedNumberContract.BlockedNumbers.CONTENT_URI, values
                )!!
                contentResolver.delete(uri1, null, null);
            }
            updateBlockList(i.number) {
                CoroutineScope(Dispatchers.Main).launch {
                    callback.invoke()
                }
            }
        }
    }
    callback.invoke()
}


fun Context.blockContactNumber(number: String, callback: () -> Unit) {
    if (!isDefaultDialer()) {
        return
    }
    if (number.trim().isNotEmpty()) {
        if (!BlockedNumberContract.isBlocked(applicationContext, number)) {
            val values = ContentValues().apply {
                put(
                    BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER, number
                )
            }

            contentResolver.insert(
                BlockedNumberContract.BlockedNumbers.CONTENT_URI, values
            )
        }
    }
    callback.invoke()
}

fun Context.unblockContactNumber(number: String, callback: () -> Unit) {
    if (!isDefaultDialer()) {
        return
    }
    if (number.trim().isNotEmpty()) {
        if (BlockedNumberContract.isBlocked(applicationContext, number)) {
            val values = ContentValues()
            values.put(
                BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER, number
            )
            val uri: Uri = contentResolver.insert(
                BlockedNumberContract.BlockedNumbers.CONTENT_URI, values
            )!!
            contentResolver.delete(uri, null, null)

            updateBlockList(number) {
                CoroutineScope(Dispatchers.Main).launch {
                    callback.invoke()
                }
            }
        }
    }
    callback.invoke()
}

fun Context.blockContactNumber(number: Set<String>, callback: () -> Unit) {
    if (!isDefaultDialer()) {
        return
    }
    number.forEach {
        if (it.trim().isNotEmpty()) {
            if (!BlockedNumberContract.isBlocked(applicationContext, it)) {
                val values = ContentValues().apply {
                    put(
                        BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER, it
                    )
                }

                contentResolver.insert(
                    BlockedNumberContract.BlockedNumbers.CONTENT_URI, values
                )
            }
        }
    }
    callback.invoke()
}

fun extractNumberModels(contactModel: ContactDetailModel): List<NumberModelNew> {
    if (contactModel.numbers.isEmpty()) {
        return listOf(
            NumberModelNew(
                id = -1L,
                number = contactModel.contact.number,
                normalizerNumber = contactModel.contact.normalizedNumber,
                labelType = contactModel.contact.labelType,
                labelText = "",
                isWhatsApp = false,
                isTelegram = false,
                accountName = contactModel.contact.accountName ?: "",
                isPrimary = 1
            )
        )
    } else {
        return contactModel.numbers
            .groupBy { it.normalizedNumber }
            .map { (number, details) ->
                val primaryDetail =
                    details.firstOrNull {
                        it.accountType == "com.google"
                                || it.accountType.contains("phone", ignoreCase = true)
                                || it.accountType.contains("local", ignoreCase = true)
                                || it.accountName.contains("Phone Storage", ignoreCase = true)
                    }
                if (primaryDetail == null) {
                    NumberModelNew(
                        id = -1L,
                        number = contactModel.contact.number,
                        normalizerNumber = contactModel.contact.normalizedNumber,
                        labelType = contactModel.contact.labelType,
                        labelText = "",
                        isWhatsApp = false,
                        isTelegram = false,
                        accountName = contactModel.contact.accountName ?: "",
                        isPrimary = 1
                    )
                } else {
                    NumberModelNew(
                        id = primaryDetail.id,
                        number = number,
                        normalizerNumber = primaryDetail.normalizedNumber,
                        labelType = primaryDetail.labelType,
                        labelText = primaryDetail.labelText,
                        isWhatsApp = details.any { it.isWhatsapp },
                        isTelegram = details.any { it.accountType == "com.telegram" },
                        accountName = primaryDetail.accountName,
                        isPrimary = primaryDetail.isPrimary
                    )
                }
            }
    }
}

fun extractNumberModels(contactModel: NewContactDetail): List<NumberModelNew> {
    if (contactModel.numbers.isEmpty()) {
        return listOf(
            NumberModelNew(
                id = -1L,
                number = contactModel.contact.number,
                normalizerNumber = contactModel.contact.normalizedNumber,
                labelType = contactModel.contact.labelType,
                labelText = "",
                isWhatsApp = false,
                isTelegram = false,
                accountName = contactModel.contact.accountName ?: "",
                isPrimary = 1
            )
        )
    } else {
        return contactModel.numbers
            .groupBy { it.normalizedNumber }
            .map { (number, details) ->
                val primaryDetail =
                    details.firstOrNull {
                        it.accountType == "com.google"
                                || it.accountType.contains("phone", ignoreCase = true)
                                || it.accountType.contains("local", ignoreCase = true)
                                || it.accountName.contains("Phone Storage", ignoreCase = true)
                    }
                if (primaryDetail == null) {
                    NumberModelNew(
                        id = -1L,
                        number = contactModel.contact.number,
                        normalizerNumber = contactModel.contact.normalizedNumber,
                        labelType = contactModel.contact.labelType,
                        labelText = "",
                        isWhatsApp = false,
                        isTelegram = false,
                        accountName = contactModel.contact.accountName ?: "",
                        isPrimary = 1
                    )
                } else {
                    NumberModelNew(
                        id = primaryDetail.id,
                        number = number,
                        normalizerNumber = primaryDetail.normalizedNumber,
                        labelType = primaryDetail.labelType,
                        labelText = primaryDetail.labelText,
                        isWhatsApp = details.any { it.isWhatsapp },
                        isTelegram = details.any { it.accountType == "com.telegram" },
                        accountName = primaryDetail.accountName,
                        isPrimary = primaryDetail.isPrimary
                    )
                }
            }
    }
}

private fun Context.updateBlockList(number: String, callback: () -> Unit) {
    if (isDefaultDialer()) {
        CoroutineScope(Dispatchers.IO).launch {
            val cursor: Cursor? =
                contentResolver.query(
                    BlockedNumberContract.BlockedNumbers.CONTENT_URI, arrayOf(
                        BlockedNumberContract.BlockedNumbers.COLUMN_ID,
                        BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER,
                        BlockedNumberContract.BlockedNumbers.COLUMN_E164_NUMBER
                    ), null, null, null
                )
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    val originalNumber = cursor.getString(1)

                    if (originalNumber.removeCountryCode().contains(number.removeCountryCode())) {
                        val values = ContentValues()
                        values.put(
                            BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER,
                            originalNumber
                        )
                        val uri: Uri = contentResolver.insert(
                            BlockedNumberContract.BlockedNumbers.CONTENT_URI,
                            values
                        )!!
                        contentResolver.delete(uri, null, null)
                    }
                }
                cursor.close()
            }
            callback.invoke()
        }
    }
}