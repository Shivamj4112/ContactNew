package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.AddressEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactAddEditModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactDetailState
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.EmailEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.EventEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NoteEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.PhoneNumberEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.RelationsEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.WebsiteEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.WorkEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.ContactRepository
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.RecentRepository
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.RecyclerBinRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class ContactDetailViewModel @Inject constructor(
    private val contactRepository: ContactRepository,
    private val recentRepository: RecentRepository,
    private val recyclerBinRepository: RecyclerBinRepository,
) : ViewModel() {

    private val _contactDetailById = MutableStateFlow(ContactDetailState(null, true))
    val contactDetailById = _contactDetailById
    val allRecentListByNumber = recentRepository.allRecentListByNumber

    fun getContactDetail(rawId: Long) {
        viewModelScope.launch {
            contactRepository.getContactDetail(rawId).collectLatest {
                _contactDetailById.value = ContactDetailState(it, false)
            }
        }
    }

    fun setDefaultPhoneNumber(phoneId: Long) {
        viewModelScope.launch {
            contactRepository.setDefaultPhoneNumber(phoneId)
        }
    }

    suspend fun deleteContactList(list: List<Long>) {
        withContext(Dispatchers.IO) {
            contactRepository.deleteContactList(list)
        }
    }

    fun insertAll(contactIds: List<Long>) {
        CoroutineScope(Dispatchers.IO).launch {
            val batchSize = 900
            val batches = contactIds.chunked(batchSize)
            for (batch in batches) {
                recyclerBinRepository.updateDeletedContact(
                    batch,
                    isDeleted = 1,
                    deleteDate = System.currentTimeMillis()
                )
            }
        }
    }

    suspend fun addContact(contactModel: ContactAddEditModel): Boolean {
        return withContext(Dispatchers.IO) {
            contactRepository.addContact(contactModel)
        }
    }

    suspend fun updateContact(contactModel: ContactAddEditModel): Boolean {
        return withContext(Dispatchers.IO) {
            contactRepository.updateContact(contactModel)
        }
    }

    suspend fun updateContactDatabase(rawId: Long) {
        CoroutineScope(Dispatchers.IO).launch {
            contactRepository.updateContactDatabase(rawId)
        }
    }

    suspend fun getRecentListByNumbers(phoneNumber: List<String>) {
        viewModelScope.launch {
            recentRepository.getAllRecentListWithNumbers(phoneNumber)
        }
    }

    fun isFavorite(id: Long) = contactRepository.isFavorite(id)

    fun addRemoveFavorite(id: Long, favorite: Boolean) {
        viewModelScope.launch {
            contactRepository.updateFavorite(id, favorite)
        }
    }

    suspend fun getEmailListRaw(rawId: Long) = contactRepository.getEmailListRaw(rawId)

    suspend fun getEventListRaw(rawId: Long) = contactRepository.getEventListRaw(rawId)

    suspend fun getNoteListRaw(rawId: Long) = contactRepository.getNoteListRaw(rawId)

    suspend fun getRelationListRaw(rawId: Long) = contactRepository.getRelationListRaw(rawId)

    suspend fun getWebsitesListRaw(rawId: Long) = contactRepository.getWebsitesListRaw(rawId)

    suspend fun getWorkInfoListRaw(rawId: Long) = contactRepository.getWorkInfoListRaw(rawId)

    suspend fun getAddressListRaw(rawId: Long) = contactRepository.getAddressListRaw(rawId)

    suspend fun deleteEmailList(ids: List<Long>) = contactRepository.deleteEmailList(ids)

    suspend fun deleteEventList(ids: List<Long>) = contactRepository.deleteEventList(ids)

    suspend fun deleteNoteList(ids: List<Long>) = contactRepository.deleteNoteList(ids)

    suspend fun deleteRelationsList(ids: List<Long>) = contactRepository.deleteRelationsList(ids)

    suspend fun deleteWebsites(ids: List<Long>) = contactRepository.deleteWebsites(ids)

    suspend fun deleteWorkInfo(ids: List<Long>) = contactRepository.deleteWorkInfo(ids)

    suspend fun deleteAddressList(ids: List<Long>) = contactRepository.deleteAddressList(ids)

    suspend fun insertAllNumbers(validNumbers: List<PhoneNumberEntity>) = contactRepository.insertAllNumbers(validNumbers)

    suspend fun insertAllEmail(validEmail: List<EmailEntity>) = contactRepository.insertAllEmail(validEmail)

    suspend fun insertAllEvent(validEvent: List<EventEntity>) = contactRepository.insertAllEvent(validEvent)

    suspend fun insertAllNote(validNote: List<NoteEntity>) = contactRepository.insertAllNote(validNote)

    suspend fun insertAllWebsite(validWebsite: List<WebsiteEntity>) = contactRepository.insertAllWebsite(validWebsite)

    suspend fun insertAllRelation(validRelation: List<RelationsEntity>) = contactRepository.insertAllRelation(validRelation)

    suspend fun insertAllWorkInfo(validWorkInfo: List<WorkEntity>) = contactRepository.insertAllWorkInfo(validWorkInfo)

    suspend fun insertAllAddress(validAddress: List<AddressEntity>) = contactRepository.insertAllAddress(validAddress)
}