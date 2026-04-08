package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.QuickResponseModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.QuickResponseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuickResponseViewModel @Inject constructor(
    private val quickMessageRepository: QuickResponseRepository,
) : ViewModel() {

    val allQuickMessage: StateFlow<List<QuickResponseModel>> = quickMessageRepository.allQuickMessage

    fun insertQuickMsg(quickMessageEntity: QuickResponseModel) {
        viewModelScope.launch {
            quickMessageRepository.insertQuickMsg(quickMessageEntity)
        }
    }

    fun deleteQuickMessage(id: Int) {
        viewModelScope.launch {
            quickMessageRepository.deleteQuickMessage(id)
        }
    }

    fun updateQuickMessage(id: Int, message: String) {
        CoroutineScope(Dispatchers.IO).launch {
            quickMessageRepository.updateQuickMessage(id, message)
        }
    }
}