package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.model.CallReminders
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.AddressEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ConicalNamesEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactBGEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactDetailModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.EmailEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.EventEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NewContactDetail
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NoteEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.PhoneNumberEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.QuickResponseModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.RecentEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.RelationsEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.SearchHistoryEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.SpeedDialEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.WebsiteEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.WorkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {
    @Upsert
    suspend fun insertAllContactsInternal(contacts: List<ContactEntity>)

    @Transaction
    suspend fun insertAllContacts(contacts: List<ContactEntity>) {
        insertAllContactsInternal(contacts)
    }

    @Query("SELECT * FROM contacts")
    suspend fun getExistingContactIds(): List<ContactEntity>

    @Query("SELECT * FROM contacts where rawId = :rawId AND isDeleted = 0")
    suspend fun getExistingContact(rawId: Long): NewContactDetail?

    @Query("SELECT COUNT(*) FROM contacts where rawId = :rawId AND isDeleted = 0")
    suspend fun isContactExist(rawId: Long): Int

    @Query("SELECT * FROM contacts where rawId = :rawId AND isDeleted = 0")
    fun getContactDetail(rawId: Long): Flow<ContactDetailModel?>

    @Query(
        """
    SELECT * FROM contacts 
    WHERE isDeleted = 0 
    AND (normalizedNumber = :number OR number = :number 
    OR rawId IN (
        SELECT rawId FROM phone_numbers 
        WHERE normalizedNumber = :number OR number = :number
    ))
    """
    )
    fun getContactDetail(number: String): Flow<NewContactDetail?>

    @Upsert
    suspend fun insertAllNumbers(conicalNames: List<PhoneNumberEntity>)

    @Query("SELECT * FROM phone_numbers WHERE rawId = :rawId")
    suspend fun getNumberListByID(rawId: Long): List<PhoneNumberEntity>

    @Query("DELETE FROM phone_numbers WHERE id IN (:id)")
    suspend fun deleteByRawIdAndNumber(id: List<Long>)

    @Upsert
    suspend fun insertAllConicalNames(conicalNames: List<ConicalNamesEntity>)

    @Upsert
    suspend fun insertAllEmails(emails: List<EmailEntity>)

    @Query("SELECT * FROM email")
    suspend fun getEmailList(): List<EmailEntity>

    @Query("SELECT * FROM email where rawId = :rawId")
    suspend fun getEmailListRaw(rawId: Long): List<EmailEntity>

    @Query("DELETE FROM email WHERE id IN (:ids)")
    suspend fun deleteEmailList(ids: List<Long>)

    @Upsert
    suspend fun insertAllWebsites(websites: List<WebsiteEntity>)

    @Query("SELECT * FROM website")
    suspend fun getWebsitesList(): List<WebsiteEntity>

    @Query("SELECT * FROM website where rawId = :rawId")
    suspend fun getWebsitesListRaw(rawId: Long): List<WebsiteEntity>

    @Query("DELETE FROM website WHERE id IN (:ids)")
    suspend fun deleteWebsites(ids: List<Long>)

    @Upsert
    suspend fun insertAllEvents(events: List<EventEntity>)

    @Query("SELECT * FROM event")
    suspend fun getEventList(): List<EventEntity>

    @Query("SELECT * FROM event where rawId = :rawId")
    suspend fun getEventListRaw(rawId: Long): List<EventEntity>

    @Query("DELETE FROM event WHERE id IN (:ids)")
    suspend fun deleteEventList(ids: List<Long>)

    @Upsert
    suspend fun insertAllNotes(notes: List<NoteEntity>)

    @Query("SELECT * FROM note")
    suspend fun getNoteList(): List<NoteEntity>

    @Query("SELECT * FROM note where rawId = :rawId")
    suspend fun getNoteListRaw(rawId: Long): List<NoteEntity>

    @Query("DELETE FROM note WHERE id IN (:ids)")
    suspend fun deleteNoteList(ids: List<Long>)

    @Upsert
    suspend fun insertAllRelations(relations: List<RelationsEntity>)

    @Query("SELECT * FROM relations")
    suspend fun getRelationList(): List<RelationsEntity>

    @Query("SELECT * FROM relations where rawId = :rawId")
    suspend fun getRelationListRaw(rawId: Long): List<RelationsEntity>

    @Query("DELETE FROM relations WHERE id IN (:ids)")
    suspend fun deleteRelationsList(ids: List<Long>)

    @Upsert
    suspend fun insertAllWorkInfo(relations: List<WorkEntity>)

    @Query("SELECT * FROM workInfo")
    suspend fun getWorkInfo(): List<WorkEntity>

    @Query("SELECT * FROM workInfo where rawId = :rawId")
    suspend fun getWorkInfoListRaw(rawId: Long): List<WorkEntity>

    @Query("DELETE FROM workInfo WHERE rawId IN (:ids)")
    suspend fun deleteWorkInfo(ids: List<Long>)

    @Upsert
    suspend fun insertAllAddress(relations: List<AddressEntity>)

    @Query("SELECT * FROM address")
    suspend fun getAddressList(): List<AddressEntity>

    @Query("SELECT * FROM address where rawId = :rawId")
    suspend fun getAddressListRaw(rawId: Long): List<AddressEntity>

    @Query("DELETE FROM address WHERE id IN (:ids)")
    suspend fun deleteAddressList(ids: List<Long>)

    @Transaction
    @Query("SELECT * FROM contacts where isDeleted = 0")
    fun getAllContactDetails(): Flow<List<ContactDetailModel>>

    @Transaction
    @Query("SELECT * FROM contacts where isDeleted = 0")
    fun getNewAllContactDetails(): Flow<List<NewContactDetail>>

    @Transaction
    @Query(
        """
    SELECT * FROM contacts 
    WHERE isDeleted = 0 
    AND (normalizedNumber = :number 
         OR number = :number 
         OR rawId IN (
            SELECT rawId FROM phone_numbers 
            WHERE normalizedNumber = :number OR number = :number
         )
    )
    """
    )
    fun getContactByNumber(number: String): NewContactDetail?

    @Query("SELECT * FROM contacts where isDeleted = 1")
    fun getAllDeleteContactDetails(): Flow<List<ContactDetailModel>>

    @Query("SELECT rawId FROM contacts where isDeleted = 1")
    fun getAllDeleteRawId(): List<Long>

    @Query("DELETE FROM contacts WHERE contactId IN (:contactIds)")
    suspend fun deleteContact(contactIds: List<Long>)

    @Query("DELETE FROM contacts WHERE contactId = :contactIds")
    fun deleteContactForRestore(contactIds: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllRecent(contacts: List<RecentEntity>)

    @Query("SELECT * FROM recent WHERE (phoneNumber = :number OR normalizeNumber = :number) ORDER BY callDate DESC LIMIT 1")
    fun getFirstRecentItem(number: String): RecentEntity?

    @Query("SELECT * FROM recent ORDER BY callDate DESC")
    fun getAllRecentList(): Flow<List<RecentEntity>>

    @Query("SELECT * FROM recent WHERE callType != 6 ORDER BY callDate DESC")
    fun getAllRecentWithoutBlockList(): Flow<List<RecentEntity>>

    @Query("SELECT * FROM recent WHERE callType = 3 ORDER BY callDate DESC")
    fun getMissedCallList(): Flow<List<RecentEntity>>

    @Query("SELECT * FROM recent WHERE callType = 5 ORDER BY callDate DESC")
    fun getRejectCallList(): Flow<List<RecentEntity>>

    @Query("SELECT * FROM recent WHERE callType = 2 ORDER BY callDate DESC")
    fun getOutgoingCallList(): Flow<List<RecentEntity>>

    @Query("SELECT * FROM recent WHERE callType = 1 ORDER BY callDate DESC")
    fun getIncomingCallList(): Flow<List<RecentEntity>>

    @Query("SELECT * FROM recent WHERE (simSlot = :simNo OR simSlot1 = :simNo1) ORDER BY callDate DESC")
    fun getAllRecentListWithSim(simNo: Int, simNo1: String): Flow<List<RecentEntity>>

    @Query("SELECT * FROM recent WHERE callType != 6 AND (simSlot = :simNo OR simSlot1 = :simNo1) ORDER BY callDate DESC")
    fun getAllRecentWithoutBlockListWithSim(simNo: Int, simNo1: String): Flow<List<RecentEntity>>

    @Query("SELECT * FROM recent WHERE callType = 2 AND (simSlot = :simNo OR simSlot1 = :simNo1) ORDER BY callDate DESC")
    fun getOutgoingCallListWithSim(simNo: Int, simNo1: String): Flow<List<RecentEntity>>

    @Query("SELECT * FROM recent WHERE callType = 1 AND (simSlot = :simNo OR simSlot1 = :simNo1) ORDER BY callDate DESC")
    fun getIncomingCallListWithSim(simNo: Int, simNo1: String): Flow<List<RecentEntity>>

    @Query("SELECT * FROM recent WHERE callType = 5 AND (simSlot = :simNo OR simSlot1 = :simNo1) ORDER BY callDate DESC")
    fun getRejectCallListWithSim(simNo: Int, simNo1: String): Flow<List<RecentEntity>>

    @Query("SELECT * FROM recent WHERE callType = 3 AND (simSlot = :simNo OR simSlot1 = :simNo1) ORDER BY callDate DESC")
    fun getMissedCallListWithSim(simNo: Int, simNo1: String): Flow<List<RecentEntity>>

    @Query("SELECT * FROM recent")
    fun getAllRecentListID(): List<RecentEntity>

    @Query("DELETE  FROM recent WHERE callId IN (:deleteIDs)")
    suspend fun deleteRecentEntries(deleteIDs: List<String>)

    @Query("UPDATE recent SET name =:name, profilePic =:photoUri WHERE callId IN (:callId)")
    suspend fun updateName(callId: List<String>, name: String, photoUri: String)

    @Update
    suspend fun updateRecentList(recentList: List<RecentEntity>)

    //For RecyclerBin
    @Query("UPDATE contacts SET isDeleted = :isDeleted, deleteDate = :deleteDate WHERE contactId IN (:contactIds)")
    suspend fun updateDeletedContact(contactIds: List<Long>, isDeleted: Int, deleteDate: Long)

    @Query("DELETE FROM contacts WHERE isDeleted = 1")
    suspend fun deleteAllRecyclerBin()

    //for Quick Message
    @Query("SELECT * FROM quickResponse")
    fun getAllQuickMessage(): Flow<List<QuickResponseModel>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuickMessage(contacts: List<QuickResponseModel>)

    @Query("DELETE FROM quickResponse where id = :id")
    suspend fun deleteQuickMessage(id: Int)

    @Query("UPDATE quickResponse set message = :message where id = :id")
    suspend fun updateQuickMessage(id: Int, message: String)

    @Insert
    suspend fun insertQuickMsg(quickMessageEntity: QuickResponseModel)

    //for search history
    @Insert
    suspend fun insertSearchData(searchHistoryEntity: SearchHistoryEntity)

    @Query("SELECT * FROM searchHistory ORDER BY searchTimestamp DESC")
    fun getAllSearchHistory(): Flow<List<SearchHistoryEntity>>

    @Query("DELETE FROM searchHistory where contactId = :contactId")
    suspend fun deleteSearchHistory(contactId: Long)

    @Query("DELETE FROM searchHistory")
    suspend fun deleteAllSearchHistory()

    //Speed Dial
    @Query("SELECT * FROM speedDial")
    fun getAllSpeedDialList(): Flow<List<SpeedDialEntity>>

    @Query("SELECT * FROM speedDial")
    suspend fun getAllSpeedDialLists(): List<SpeedDialEntity>

    @Query("DELETE FROM speedDial WHERE speedDialNo = :speedDialNo")
    suspend fun deleteSpeedDial(speedDialNo: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpeedDial(contacts: SpeedDialEntity)

    @Query(
        """
    SELECT * FROM contacts 
    WHERE 
        isDeleted = 0 
        AND (
            (:phoneNumber IS NULL OR normalizedNumber LIKE '%' || :phoneNumber || '%') 
            OR  
            (:phoneNumber IS NULL OR number LIKE '%' || :phoneNumber || '%')
            OR 
            EXISTS (
                SELECT 1 FROM phone_numbers 
                WHERE phone_numbers.rawId = contacts.rawId 
                AND (:phoneNumber IS NULL OR phone_numbers.normalizedNumber LIKE '%' || :phoneNumber || '%' 
                OR phone_numbers.number LIKE '%' || :phoneNumber || '%')
            )
            OR 
            (
                (:phoneNumber IS NOT NULL AND :phoneNumber != '') 
                AND (
                    displayName GLOB :t9GlobPattern
                    OR displayAlternativeName GLOB :t9GlobPattern
                )
            )
        )
    """
    )
    suspend fun getContactsByNumberAndT9Query(
        phoneNumber: String?,
        t9GlobPattern: String?,
    ): List<NewContactDetail>

    @Query("DELETE FROM callReminders WHERE id = :reminderId")
    suspend fun deleteReminder(reminderId: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertReminder(reminder: CallReminders): Long

    @Query("SELECT * FROM callReminders WHERE number = :number")
    fun getReminder(number: String): Flow<List<CallReminders>>

    @Upsert
    suspend fun insertCallerBG(contactBG: ContactBGEntity)

    @Query("SELECT * FROM contactBG WHERE rawId = :rawId")
    fun getCallerBG(rawId: Long): Flow<ContactBGEntity?>
}