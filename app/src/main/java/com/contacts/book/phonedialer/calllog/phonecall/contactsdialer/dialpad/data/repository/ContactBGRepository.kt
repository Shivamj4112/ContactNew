package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository

import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.database.ContactDao
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactBGEntity


class ContactBGRepository(
    private val contactDao: ContactDao,
) {
    suspend fun insertCallerBG(contactBGEntity: ContactBGEntity) =
        contactDao.insertCallerBG(contactBGEntity)

    fun getCallerBG(rawId: Long) = contactDao.getCallerBG(rawId)
}