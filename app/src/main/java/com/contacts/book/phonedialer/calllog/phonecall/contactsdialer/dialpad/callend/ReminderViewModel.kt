package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.model.CallReminders
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReminderViewModel @Inject constructor(
    private val callReminderRepository: ReminderRepository,
) : ViewModel() {

    fun deleteReminder(reminderId: Int) {
        viewModelScope.launch {
            callReminderRepository.deleteReminder(reminderId)
        }
    }

    fun insertReminder(reminder: CallReminders): Long {
        return callReminderRepository.insertReminder(reminder)
    }

    fun getReminder(number: String): Flow<List<CallReminders>> {
        return callReminderRepository.getReminder(number)
    }
}