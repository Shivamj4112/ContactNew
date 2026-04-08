package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactDetailModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.ContactRepository
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.RecentRepository
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.RecyclerBinRepository
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.LOG_PERMISSION_GRANTED
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.hasPermissions
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecycleBinViewModel @Inject constructor(
    @ApplicationContext val context: Context,
    private val contactRepository: ContactRepository,
    private val recentRepository: RecentRepository,
    private val recyclerBinRepository: RecyclerBinRepository,
) : ViewModel() {
    init {
        deleteContactFromRecycleBin()
    }

    val allDeleteContactFullList: StateFlow<List<ContactDetailModel>> = recyclerBinRepository.allDeleteContactFullList

    private fun deleteContactFromRecycleBin() {
        CoroutineScope(Dispatchers.IO).launch {
            val deleteContactFullList = allDeleteContactFullList.first()
            val contactList = deleteContactFullList.filter { contactDetail ->
                ((System.currentTimeMillis() - (contactDetail.contact.deleteDate
                    ?: 0L)) / (1000 * 60 * 60 * 24)) >= 30
            }
            if (contactList.isNotEmpty()) {
                val contactId = contactList.map { contact -> contact.contact.contactId }
                deleteContact(contactId)
            }
        }
    }

    fun deleteContact(contactIds: List<Long>) {
        CoroutineScope(Dispatchers.IO).launch {
            val batchSize = 900
            val batches = contactIds.chunked(batchSize)
            for (batch in batches) {
                contactRepository.deleteContact(batch)
            }
        }
    }

    fun deleteAllRecyclerBin() {
        CoroutineScope(Dispatchers.IO).launch {
            recyclerBinRepository.deleteAllRecyclerBin()
        }
    }

    fun restoreContact(contactModel: ContactDetailModel): Boolean {
        return contactRepository.restoreContact(contactModel)
    }

    fun restoreContact(contactModel: List<ContactDetailModel>) {
        CoroutineScope(Dispatchers.IO).launch {
            contactRepository.restoreContact(contactModel)
        }
    }

    fun deleteContactForRecyclerBin(contactIds: List<Long>) {
        CoroutineScope(Dispatchers.IO).launch {
            val batchSize = 900
            val batches = contactIds.chunked(batchSize)
            for (batch in batches) {
                contactRepository.deleteContact(batch)
            }
        }
    }

    fun getCursorData(type: Int = 0) {
        if (context.hasPermissions(*CONTACT_PERMISSION)) {
            contactRepository.fetchContactData(type)
        }
        if (context.hasPermissions(*LOG_PERMISSION_GRANTED)) {
            fetchRecentData()
        }
        updateCallLog()
    }

    private fun fetchRecentData() {
        CoroutineScope(Dispatchers.IO).launch {
            launch {
                recentRepository.getRecentList()
            }
        }
    }

    private fun updateCallLog() {
        CoroutineScope(Dispatchers.IO).launch {
            recentRepository.combineFlow()
        }
    }
}