package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.database.ContactDao
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.datasaurce.RecentDataSource
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NewContactDetail
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.RecentEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.RecentState
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed.RecentItem
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getDateHeading
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getFormattedDate1
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield

class RecentRepository(
    @ApplicationContext val context: Context,
    val contactDao: ContactDao,
    private val recentDataSource: RecentDataSource,
) {
    val allRecentList = contactDao.getAllRecentList()
    private val allContactFullList = contactDao.getNewAllContactDetails()
    private val allRecentWithoutBlockList = contactDao.getAllRecentWithoutBlockList()
    private val allRecentMissedList = contactDao.getMissedCallList()
    private val allRecentRejectList = contactDao.getRejectCallList()
    private val allRecentOutgoingList = contactDao.getOutgoingCallList()
    private val allRecentIncomingList = contactDao.getIncomingCallList()

    private val _allRecentListByNumber = MutableStateFlow(RecentState())
    val allRecentListByNumber = _allRecentListByNumber

    private val _allFullRecentList = MutableStateFlow(RecentState())
    val allFullRecentList: StateFlow<RecentState> = _allFullRecentList

    private val _allRecentListWithoutBlock = MutableStateFlow(RecentState())
    val allRecentListWithoutBlock: StateFlow<RecentState> = _allRecentListWithoutBlock

    private val _allMissedList = MutableStateFlow(RecentState())
    val allMissedList: StateFlow<RecentState> = _allMissedList

    private val _allRejectList = MutableStateFlow(RecentState())
    val allRejectList: StateFlow<RecentState> = _allRejectList

    private val _allOutgoingList = MutableStateFlow(RecentState())
    val allOutgoingList: StateFlow<RecentState> = _allOutgoingList

    private val _allIncomingList = MutableStateFlow(RecentState())
    val allIncomingList: StateFlow<RecentState> = _allIncomingList

    private val _allRecentListWithSIM = MutableStateFlow(RecentState())
    val allRecentListWithSIM: StateFlow<RecentState> = _allRecentListWithSIM

    private val _allRecentListWithoutBlockWithSIM = MutableStateFlow(RecentState())
    val allRecentListWithoutBlockWithSIM: StateFlow<RecentState> = _allRecentListWithoutBlockWithSIM

    private val _allOutgoingListWithSIM = MutableStateFlow(RecentState())
    val allOutgoingListWithSIM: StateFlow<RecentState> = _allOutgoingListWithSIM

    private val _allIncomingListWithSIM = MutableStateFlow(RecentState())
    val allIncomingListWithSIM: StateFlow<RecentState> = _allIncomingListWithSIM

    private val _allRejectListWithSIM = MutableStateFlow(RecentState())
    val allRejectListWithSIM: StateFlow<RecentState> = _allRejectListWithSIM

    private val _allMissedListWithSIM = MutableStateFlow(RecentState())
    val allMissedListWithSIM: StateFlow<RecentState> = _allMissedListWithSIM

    private val _allRecentListByDate = MutableStateFlow<List<RecentItem>>(emptyList())
    val allRecentListByDate: StateFlow<List<RecentItem>> = _allRecentListByDate

    var SIMType = -1
    var SIMType1 = ""

    suspend fun getContactsByNumberAndT9Query(
        phoneNumber: String?, t9GlobPattern: String?,
    ) = contactDao.getContactsByNumberAndT9Query(phoneNumber, t9GlobPattern)

    suspend fun getAllSpeedDialLists() = contactDao.getAllSpeedDialLists()

    fun getMostRecentCallNumber() = recentDataSource.getMostRecentCallNumber()

    suspend fun getRecentList() = recentDataSource.getRecentList()

    suspend fun combineFlow() {
        allRecentList.combine(allContactFullList) { recentList, contactFullList ->
            val contactLookup = createContactLookupMap(contactFullList)
            val chunkSize = 500
            val updatedRecentList = mutableListOf<RecentEntity>()

            recentList.chunked(chunkSize).forEach { chunk ->
                val chunkUpdates = chunk.mapNotNull { recent ->
                    processRecentContact(recent, contactLookup)
                }
                updatedRecentList.addAll(chunkUpdates)

                if (updatedRecentList.size % (chunkSize * 2) == 0) {
                    yield()
                }
            }
            updatedRecentList
        }.collect { updatedRecentList ->
            if (updatedRecentList.isNotEmpty()) {
                updateDatabaseInChunks(updatedRecentList)
            }
            if (updatedRecentList.isNotEmpty()) {
                contactDao.updateRecentList(updatedRecentList)
            }
        }
    }

    private suspend fun updateDatabaseInChunks(updatedList: List<RecentEntity>) {
        val chunkSize = 100

        updatedList.chunked(chunkSize).forEach { chunk ->
            contactDao.updateRecentList(chunk)
            yield()
        }
    }

    private fun processRecentContact(recent: RecentEntity, contactLookup: Map<String, NewContactDetail>): RecentEntity? {
        val matchingContact = contactLookup[recent.normalizeNumber]

        return if (matchingContact != null) {
            val contactName = matchingContact.contact.displayName ?: ""
            val contactPhoto = matchingContact.contact.photoUri ?: ""

            if (recent.name != contactName || recent.profilePic != contactPhoto) {
                recent.copy(name = contactName, profilePic = contactPhoto)
            } else {
                null
            }
        } else {
            if (recent.name.isNotEmpty() || recent.profilePic.isNotEmpty()) {
                recent.copy(name = "", profilePic = "")
            } else {
                null
            }
        }
    }

    private fun createContactLookupMap(contactFullList: List<NewContactDetail>): Map<String, NewContactDetail> {
        val lookupMap = mutableMapOf<String, NewContactDetail>()

        contactFullList.forEach { contactFull ->
            contactFull.numbers.forEach { number ->
                lookupMap[number.normalizedNumber] = contactFull
            }
            contactFull.contact.normalizedNumber.let { normalizedNumber ->
                lookupMap[normalizedNumber] = contactFull
            }
        }

        return lookupMap
    }

    fun updateSIM(simType: Int, simType1: String) {
        SIMType = simType
        SIMType1 = simType1
    }

    fun hasSimFilter() = SIMType != -1 || SIMType1.isNotEmpty()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            launch {
                getAllRecentListByGroup()
            }
            launch {
                getAllRecentListByGroupWithoutBlock()
            }
            launch {
                getAllMissedCallListByGroup()
            }
            launch {
                getAllRejectCallListByGroup()
            }
            launch {
                getAllOutgoingCallListByGroup()
            }
            launch {
                getAllIncomingCallListByGroup()
            }
            launch {
                getAllRecentListByGroupByDate()
            }
        }
    }

    fun callSimFlow() {
        if (SIMType != -1 || SIMType1 != "") {
            CoroutineScope(Dispatchers.IO).launch {
                launch {
                    getOutgoingCallListWithSim(SIMType, SIMType1)
                }
                launch {
                    getIncomingCallListWithSim(SIMType, SIMType1)
                }
                launch {
                    getRejectCallListWithSim(SIMType, SIMType1)
                }
                launch {
                    getMissedCallListWithSim(SIMType, SIMType1)
                }
                launch {
                    getAllRecentCallListWithSim(SIMType, SIMType1)
                }
                launch {
                    getAllRecentCallListWithoutBlockWithSim(SIMType, SIMType1)
                }
            }
        }
    }

    private suspend fun getAllRecentListByGroup() {
        allRecentList.collectLatest { recentList ->
            val grouped = recentList.groupBy { getFormattedDate1(it.callDate) }
            val result = mutableListOf<RecentItem>()

            for ((_, items) in grouped) {
                result.add(RecentItem.Header(items.first().callDate.toString()))

                var currentContact = items[0]
                var count = 1
                val callLogIds = mutableListOf<String>()
                callLogIds.add(currentContact.callId)

                for (i in 1 until items.size) {
                    val contact = items[i]
                    if ((contact.normalizeNumber == currentContact.normalizeNumber) && ((contact.callType == currentContact.callType) || (contact.callType == 1 && currentContact.callType == 2) || (contact.callType == 2 && currentContact.callType == 1))) {
                        count++
                        callLogIds.add(contact.callId)
                    } else {
                        result.add(RecentItem.Recent(currentContact, count, callLogIds.toList()))
                        currentContact = contact
                        count = 1
                        callLogIds.clear()
                        callLogIds.add(currentContact.callId)
                    }
                }
                result.add(RecentItem.Recent(currentContact, count, callLogIds.toList()))
            }
            _allFullRecentList.emit(RecentState(result, false))
        }
    }

    private suspend fun getAllRecentListByGroupWithoutBlock() {
        allRecentWithoutBlockList.collectLatest { recentList ->
            val grouped = recentList.groupBy { getFormattedDate1(it.callDate) }
            val result = mutableListOf<RecentItem>()

            for ((_, items) in grouped) {
                result.add(RecentItem.Header(items.first().callDate.toString()))

                var currentContact = items[0]
                var count = 1
                val callLogIds = mutableListOf<String>()
                callLogIds.add(currentContact.callId)

                for (i in 1 until items.size) {
                    val contact = items[i]
                    if ((contact.normalizeNumber == currentContact.normalizeNumber) && ((contact.callType == currentContact.callType) || (contact.callType == 1 && currentContact.callType == 2) || (contact.callType == 2 && currentContact.callType == 1))) {
                        count++
                        callLogIds.add(contact.callId)
                    } else {
                        result.add(
                            RecentItem.Recent(
                                currentContact, count, callLogIds.toList()
                            )
                        )
                        currentContact = contact
                        count = 1
                        callLogIds.clear()
                        callLogIds.add(currentContact.callId)
                    }
                }
                result.add(RecentItem.Recent(currentContact, count, callLogIds.toList()))
            }
            _allRecentListWithoutBlock.emit(RecentState(result, false))
        }
    }

    private suspend fun getAllRecentListByGroupByDate() {
        (if (!SharedPref.showBlockList) allRecentWithoutBlockList else allRecentList).collectLatest { recentList ->
            val result = mutableListOf<RecentItem>()

            val groupedByDate = recentList.groupBy { context.getDateHeading(it.callDate) }.mapValues { dateEntry ->
                dateEntry.value.groupBy { it.phoneNumber.ifBlank { it.normalizeNumber } }.mapValues { numberEntry ->
                    Pair(numberEntry.value.size, numberEntry.value.map { it.callId }) to numberEntry.value.first()
                }
            }

            groupedByDate.forEach { (date, contactMap) ->
                result.add(RecentItem.Header(date))

                contactMap.forEach { (_, countAndIdsWithRecent) ->
                    val pair = countAndIdsWithRecent.first
                    val recentEntity = countAndIdsWithRecent.second

                    val count = pair.first
                    val callIds = pair.second

                    result.add(
                        RecentItem.Recent(
                            recentEntity, count, callIds.toList()
                        )
                    )
                }
            }
            _allRecentListByDate.emit(result)
        }
    }

    private suspend fun getAllMissedCallListByGroup() {
        allRecentMissedList.collectLatest { recentList ->
            val grouped = recentList.groupBy { getFormattedDate1(it.callDate) }

            val result = mutableListOf<RecentItem>()
            for ((_, items) in grouped) {
                result.add(RecentItem.Header(items.first().callDate.toString()))

                var currentContact = items[0]
                var count = 1
                val callLogIds = mutableListOf<String>()
                callLogIds.add(currentContact.callId)

                for (i in 1 until items.size) {
                    val contact = items[i]
                    if (((contact.phoneNumber == currentContact.phoneNumber) || (contact.phoneNumber == currentContact.normalizeNumber))) {
                        count++
                        callLogIds.add(contact.callId)
                    } else {
                        result.add(
                            RecentItem.Recent(
                                currentContact, count, callLogIds.toList()
                            )
                        )
                        currentContact = contact
                        count = 1
                        callLogIds.clear()
                        callLogIds.add(currentContact.callId)
                    }
                }
                result.add(RecentItem.Recent(currentContact, count, callLogIds.toList()))
            }
            _allMissedList.emit(RecentState(result, false))
        }
    }

    private suspend fun getAllRejectCallListByGroup() {
        allRecentRejectList.collectLatest { recentList ->
            val grouped = recentList.groupBy { getFormattedDate1(it.callDate) }

            val result = mutableListOf<RecentItem>()
            for ((_, items) in grouped) {
                result.add(RecentItem.Header(items.first().callDate.toString()))

                var currentContact = items[0]
                var count = 1
                val callLogIds = mutableListOf<String>()
                callLogIds.add(currentContact.callId)

                for (i in 1 until items.size) {
                    val contact = items[i]
                    if (((contact.phoneNumber == currentContact.phoneNumber) || (contact.phoneNumber == currentContact.normalizeNumber))) {
                        count++
                        callLogIds.add(contact.callId)
                    } else {
                        result.add(
                            RecentItem.Recent(
                                currentContact, count, callLogIds.toList()
                            )
                        )
                        currentContact = contact
                        count = 1
                        callLogIds.clear()
                        callLogIds.add(currentContact.callId)
                    }
                }
                result.add(RecentItem.Recent(currentContact, count, callLogIds.toList()))
            }
            _allRejectList.emit(RecentState(result, false))
        }
    }

    private suspend fun getAllOutgoingCallListByGroup() {
        allRecentOutgoingList.collectLatest { recentList ->
            val grouped = recentList.groupBy { getFormattedDate1(it.callDate) }

            val result = mutableListOf<RecentItem>()
            for ((_, items) in grouped) {
                result.add(RecentItem.Header(items.first().callDate.toString()))

                var currentContact = items[0]
                var count = 1
                val callLogIds = mutableListOf<String>()
                callLogIds.add(currentContact.callId)

                for (i in 1 until items.size) {
                    val contact = items[i]
                    if (((contact.phoneNumber == currentContact.phoneNumber) || (contact.phoneNumber == currentContact.normalizeNumber))) {
                        count++
                        callLogIds.add(contact.callId)
                    } else {
                        result.add(
                            RecentItem.Recent(
                                currentContact, count, callLogIds.toList()
                            )
                        )
                        currentContact = contact
                        count = 1
                        callLogIds.clear()
                        callLogIds.add(currentContact.callId)
                    }
                }
                result.add(RecentItem.Recent(currentContact, count, callLogIds.toList()))
            }
            _allOutgoingList.emit(RecentState(result, false))
        }
    }

    private suspend fun getAllIncomingCallListByGroup() {
        allRecentIncomingList.collectLatest { recentList ->
            val grouped = recentList.groupBy { getFormattedDate1(it.callDate) }

            val result = mutableListOf<RecentItem>()
            for ((_, items) in grouped) {
                result.add(RecentItem.Header(items.first().callDate.toString()))

                var currentContact = items[0]
                var count = 1
                val callLogIds = mutableListOf<String>()
                callLogIds.add(currentContact.callId)

                for (i in 1 until items.size) {
                    val contact = items[i]
                    if (((contact.phoneNumber == currentContact.phoneNumber) || (contact.phoneNumber == currentContact.normalizeNumber))) {
                        count++
                        callLogIds.add(contact.callId)
                    } else {
                        result.add(
                            RecentItem.Recent(
                                currentContact, count, callLogIds.toList()
                            )
                        )
                        currentContact = contact
                        count = 1
                        callLogIds.clear()
                        callLogIds.add(currentContact.callId)
                    }
                }
                result.add(RecentItem.Recent(currentContact, count, callLogIds.toList()))
            }
            _allIncomingList.emit(RecentState(result, false))
        }
    }

    private suspend fun getAllRecentCallListWithSim(simNo: Int, simNo1: String) {
        contactDao.getAllRecentListWithSim(simNo, simNo1).collectLatest { recentList ->
            val grouped = recentList.groupBy { getFormattedDate1(it.callDate) }
            val result = mutableListOf<RecentItem>()
            for ((_, items) in grouped) {
                result.add(RecentItem.Header(items.first().callDate.toString()))
                var currentContact = items[0]
                var count = 1
                val callLogIds = mutableListOf<String>()
                callLogIds.add(currentContact.callId)

                for (i in 1 until items.size) {
                    val contact = items[i]
                    if (((contact.phoneNumber == currentContact.phoneNumber) || (contact.phoneNumber == currentContact.normalizeNumber))) {
                        count++
                        callLogIds.add(contact.callId)
                    } else {
                        result.add(
                            RecentItem.Recent(
                                currentContact, count, callLogIds.toList()
                            )
                        )
                        currentContact = contact
                        count = 1
                        callLogIds.clear()
                        callLogIds.add(currentContact.callId)
                    }
                }
                result.add(RecentItem.Recent(currentContact, count, callLogIds.toList()))
            }
            _allRecentListWithSIM.emit(RecentState(result, false))
        }
    }

    private suspend fun getAllRecentCallListWithoutBlockWithSim(simNo: Int, simNo1: String) {
        contactDao.getAllRecentWithoutBlockListWithSim(simNo, simNo1).collectLatest { recentList ->
            val grouped = recentList.groupBy { getFormattedDate1(it.callDate) }
            val result = mutableListOf<RecentItem>()
            for ((_, items) in grouped) {
                result.add(RecentItem.Header(items.first().callDate.toString()))
                var currentContact = items[0]
                var count = 1
                val callLogIds = mutableListOf<String>()
                callLogIds.add(currentContact.callId)

                for (i in 1 until items.size) {
                    val contact = items[i]
                    if (((contact.phoneNumber == currentContact.phoneNumber) || (contact.phoneNumber == currentContact.normalizeNumber))) {
                        count++
                        callLogIds.add(contact.callId)
                    } else {
                        result.add(
                            RecentItem.Recent(
                                currentContact, count, callLogIds.toList()
                            )
                        )
                        currentContact = contact
                        count = 1
                        callLogIds.clear()
                        callLogIds.add(currentContact.callId)
                    }
                }
                result.add(RecentItem.Recent(currentContact, count, callLogIds.toList()))
            }
            _allRecentListWithoutBlockWithSIM.emit(RecentState(result, false))
        }
    }

    private suspend fun getOutgoingCallListWithSim(simNo: Int, simNo1: String) {
        contactDao.getOutgoingCallListWithSim(simNo, simNo1).collectLatest { recentList ->
            val grouped = recentList.groupBy { getFormattedDate1(it.callDate) }
            val result = mutableListOf<RecentItem>()
            for ((_, items) in grouped) {
                result.add(RecentItem.Header(items.first().callDate.toString()))
                var currentContact = items[0]
                var count = 1
                val callLogIds = mutableListOf<String>()
                callLogIds.add(currentContact.callId)

                for (i in 1 until items.size) {
                    val contact = items[i]
                    if (((contact.phoneNumber == currentContact.phoneNumber) || (contact.phoneNumber == currentContact.normalizeNumber))) {
                        count++
                        callLogIds.add(contact.callId)
                    } else {
                        result.add(
                            RecentItem.Recent(
                                currentContact, count, callLogIds.toList()
                            )
                        )
                        currentContact = contact
                        count = 1
                        callLogIds.clear()
                        callLogIds.add(currentContact.callId)
                    }
                }
                result.add(RecentItem.Recent(currentContact, count, callLogIds.toList()))
            }
            _allOutgoingListWithSIM.emit(RecentState(result, false))
        }
    }

    private suspend fun getIncomingCallListWithSim(simNo: Int, simNo1: String) {
        contactDao.getIncomingCallListWithSim(simNo, simNo1).collectLatest { recentList ->
            val grouped = recentList.groupBy { getFormattedDate1(it.callDate) }
            val result = mutableListOf<RecentItem>()
            for ((_, items) in grouped) {
                result.add(RecentItem.Header(items.first().callDate.toString()))
                var currentContact = items[0]
                var count = 1
                val callLogIds = mutableListOf<String>()
                callLogIds.add(currentContact.callId)

                for (i in 1 until items.size) {
                    val contact = items[i]
                    if (((contact.phoneNumber == currentContact.phoneNumber) || (contact.phoneNumber == currentContact.normalizeNumber))) {
                        count++
                        callLogIds.add(contact.callId)
                    } else {
                        result.add(
                            RecentItem.Recent(
                                currentContact, count, callLogIds.toList()
                            )
                        )
                        currentContact = contact
                        count = 1
                        callLogIds.clear()
                        callLogIds.add(currentContact.callId)
                    }
                }
                result.add(RecentItem.Recent(currentContact, count, callLogIds.toList()))
            }
            _allIncomingListWithSIM.emit(RecentState(result, false))
        }
    }

    private suspend fun getRejectCallListWithSim(simNo: Int, simNo1: String) {
        contactDao.getRejectCallListWithSim(simNo, simNo1).collectLatest { recentList ->
            val grouped = recentList.groupBy { getFormattedDate1(it.callDate) }
            val result = mutableListOf<RecentItem>()
            for ((_, items) in grouped) {
                result.add(RecentItem.Header(items.first().callDate.toString()))
                var currentContact = items[0]
                var count = 1
                val callLogIds = mutableListOf<String>()
                callLogIds.add(currentContact.callId)

                for (i in 1 until items.size) {
                    val contact = items[i]
                    if (((contact.phoneNumber == currentContact.phoneNumber) || (contact.phoneNumber == currentContact.normalizeNumber))) {
                        count++
                        callLogIds.add(contact.callId)
                    } else {
                        result.add(
                            RecentItem.Recent(
                                currentContact, count, callLogIds.toList()
                            )
                        )
                        currentContact = contact
                        count = 1
                        callLogIds.clear()
                        callLogIds.add(currentContact.callId)
                    }
                }

                result.add(RecentItem.Recent(currentContact, count, callLogIds.toList()))
            }
            _allRejectListWithSIM.emit(RecentState(result, false))
        }
    }

    private suspend fun getMissedCallListWithSim(simNo: Int, simNo1: String) {
        contactDao.getMissedCallListWithSim(simNo, simNo1).collectLatest { recentList ->
            val grouped = recentList.groupBy { getFormattedDate1(it.callDate) }
            val result = mutableListOf<RecentItem>()
            for ((_, items) in grouped) {
                result.add(RecentItem.Header(items.first().callDate.toString()))
                var currentContact = items[0]
                var count = 1
                val callLogIds = mutableListOf<String>()
                callLogIds.add(currentContact.callId)

                for (i in 1 until items.size) {
                    val contact = items[i]
                    if (((contact.phoneNumber == currentContact.phoneNumber) || (contact.phoneNumber == currentContact.normalizeNumber))) {
                        count++
                        callLogIds.add(contact.callId)
                    } else {
                        result.add(
                            RecentItem.Recent(
                                currentContact, count, callLogIds.toList()
                            )
                        )
                        currentContact = contact
                        count = 1
                        callLogIds.clear()
                        callLogIds.add(currentContact.callId)
                    }
                }
                result.add(RecentItem.Recent(currentContact, count, callLogIds.toList()))
            }
            _allMissedListWithSIM.emit(RecentState(result, false))
        }
    }

    suspend fun getAllRecentListWithNumber(phoneNumber: String) {
        _allRecentListByNumber.value = RecentState()
        (if (!SharedPref.showBlockList) allRecentWithoutBlockList else allRecentList).collectLatest { recentList ->
            val filteredItems = recentList.filter { recentItem ->
                recentItem.phoneNumber == phoneNumber || recentItem.normalizeNumber == phoneNumber
            }

            val grouped = filteredItems.groupBy { getFormattedDate1(it.callDate) }
            val result = mutableListOf<RecentItem>()

            for ((_, items) in grouped) {
                result.add(RecentItem.Header(items.first().callDate.toString()))
                items.forEach { contact ->
                    result.add(RecentItem.Recent(contact, 1, listOf(contact.callId)))
                }
            }
            _allRecentListByNumber.value = RecentState(result, false)
        }
    }

    suspend fun getAllRecentListWithNumbers(phoneNumber: List<String>) {
        _allRecentListByNumber.value = RecentState()
        (if (!SharedPref.showBlockList) allRecentWithoutBlockList else allRecentList).collectLatest { recentList ->
            val filteredItems = recentList.filter { recentItem ->
                phoneNumber.any { recentItem.phoneNumber == it || recentItem.normalizeNumber == it }
            }

            val grouped = filteredItems.groupBy { getFormattedDate1(it.callDate) }
            val result = mutableListOf<RecentItem>()

            for ((_, items) in grouped) {
                result.add(RecentItem.Header(items.first().callDate.toString()))
                items.forEach { contact ->
                    result.add(RecentItem.Recent(contact, 1, listOf(contact.callId)))
                }
            }
            _allRecentListByNumber.value = RecentState(result, false)
        }
    }

    suspend fun deleteCallLogWithID(callId: List<String>) {
        recentDataSource.deleteCallLogWithID(callId)
    }

    fun getContactDetail(number: String): Flow<NewContactDetail?> {
        return contactDao.getContactDetail(number)
    }
}