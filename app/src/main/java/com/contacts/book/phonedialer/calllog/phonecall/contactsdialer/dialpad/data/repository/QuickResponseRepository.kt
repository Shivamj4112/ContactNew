package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository

import android.content.Context
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.database.ContactDao
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.QuickResponseModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class QuickResponseRepository(
    @ApplicationContext val context: Context,
    private val contactDao: ContactDao,
) {
    private val _allQuickMessage = MutableStateFlow<List<QuickResponseModel>>(emptyList())
    val allQuickMessage: StateFlow<List<QuickResponseModel>> = _allQuickMessage

    init {
        CoroutineScope(Dispatchers.IO).launch {
            getQuickMessageList()
        }
    }

    private suspend fun getQuickMessageList() {
        contactDao.getAllQuickMessage().collectLatest {
            _allQuickMessage.value = it
        }
    }

    suspend fun insertQuickMessage(quickMessageEntity: List<QuickResponseModel>) =
        contactDao.insertQuickMessage(quickMessageEntity)

    suspend fun insertQuickMsg(quickMessageEntity: QuickResponseModel) =
        contactDao.insertQuickMsg(quickMessageEntity)

    suspend fun deleteQuickMessage(id: Int) = contactDao.deleteQuickMessage(id)

    suspend fun updateQuickMessage(id: Int, message: String) =
        contactDao.updateQuickMessage(id, message)
}