package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository

import android.content.Context
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.database.ContactDao
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NewContactDetail
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.SpeedDialEntity
import dagger.hilt.android.qualifiers.ApplicationContext

class SpeedDialRepository(
    @ApplicationContext val context: Context,
    private val contactDao: ContactDao,
) {
    val allSpeedDialList = contactDao.getAllSpeedDialList()

    suspend fun insertSpeedDial(speedDialEntity: SpeedDialEntity) {
        contactDao.insertSpeedDial(speedDialEntity)
    }

    suspend fun deleteSpeedDial(speedDialNo: Int) {
        contactDao.deleteSpeedDial(speedDialNo)
    }

    suspend fun isContactExist(rawId: Long): Boolean {
        return contactDao.isContactExist(rawId) > 0
    }

    suspend fun getExistingContact(rawId: Long): NewContactDetail? {
        return contactDao.getExistingContact(rawId)
    }
}