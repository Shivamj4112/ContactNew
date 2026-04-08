package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend

import android.content.Context
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.model.CallReminders
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.database.ContactDao
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow

class ReminderRepository(
    @ApplicationContext val context: Context,
    private val contactDao: ContactDao,
) {
    suspend fun deleteReminder(reminderId: Int) = contactDao.deleteReminder(reminderId)
    fun insertReminder(reminder: CallReminders): Long = contactDao.insertReminder(reminder)
    fun getReminder(number: String): Flow<List<CallReminders>> = contactDao.getReminder(number)
}