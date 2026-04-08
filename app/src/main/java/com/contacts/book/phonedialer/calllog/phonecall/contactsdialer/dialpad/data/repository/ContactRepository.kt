package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository

import android.content.Context
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.AddressEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.database.ContactDao
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.datasaurce.ContactDataSource
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactAddEditModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactDetailModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactState
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.EmailEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.EventEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NewContactState
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NoteEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.PhoneNumberEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.RelationsEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.WebsiteEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.WorkEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ContactRepository(
    @ApplicationContext val context: Context,
    private val contactDataSource: ContactDataSource,
    private val contactDao: ContactDao
) {
    suspend fun getEmailListRaw(rawId: Long) = contactDao.getEmailListRaw(rawId)
    suspend fun deleteEmailList(ids: List<Long>) = contactDao.deleteEmailList(ids)
    suspend fun getEventListRaw(rawId: Long) = contactDao.getEventListRaw(rawId)
    suspend fun deleteEventList(ids: List<Long>) = contactDao.deleteEventList(ids)
    suspend fun getNoteListRaw(rawId: Long) = contactDao.getNoteListRaw(rawId)
    suspend fun deleteNoteList(ids: List<Long>) = contactDao.deleteNoteList(ids)
    suspend fun getRelationListRaw(rawId: Long) = contactDao.getRelationListRaw(rawId)
    suspend fun deleteRelationsList(ids: List<Long>) = contactDao.deleteRelationsList(ids)
    suspend fun getWebsitesListRaw(rawId: Long) = contactDao.getWebsitesListRaw(rawId)
    suspend fun deleteWebsites(ids: List<Long>) = contactDao.deleteWebsites(ids)
    suspend fun getWorkInfoListRaw(rawId: Long) = contactDao.getWorkInfoListRaw(rawId)
    suspend fun deleteWorkInfo(ids: List<Long>) = contactDao.deleteWorkInfo(ids)
    suspend fun getAddressListRaw(rawId: Long) = contactDao.getAddressListRaw(rawId)
    suspend fun deleteAddressList(ids: List<Long>) = contactDao.deleteAddressList(ids)
    fun updateFavorite(contactId: Long, favorite: Boolean) = contactDataSource.updateFavorite(contactId, favorite)
    fun isFavorite(contactId: Long) = contactDataSource.isFavorite(contactId)
    fun getContactDetail(rawId: Long) = contactDao.getContactDetail(rawId)
    fun deleteUri() = contactDataSource.deleteUri()

    private val _allNewContactFullList = MutableStateFlow(NewContactState())
    val allNewContactFullList: StateFlow<NewContactState> = _allNewContactFullList

    private val _allContactFullList = MutableStateFlow(ContactState())
    val allContactFullList: StateFlow<ContactState> = _allContactFullList

    init {
        CoroutineScope(Dispatchers.IO).launch {
            launch {
                allNewContactFullList()
            }
            launch {
                allContactFullList()
            }
        }
    }

    suspend fun insertAllNumbers(validNumbers: List<PhoneNumberEntity>) = contactDao.insertAllNumbers(validNumbers)
    suspend fun insertAllEmail(validEmail: List<EmailEntity>) = contactDao.insertAllEmails(validEmail)
    suspend fun insertAllEvent(validEvent: List<EventEntity>) = contactDao.insertAllEvents(validEvent)
    suspend fun insertAllNote(validNote: List<NoteEntity>) = contactDao.insertAllNotes(validNote)
    suspend fun insertAllWebsite(validWebsite: List<WebsiteEntity>) = contactDao.insertAllWebsites(validWebsite)
    suspend fun insertAllRelation(validRelation: List<RelationsEntity>) = contactDao.insertAllRelations(validRelation)
    suspend fun insertAllWorkInfo(validWorkInfo: List<WorkEntity>) = contactDao.insertAllWorkInfo(validWorkInfo)
    suspend fun insertAllAddress(validAddress: List<AddressEntity>) = contactDao.insertAllAddress(validAddress)
    private suspend fun allContactFullList() {
        contactDao.getAllContactDetails().collectLatest {
            _allContactFullList.value = ContactState(it, false)
        }
    }

    fun fetchContactData(type: Int) {
        contactDataSource.getAllContactsFromPhone(type)
    }

    private suspend fun allNewContactFullList() {
        contactDao.getNewAllContactDetails().collectLatest {
            _allNewContactFullList.value = NewContactState(it, false)
        }
    }

    fun addContact(contactModel: ContactAddEditModel): Boolean {
        return contactDataSource.addContact(contactModel)
    }

    fun updateContact(contactModel: ContactAddEditModel): Boolean {
        return contactDataSource.updateContact(contactModel)
    }

    fun deleteContactList(contactIds: List<Long>) {
        contactDataSource.deleteContactList(contactIds)
    }

    suspend fun deleteContact(contactIds: List<Long>) {
        contactDao.deleteContact(contactIds)
    }

    suspend fun updateContactDatabase(rawId: Long) {
        contactDataSource.updateContactDatabase(rawId)
    }

    fun restoreContact(contactModel: ContactDetailModel): Boolean {
        return contactDataSource.restoreContact(contactModel)
    }

    suspend fun restoreContact(contactModel: List<ContactDetailModel>) {
        contactDataSource.restoreContact(contactModel)
    }

    suspend fun setDefaultPhoneNumber(phoneId: Long) {
        contactDataSource.setDefaultPhoneNumber(phoneId)
    }
}