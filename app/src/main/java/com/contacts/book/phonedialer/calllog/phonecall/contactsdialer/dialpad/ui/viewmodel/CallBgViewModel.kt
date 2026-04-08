package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactBGEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.ContactBGRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CallBgViewModel @Inject constructor(
    private val contactBGRepository: ContactBGRepository,
) : ViewModel() {

    fun getCallerBG(rawId: Long): Flow<ContactBGEntity?> {
        return contactBGRepository.getCallerBG(rawId)
    }

    fun insertCallerBG(contactBGEntity: ContactBGEntity) {
        CoroutineScope(Dispatchers.IO).launch {
            contactBGRepository.insertCallerBG(contactBGEntity)
        }
    }

}