package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model

data class NumberModelNew(
    val id: Long,
    val number: String,
    val normalizerNumber: String,
    val labelType: Int,
    val labelText: String,
    val isWhatsApp: Boolean,
    val isTelegram: Boolean,
    val accountName: String,
    val isPrimary: Int,
)