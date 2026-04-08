package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactState
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.ContactRepository
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.RecentRepository
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.hasPermissions
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExportViewModel @Inject constructor(
    @ApplicationContext val context: Context,
    private val contactRepository: ContactRepository,
    private val recentRepository: RecentRepository,
) : ViewModel() {

    val allContactFullList: StateFlow<ContactState> = contactRepository.allContactFullList

    fun getCursorData(type: Int = 0) {
        if (context.hasPermissions(*CONTACT_PERMISSION)) {
            contactRepository.fetchContactData(type)
        }
        updateCallLog()
    }

    private fun updateCallLog() {
        CoroutineScope(Dispatchers.IO).launch {
            recentRepository.combineFlow()
        }
    }
}