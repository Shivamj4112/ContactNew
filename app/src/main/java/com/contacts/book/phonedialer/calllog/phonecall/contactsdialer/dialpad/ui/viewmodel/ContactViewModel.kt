package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NewContactDetail
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NewContactState
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.QuickResponseModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.RecentState
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ShowKeypadBottomBar
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.SpeedDialEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ToolbarCount
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.UpdateCallFilter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.UpdateSelection
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.anum.CallType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed.RecentItem
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.ContactRepository
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.QuickResponseRepository
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.RecentRepository
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.RecyclerBinRepository
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.SpeedDialRepository
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.LOG_PERMISSION_GRANTED
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.hasPermissions
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class ContactViewModel @Inject constructor(
    @ApplicationContext val context: Context,
    private val contactRepository: ContactRepository,
    private val recentRepository: RecentRepository,
    private val speedDialRepository: SpeedDialRepository,
    private val recyclerBinRepository: RecyclerBinRepository,
    private val quickMessageRepository: QuickResponseRepository
) : ViewModel() {

    var myPos = -1
    var searchModeOn: Boolean = false

    val allNewContactFullList: StateFlow<NewContactState> = contactRepository.allNewContactFullList

    private val _filterCallLog = MutableStateFlow(UpdateCallFilter(CallType.ALL, true))
    val filterCallLog: StateFlow<UpdateCallFilter> = _filterCallLog

    private val _showFrequentlyContactList = MutableStateFlow<List<NewContactDetail>>(emptyList())
    val showFrequentlyContactList: StateFlow<List<NewContactDetail>> = _showFrequentlyContactList

    val allRecentList: StateFlow<RecentState> = recentRepository.allFullRecentList
    private val allRecentListWithoutBlock: StateFlow<RecentState> = recentRepository.allRecentListWithoutBlock
    private val allMissedList: StateFlow<RecentState> = recentRepository.allMissedList
    private val allRejectList: StateFlow<RecentState> = recentRepository.allRejectList
    private val allOutgoingList: StateFlow<RecentState> = recentRepository.allOutgoingList
    private val allIncomingList: StateFlow<RecentState> = recentRepository.allIncomingList
    private val allRecentListWithSIM: StateFlow<RecentState> = recentRepository.allRecentListWithSIM
    private val allRecentListWithoutBlockWithSIM: StateFlow<RecentState> = recentRepository.allRecentListWithoutBlockWithSIM
    private val allOutgoingListWithSIM: StateFlow<RecentState> = recentRepository.allOutgoingListWithSIM
    private val allIncomingListWithSIM: StateFlow<RecentState> = recentRepository.allIncomingListWithSIM
    private val allRejectListWithSIM: StateFlow<RecentState> = recentRepository.allRejectListWithSIM
    private val allMissedListWithSIM: StateFlow<RecentState> = recentRepository.allMissedListWithSIM

    private val _allMatchContactList = MutableStateFlow<List<NewContactDetail>>(mutableListOf())
    val allMatchContactList = _allMatchContactList

    val allSpeedDialList = speedDialRepository.allSpeedDialList

    val getCallEndHistory = recentRepository.allRecentList
    val allRecentListByNumber = recentRepository.allRecentListByNumber

    private val _isAppBarCollapsed = MutableStateFlow(false)
    val isAppBarCollapsed: StateFlow<Boolean> = _isAppBarCollapsed

    private val _showKeypadBottomBar = MutableStateFlow(ShowKeypadBottomBar(show = -1, showAddBtn = false))
    val showKeypadBottomBar = _showKeypadBottomBar

    private val _updateSelectionForContact = MutableSharedFlow<UpdateSelection>()
    val updateSelectionForContact: SharedFlow<UpdateSelection> = _updateSelectionForContact

    private val _updateSelectionForRecent = MutableSharedFlow<UpdateSelection>()
    val updateSelectionForRecent: SharedFlow<UpdateSelection> = _updateSelectionForRecent

    private val _updateToolBar = MutableSharedFlow<ToolbarCount>()
    val updateToolBar: SharedFlow<ToolbarCount> = _updateToolBar

    private val _updateLogToolBar = MutableSharedFlow<ToolbarCount>()
    val updateLogToolBar: SharedFlow<ToolbarCount> = _updateLogToolBar

    private val _noDataForContact = MutableStateFlow(false)
    val noDataForContact: StateFlow<Boolean> = _noDataForContact

    private val _noDataForRecent = MutableStateFlow(false)
    val noDataForRecent: StateFlow<Boolean> = _noDataForRecent

    private val _isSendMessage = MutableSharedFlow<Boolean>()
    val isSendMessage = _isSendMessage

    private val _isVideoCall = MutableSharedFlow<Boolean>()
    val isVideoCall = _isVideoCall

    private val _isShareContact = MutableSharedFlow<Int>()
    val isShareContact = _isShareContact

    private val _isDeleteContact = MutableSharedFlow<Boolean>()
    val isDeleteContact = _isDeleteContact

    private val _isClearEdit = MutableSharedFlow<Boolean>()
    val isClearEdit = _isClearEdit

    fun getMostRecentCallNumber() = recentRepository.getMostRecentCallNumber()

    var dialNumber: String = ""
    var callType = CallType.ALL

    fun updateSIM(simType: Int, simType1: String) {
        recentRepository.updateSIM(simType, simType1)
    }

    fun getSIMType(): Int {
        return recentRepository.SIMType
    }

    fun getSIMType1(): String {
        return recentRepository.SIMType1
    }

    fun deleteUri(): List<Long> = contactRepository.deleteUri()

    init {
        if (SharedPref.isFirstTime) {
            SharedPref.isFirstTime = false
            insertQuickMessage()
        }
        collectData()
    }

    private fun collectData() {
        viewModelScope.launch {
            launch {
                deleteContactFromRecycleBin()
            }
        }
    }

    fun getFilteredRecentFlow(callType: CallType): Flow<RecentState> {
        return when (callType) {
            CallType.ALL -> {
                if (!SharedPref.showBlockList) {
                    if (recentRepository.hasSimFilter()) allRecentListWithoutBlockWithSIM else allRecentListWithoutBlock
                } else {
                    if (recentRepository.hasSimFilter()) allRecentListWithSIM else allRecentList
                }
            }

            CallType.MISSED -> if (recentRepository.hasSimFilter()) allMissedListWithSIM else allMissedList
            CallType.REJECTED -> if (recentRepository.hasSimFilter()) allRejectListWithSIM else allRejectList
            CallType.OUTGOING -> if (recentRepository.hasSimFilter()) allOutgoingListWithSIM else allOutgoingList
            CallType.INCOMING -> if (recentRepository.hasSimFilter()) allIncomingListWithSIM else allIncomingList
        }
    }

    fun callSimFlow() {
        recentRepository.callSimFlow()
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


    fun fetchRecentData() {
        CoroutineScope(Dispatchers.IO).launch {
            launch {
                recentRepository.getRecentList()
            }

            launch {
                getFrequentlyContactList()
            }
        }
    }

    fun addRemoveFavorite(id: Long, favorite: Boolean) {
        viewModelScope.launch {
            contactRepository.updateFavorite(id, favorite)
        }
    }

    fun isFavorite(id: Long) = contactRepository.isFavorite(id)

    private fun getFrequentlyContactList() {
        viewModelScope.launch {
            allRecentList.collectLatest { recentItems ->
                val thirtyDaysAgo = System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000

                val contactFrequencyMap = mutableMapOf<String, Int>()

                recentItems.items.filterIsInstance<RecentItem.Recent>().forEach { recentItem ->
                    val recent = recentItem.recent
                    if (recent.callDate >= thirtyDaysAgo) {
                        val number = recent.normalizeNumber
                        contactFrequencyMap[number] = contactFrequencyMap.getOrDefault(number, 0) + 1
                    }
                }
                allNewContactFullList.collectLatest { contactList ->
                    val finalList =
                        contactList.items.filter { it.contact.isDeleted == 0 && it.contact.starred == 0 }.sortedByDescending { contactModel ->
                            contactModel.numbers.maxOfOrNull { accountDetail ->
                                contactFrequencyMap[accountDetail.normalizedNumber] ?: 0
                            } ?: 0
                        }.take(5)

                    _showFrequentlyContactList.value = finalList
                }
            }
        }
    }

    private fun updateCallLog() {
        CoroutineScope(Dispatchers.IO).launch {
            recentRepository.combineFlow()
        }
    }

    suspend fun getRecentListByNumber(phoneNumber: String) {
        viewModelScope.launch {
            recentRepository.getAllRecentListWithNumber(phoneNumber)
        }
    }

    suspend fun getRecentListByNumbers(phoneNumber: List<String>) {
        viewModelScope.launch {
            recentRepository.getAllRecentListWithNumbers(phoneNumber)
        }
    }

    fun deleteCallLogWithID(id: List<String>) {
        viewModelScope.launch(Dispatchers.IO) {
            val batchSize = 900
            val batches = id.chunked(batchSize)
            for (batch in batches) {
                recentRepository.deleteCallLogWithID(batch)
            }
        }
    }

    fun getContactDetailByNumber1(number: String): Flow<NewContactDetail?> {
        return recentRepository.getContactDetail(number)
    }

    suspend fun deleteContactList(list: List<Long>) {
        withContext(Dispatchers.IO) {
            contactRepository.deleteContactList(list)
        }
    }

    private fun insertQuickMessage() {
        viewModelScope.launch {
            val msgList = listOf(
                QuickResponseModel(message = "Please text me."),
                QuickResponseModel(message = "Can you call back later?"),
                QuickResponseModel(message = "I'll call you back.")
            )
            quickMessageRepository.insertQuickMessage(msgList)
        }
    }

    fun setFilterCallLog(filterCallLog: UpdateCallFilter) {
        callType = filterCallLog.callType
        _filterCallLog.value = filterCallLog
    }

    fun setAppBarCollapsed(collapsed: Boolean) {
        _isAppBarCollapsed.value = collapsed
    }

    fun setShowKeypadBottomBar(showKeypadBottomBar: ShowKeypadBottomBar) {
        _showKeypadBottomBar.value = showKeypadBottomBar
    }

    fun updateSelectionForRecent(updateSelection: UpdateSelection) {
        viewModelScope.launch {
            _updateSelectionForRecent.emit(updateSelection)
        }
    }

    fun updateSelectionForContact(updateSelection: UpdateSelection) {
        viewModelScope.launch {
            _updateSelectionForContact.emit(updateSelection)
        }
    }

    fun updateToolBar(updateToolBar: ToolbarCount) {
        viewModelScope.launch {
            _updateToolBar.emit(updateToolBar)
        }
    }

    fun updateLogToolBar(updateLogToolBar: ToolbarCount) {
        viewModelScope.launch {
            _updateLogToolBar.emit(updateLogToolBar)
        }
    }

    fun setSendMessage(isSendMessage: Boolean) {
        viewModelScope.launch {
            _isSendMessage.emit(isSendMessage)
        }
    }

    fun setVideoCall(isVideoCall: Boolean) {
        viewModelScope.launch {
            _isVideoCall.emit(isVideoCall)
        }
    }

    fun setShareContact(isShareContact: Int) {
        viewModelScope.launch {
            _isShareContact.emit(isShareContact)
        }
    }

    fun setDeleteContact(isDeleteContact: Boolean) {
        viewModelScope.launch {
            _isDeleteContact.emit(isDeleteContact)
        }
    }

    fun noDataForContact(isNoDataForContact: Boolean) {
        _noDataForContact.value = isNoDataForContact
    }

    fun noDataForRecent(isNoDataForRecent: Boolean) {
        _noDataForRecent.value = isNoDataForRecent
    }

    fun setClearEdit(isClearEdit: Boolean) {
        viewModelScope.launch {
            _isClearEdit.emit(isClearEdit)
        }
    }

    private val digitToLetters = mapOf(
        '2' to "[aA bB cC]",
        '3' to "[dD eE fF]",
        '4' to "[gG hH iI]",
        '5' to "[jJ kK lL]",
        '6' to "[mM nN oO]",
        '7' to "[pP qQ rR sS]",
        '8' to "[tT uU vV]",
        '9' to "[wW xX yY zZ]"
    )

    private fun digitsToGlobPattern(digits: String): String {
        val pattern = StringBuilder("*")
        digits.forEach { digit ->
            pattern.append(digitToLetters[digit] ?: return@forEach)
        }
        pattern.append("*")
        return pattern.toString()
    }

    suspend fun getContactListByNumber(phoneNumber: String) {
        if (phoneNumber.isEmpty()) {
            dialNumber = ""
            _allMatchContactList.value = mutableListOf()
            return
        }
        dialNumber = phoneNumber

        val globPattern = digitsToGlobPattern(phoneNumber)

        val contactList = recentRepository.getContactsByNumberAndT9Query(phoneNumber, globPattern)
        val speedDialList = recentRepository.getAllSpeedDialLists()
        processContactAndSpeedDialLists(contactList, speedDialList)
    }

    private suspend fun processContactAndSpeedDialLists(
        contactList: List<NewContactDetail>, speedDialList: List<SpeedDialEntity>,
    ) {
        val filteredItems = mutableListOf<NewContactDetail>()
        filteredItems.addAll(contactList)

        if (dialNumber.length <= 3) {
            speedDialList.filter { it.speedDialNo.toString() == dialNumber }.forEach { speedDial ->
                val matchingContactDetail = getExistingContact(speedDial.rawId)

                matchingContactDetail?.let {
                    filteredItems.add(0, it)
                }
            }
            _allMatchContactList.value = filteredItems.distinctBy { it.contact.rawId }
        } else {
            _allMatchContactList.value = filteredItems.sortedBy { it.contact.displayName }.distinctBy { it.contact.rawId }
        }
    }

    fun insertAll(contactIds: List<Long>) {
        CoroutineScope(Dispatchers.IO).launch {
            val batchSize = 900
            val batches = contactIds.chunked(batchSize)
            for (batch in batches) {
                recyclerBinRepository.updateDeletedContact(
                    batch, isDeleted = 1, deleteDate = System.currentTimeMillis()
                )
            }
        }
    }

    fun deleteContact(contactIds: List<Long>) {
        viewModelScope.launch {
            val batchSize = 900
            val batches = contactIds.chunked(batchSize)
            for (batch in batches) {
                contactRepository.deleteContact(batch)
            }
        }
    }

    private fun deleteContactFromRecycleBin() {
        CoroutineScope(Dispatchers.IO).launch {
            val contactList = recyclerBinRepository.allDeleteContactFullList.first().filter { contactDetail ->
                ((System.currentTimeMillis() - (contactDetail.contact.deleteDate ?: 0L)) / (1000 * 60 * 60 * 24)) >= 30
            }
            if (contactList.isNotEmpty()) {
                val contactId = contactList.map { contact -> contact.contact.contactId }
                deleteContact(contactId)
            }
        }
    }

    fun deleteContactForRecyclerBin() {
        CoroutineScope(Dispatchers.IO).launch {
            allNewContactFullList.collectLatest { contactList ->
                val contactNotDeletedList = contactList.items.filter { it.contact.isDeleted == 0 }
                val filteredDeletedList = contactList.items.filter { it.contact.isDeleted == 1 }

                val finalList = filteredDeletedList.filter { deletedContact ->
                    contactNotDeletedList.any { notDeletedContact ->
                        notDeletedContact.contact.displayName == deletedContact.contact.displayName && notDeletedContact.numbers.firstOrNull()?.normalizedNumber == deletedContact.numbers.firstOrNull()?.normalizedNumber
                    }
                }
                contactRepository.deleteContact(finalList.map { it.contact.contactId })
            }
        }
    }

    fun insertSpeedDial(speedDialEntity: SpeedDialEntity) {
        viewModelScope.launch {
            speedDialRepository.insertSpeedDial(speedDialEntity)
        }
    }

    fun deleteSpeedDial(speedDialNo: Int) {
        viewModelScope.launch {
            speedDialRepository.deleteSpeedDial(speedDialNo)
        }
    }

    fun deleteAllRecyclerBin() {
        viewModelScope.launch {
            recyclerBinRepository.deleteAllRecyclerBin()
        }
    }

    suspend fun isContactExist(rawId: Long): Boolean {
        return speedDialRepository.isContactExist(rawId)
    }

    suspend fun getExistingContact(rawId: Long): NewContactDetail? {
        return speedDialRepository.getExistingContact(rawId)
    }
}