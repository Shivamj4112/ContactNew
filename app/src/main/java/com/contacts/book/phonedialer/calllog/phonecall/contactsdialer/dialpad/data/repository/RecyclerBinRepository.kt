package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository

import android.content.Context
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.database.ContactDao
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactDetailModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class RecyclerBinRepository(
    @ApplicationContext val context: Context,
    private val contactDao: ContactDao,
) {

    private val _allDeleteContactFullList = MutableStateFlow<List<ContactDetailModel>>(emptyList())
    val allDeleteContactFullList: StateFlow<List<ContactDetailModel>> = _allDeleteContactFullList

    init {
        CoroutineScope(Dispatchers.IO).launch {
            allDeleteContactFullList()
        }
    }

    private suspend fun allDeleteContactFullList() {
        contactDao.getAllDeleteContactDetails().collectLatest {
            _allDeleteContactFullList.emit(it)
        }
    }

    suspend fun updateDeletedContact(contactIds: List<Long>, isDeleted: Int, deleteDate: Long) {
        contactDao.updateDeletedContact(contactIds, isDeleted, deleteDate)
    }

    suspend fun deleteAllRecyclerBin() {
        contactDao.deleteAllRecyclerBin()
    }
}