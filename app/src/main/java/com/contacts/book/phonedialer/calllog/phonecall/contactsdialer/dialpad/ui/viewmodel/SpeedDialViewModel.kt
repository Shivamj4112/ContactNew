package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NewContactDetail
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NewContactState
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.SpeedDialEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.ContactRepository
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.SpeedDialRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SpeedDialViewModel @Inject constructor(
    contactRepository: ContactRepository,
    private val speedDialRepository: SpeedDialRepository,
) : ViewModel() {

    private val allNewContactFullList: StateFlow<NewContactState> = contactRepository.allNewContactFullList

    private val _allSpeedContactList = MutableStateFlow<List<NewContactDetail>>(emptyList())
    val allSpeedContactList: StateFlow<List<NewContactDetail>> get() = _allSpeedContactList

    val allSpeedDialList = speedDialRepository.allSpeedDialList

    fun insertSpeedDial(speedDialEntity: SpeedDialEntity) {
        viewModelScope.launch {
            speedDialRepository.insertSpeedDial(speedDialEntity)
        }
    }

    suspend fun getContactListForSpeedDial(phoneNumber: String) {
        if (phoneNumber.isEmpty()) {
            _allSpeedContactList.value = emptyList()
            return
        }

        val contactList = allNewContactFullList.first()
        val filteredItems = contactList.items.filter { contact ->
            contact.contact.displayName.contains(phoneNumber, ignoreCase = true)
                    || contact.contact.displayAlternativeName.contains(
                phoneNumber, ignoreCase = true
            ) || if (contact.numbers.isEmpty()) {
                contact.contact.normalizedNumber.contains(phoneNumber)
            } else {
                contact.numbers.any { accountDetail ->
                    accountDetail.number.contains(phoneNumber) ||
                            accountDetail.normalizedNumber.contains(phoneNumber)
                }
            }
        }
        _allSpeedContactList.value = filteredItems
    }

    fun deleteSpeedDial(speedDialNo: Int) {
        viewModelScope.launch {
            speedDialRepository.deleteSpeedDial(speedDialNo)
        }
    }
}