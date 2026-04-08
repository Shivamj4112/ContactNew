package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.datasaurce

import android.content.ContentProviderOperation
import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.ContactsContract
import androidx.core.database.getStringOrNull
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.AddressEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.database.ContactDao
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ConicalNamesEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactAddEditModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactDetailModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.EmailEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.EventEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NoteEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.PhoneNumberEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ProgressBarProgress
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.RelationsEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.WebsiteEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.WorkEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.colorArray
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.removeCountryCode
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalTypeEnum
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.hasPermissions
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isChangeMy
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isSyncContact
import com.example.contact.utils.extractNumberModels
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import java.io.ByteArrayOutputStream
import javax.inject.Inject

class ContactDataSource @Inject constructor(
    @ApplicationContext val context: Context,
    private val contactDao: ContactDao,
) {
    fun getAllContactsFromPhone(type: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            if (!isSyncContact) {
                isSyncContact = true
                var randomIndex = 0
                val (selection, selectionArgs) = if (SharedPref.syncTime > 0 && type == 0) {
                    Pair(
                        "${ContactsContract.Contacts.CONTACT_LAST_UPDATED_TIMESTAMP} >= ?",
                        arrayOf(SharedPref.syncTime.toString())
                    )
                } else {
                    Pair(null, null)
                }

                if (SharedPref.syncTime > 0 && type == 0) "${ContactsContract.Contacts.CONTACT_LAST_UPDATED_TIMESTAMP} >= ?" else null
                val sortOrder =
                    ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME_PRIMARY + " ASC"
                val contactsNumberMap: ArrayList<ContactEntity> = arrayListOf()

                val projection = arrayOf(
                    ContactsContract.CommonDataKinds.Phone.RAW_CONTACT_ID,
                    ContactsContract.RawContacts.CONTACT_ID,
                    ContactsContract.RawContacts.ACCOUNT_TYPE,
                    ContactsContract.RawContacts.ACCOUNT_NAME,
                    ContactsContract.Contacts.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER,
                    ContactsContract.CommonDataKinds.Phone.TYPE,
                    ContactsContract.Contacts.DISPLAY_NAME_ALTERNATIVE,
                    ContactsContract.CommonDataKinds.Photo.PHOTO_URI,
                    ContactsContract.CommonDataKinds.Phone.STARRED,
                    ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY,
                )

                val phoneCursor: Cursor? = context.contentResolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    projection,
                    selection,
                    selectionArgs,
                    sortOrder
                )
                phoneCursor?.use { itCursor ->
                    val accountTypeIndex =
                        itCursor.getColumnIndex(ContactsContract.RawContacts.ACCOUNT_TYPE)
                    val accountNameIndex =
                        itCursor.getColumnIndex(ContactsContract.RawContacts.ACCOUNT_NAME)
                    val displayNameIndex =
                        itCursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
                    val rawIdIndex =
                        itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.RAW_CONTACT_ID)
                    val contactIdIndex =
                        itCursor.getColumnIndex(ContactsContract.RawContacts.CONTACT_ID)
                    val displayAlternativeNameIndex =
                        itCursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME_ALTERNATIVE)
                    val labelTypeIndex =
                        itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.TYPE)
                    val photoUriIndex =
                        itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.PHOTO_URI)
                    val starredIndex =
                        itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.STARRED)
                    val lookupKeyIndex =
                        itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY)
                    val numberIndex =
                        itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

                    while (itCursor.moveToNext()) {
                        val accountType: String =
                            itCursor.getStringOrNull(accountTypeIndex).toString()
                        val accountName = itCursor.getStringOrNull(accountNameIndex)

                        if (!accountType.contains(
                                "whatsapp",
                                ignoreCase = true
                            ) && !accountType.contains(
                                "telegram",
                                ignoreCase = true
                            ) && !accountType.contains(
                                "com.google.android.apps.tachyon", ignoreCase = true
                            )
                        ) {
                            val displayName: String =
                                itCursor.getString(displayNameIndex) ?: "(No Name)"
                            val rawId: Long = itCursor.getLong(rawIdIndex)

                            val contactId = itCursor.getString(contactIdIndex)

                            val displayAlternativeName: String =
                                itCursor.getString(displayAlternativeNameIndex) ?: "(No Name)"
                            val labelType = itCursor.getInt(labelTypeIndex)
                            val photoUri: String? = itCursor.getStringOrNull(photoUriIndex)
                            val starred: Int = itCursor.getInt(starredIndex)
                            val number =
                                itCursor.getStringOrNull(numberIndex).orEmpty().replace("tel:", "")

                            val lookupKey: String = itCursor.getString(lookupKeyIndex)
                            if (randomIndex >= 4) {
                                randomIndex = 0
                            }
                            if (number.isNotBlank()) {
                                val normalizedNumber = number.removeCountryCode()

                                val randomItem = colorArray()[randomIndex]
                                randomIndex++
                                contactsNumberMap.add(
                                    ContactEntity(
                                        rawId = rawId,
                                        contactId = contactId.toLong(),
                                        accountType = accountType,
                                        accountName = accountName ?: "Phone Storage",
                                        displayName = displayName,
                                        number = number,
                                        normalizedNumber = normalizedNumber,
                                        labelType = labelType,
                                        displayAlternativeName = displayAlternativeName,
                                        photoUri = photoUri ?: "",
                                        starred = starred,
                                        lookupKey = lookupKey,
                                        colorType = randomItem,
                                        deleteDate = 0L,
                                        isDeleted = 0,
                                    )
                                )
                            }
                        }
                    }
                }

                insertDataInTransaction(contactsNumberMap, type)
            } else {
                isSyncContact = false
                insertDataInTransaction(emptyList(), type)
            }
        }
    }

    private suspend fun getAllContactsPhoneNumber(type: Int): List<PhoneNumberEntity> =
        withContext(Dispatchers.IO) {
            val (selection, selectionArgs) = if (SharedPref.syncTimeNumber > 0 && type == 0) {
                Pair(
                    "${ContactsContract.Contacts.CONTACT_LAST_UPDATED_TIMESTAMP} >= ?",
                    arrayOf(SharedPref.syncTimeNumber.toString())
                )
            } else {
                Pair(null, null)
            }

            val sortOrder =
                ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME_PRIMARY + " ASC"
            val contactsNumberMap: ArrayList<PhoneNumberEntity> = arrayListOf()

            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.RAW_CONTACT_ID,
                ContactsContract.RawContacts.ACCOUNT_TYPE,
                ContactsContract.RawContacts.ACCOUNT_NAME,
                ContactsContract.CommonDataKinds.Phone._ID,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.IS_PRIMARY,
                ContactsContract.CommonDataKinds.Phone.TYPE,
                ContactsContract.CommonDataKinds.Phone.LABEL,
            )

            val phoneCursor: Cursor? = context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                sortOrder
            )
            val contactsNumberList: ArrayList<PhoneNumberEntity> = arrayListOf()

            phoneCursor?.use { itCursor ->
                val accountTypeIndex =
                    itCursor.getColumnIndex(ContactsContract.RawContacts.ACCOUNT_TYPE)
                val accountNameIndex =
                    itCursor.getColumnIndex(ContactsContract.RawContacts.ACCOUNT_NAME)
                val rawIdIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.RAW_CONTACT_ID)
                val numberIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val idIndex = itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone._ID)
                val labelTypeIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.TYPE)
                val isPrimaryIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.IS_PRIMARY)
                val labelTextIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.LABEL)

                while (itCursor.moveToNext()) {
                    val accountType: String = itCursor.getStringOrNull(accountTypeIndex).toString()
                    val accountName = itCursor.getStringOrNull(accountNameIndex) ?: "Phone Storage"
                    val rawId = itCursor.getLong(rawIdIndex)
                    val number = itCursor.getStringOrNull(numberIndex).orEmpty().replace("tel:", "")

                    if (number.isNotBlank()) {
                        val isWhatsAppAccount = accountType.contains("whatsapp", ignoreCase = true)
                        val id = phoneCursor.getLong(idIndex)
                        val labelType = phoneCursor.getInt(labelTypeIndex)
                        val isPrimary = phoneCursor.getInt(isPrimaryIndex)
                        val labelText =
                            phoneCursor.getStringOrNull(labelTextIndex) ?: getOriginalTypeEnum(
                                labelType
                            ).phoneType
                        val normalizedNumber = number.removeCountryCode()


                        val phoneEntity = PhoneNumberEntity(
                            id = id,
                            rawId = rawId,
                            number = number,
                            normalizedNumber = normalizedNumber,
                            accountType = if (accountName.matches("[0-9]+".toRegex())) "phone" else accountType,
                            accountName = if (accountName.matches("[0-9]+".toRegex())) "Phone Storage" else accountName,
                            labelType = labelType,
                            labelText = labelText,
                            isWhatsapp = isWhatsAppAccount,
                            isPrimary = isPrimary
                        )
                        contactsNumberList.add(phoneEntity)
                    }
                }
                val groupedContacts = contactsNumberList.groupBy { it.normalizedNumber }

                groupedContacts.forEach { (_, contacts) ->
                    val groupedByRawId = contacts.groupBy { it.rawId }
                    groupedByRawId.forEach { (_, contactsWithSameRawId) ->
                        val phoneStorageEntry = contactsWithSameRawId.find {
                            it.accountType.contains(
                                "phone",
                                ignoreCase = true
                            ) || it.accountType.contains(
                                "local",
                                ignoreCase = true
                            ) || it.accountType.contains(
                                "gmail",
                                ignoreCase = true
                            ) || it.accountName.contains(
                                "gmail",
                                ignoreCase = true
                            ) || it.accountName.contains(
                                "Phone Storage",
                                ignoreCase = true
                            ) || it.accountName.contains("SIM", ignoreCase = true)
                        }

                        if (phoneStorageEntry != null) {
                            val hasWhatsAppAccount = contacts.any {
                                it.accountType.contains("whatsapp", ignoreCase = true)
                            }

                            phoneStorageEntry.isWhatsapp = hasWhatsAppAccount
                            contactsNumberMap.add(phoneStorageEntry)
                        }
                    }
                }
                SharedPref.syncTimeNumber = System.currentTimeMillis()
            }
            return@withContext contactsNumberMap
        }

    suspend fun getAllContactNames(type: Int): List<ConicalNamesEntity> =
        withContext(Dispatchers.IO) {
            val baseSelection = "${ContactsContract.Data.MIMETYPE} = ?"

            val timestampSelection = if (SharedPref.syncTimeName > 0 && type == 0) {
                "${ContactsContract.Contacts.CONTACT_LAST_UPDATED_TIMESTAMP} >= ?"
            } else {
                null
            }

            val selection = if (timestampSelection != null) {
                "$baseSelection AND $timestampSelection"
            } else {
                baseSelection
            }

            val selectionArgs = if (SharedPref.syncTimeName > 0 && type == 0) {
                arrayOf(
                    ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE,
                    SharedPref.syncTimeName.toString()
                )
            } else {
                arrayOf(ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE)
            }

            val contactsList = arrayListOf<ConicalNamesEntity>()
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.StructuredName.RAW_CONTACT_ID,
                ContactsContract.CommonDataKinds.StructuredName.MIDDLE_NAME,
                ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME,
                ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME
            )
            val phoneCursor: Cursor? = context.contentResolver.query(
                ContactsContract.Data.CONTENT_URI, projection, selection, selectionArgs, null
            )

            phoneCursor?.use { itCursor ->
                val rawIdIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredName.RAW_CONTACT_ID)
                val middleNameIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredName.MIDDLE_NAME)
                val familyNameIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME)
                val givenNameIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME)

                while (itCursor.moveToNext()) {
                    val rawId = itCursor.getLong(rawIdIndex)
                    val middleName = itCursor.getString(middleNameIndex) ?: ""
                    val familyName = itCursor.getString(familyNameIndex) ?: ""
                    val givenName = itCursor.getString(givenNameIndex) ?: ""

                    contactsList.add(
                        ConicalNamesEntity(
                            rawId = rawId,
                            givenName = givenName,
                            familyName = familyName,
                            middleName = middleName,
                        )
                    )
                }
                SharedPref.syncTimeName = System.currentTimeMillis()
            }
            return@withContext contactsList
        }

    suspend fun getContactEmailList(): List<EmailEntity> = withContext(Dispatchers.IO) {
        val oldList = contactDao.getEmailList()
        val rawList = contactDao.getAllDeleteRawId()


        val newEmailList = arrayListOf<EmailEntity>()
        val projectionE = arrayOf(
            ContactsContract.CommonDataKinds.Email.CONTACT_ID,
            ContactsContract.CommonDataKinds.Email._ID,
            ContactsContract.CommonDataKinds.Email.RAW_CONTACT_ID,
            ContactsContract.CommonDataKinds.Email.DATA1,
            ContactsContract.CommonDataKinds.Email.DATA2,
            ContactsContract.CommonDataKinds.Email.DATA3
        )

        val selection = ("${ContactsContract.Data.MIMETYPE} = ?")
        val selectionArgs = arrayOf(
            ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE
        )
        val cursor = context.contentResolver.query(
            ContactsContract.CommonDataKinds.Email.CONTENT_URI,
            projectionE,
            selection,
            selectionArgs,
            null
        )
        cursor?.use { itCursor ->
            val idIndex = itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Email._ID)
            val rawIdIndex =
                itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Email.RAW_CONTACT_ID)
            val emailAddressIndex =
                itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Email.DATA1)
            val typeIndex = itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Email.DATA2)
            val labelIndex = itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Email.DATA3)


            while (itCursor.moveToNext()) {
                val id = itCursor.getLong(idIndex)
                val rawId = itCursor.getLong(rawIdIndex)
                val emailAddress = itCursor.getString(emailAddressIndex) ?: ""
                val type = itCursor.getInt(typeIndex)
                val label = itCursor.getString(labelIndex) ?: ""

                if (emailAddress.isNotEmpty()) {
                    newEmailList.add(
                        EmailEntity(
                            id = id,
                            rawId = rawId,
                            emailAddress = emailAddress,
                            type = type,
                            label = label,
                        )
                    )
                }
            }
        }

        val newToInsert = newEmailList.filter { newIds ->
            oldList.none { it.id == newIds.id && it.rawId == newIds.rawId && it.emailAddress == newIds.emailAddress && it.type == newIds.type }
        }

        val oldToDelete = oldList.filter { existingIds ->
            newEmailList.none {
                it.id == existingIds.id && it.rawId == existingIds.rawId && it.emailAddress == existingIds.emailAddress && it.type == existingIds.type
            }
        }.filter { existingIds ->
            !rawList.contains(existingIds.rawId)
        }

        contactDao.deleteEmailList(oldToDelete.map { it.id })

        return@withContext newToInsert
    }

    suspend fun getContactEventList(): List<EventEntity> = withContext(Dispatchers.IO) {
        val oldList = contactDao.getEventList()
        val rawList = contactDao.getAllDeleteRawId()
        val newEventList = arrayListOf<EventEntity>()
        val projectionE = arrayOf(
            ContactsContract.CommonDataKinds.Event._ID,
            ContactsContract.CommonDataKinds.Event.RAW_CONTACT_ID,
            ContactsContract.CommonDataKinds.Event.START_DATE,
            ContactsContract.CommonDataKinds.Event.TYPE
        )

        val selection = ("${ContactsContract.Data.MIMETYPE} = ?")
        val selectionArgs = arrayOf(
            ContactsContract.CommonDataKinds.Event.CONTENT_ITEM_TYPE
        )
        val cursor = context.contentResolver.query(
            ContactsContract.Data.CONTENT_URI, projectionE, selection, selectionArgs, null
        )

        cursor?.use { itCursor ->
            val idIndex = itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Event._ID)
            val rawIdIndex =
                itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Event.RAW_CONTACT_ID)
            val eventDateIndex =
                itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Event.START_DATE)
            val eventTypeIndex =
                itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Event.TYPE)

            while (itCursor.moveToNext()) {
                val id = itCursor.getLong(idIndex)
                val rawId = itCursor.getLong(rawIdIndex)
                val eventDate = itCursor.getString(eventDateIndex) ?: ""
                val eventType = itCursor.getInt(eventTypeIndex)

                if (eventDate.isNotEmpty()) {
                    newEventList.add(
                        EventEntity(
                            id = id, rawId = rawId, eventDate = eventDate, eventType = eventType
                        )
                    )
                }
            }
        }

        val newToInsert = newEventList.filter { newIds ->
            oldList.none { it.id == newIds.id && it.rawId == newIds.rawId && it.eventType == newIds.eventType && it.eventDate == newIds.eventDate }
        }
        val oldToDelete = oldList.filter { existingIds ->
            newEventList.none { it.id == existingIds.id && it.rawId == existingIds.rawId && it.eventType == existingIds.eventType && it.eventDate == existingIds.eventDate }
        }.filter { existingIds ->
            !rawList.contains(existingIds.rawId)
        }

        contactDao.deleteEventList(oldToDelete.map { it.id })

        return@withContext newToInsert
    }

    suspend fun getContactNoteList(): List<NoteEntity> = withContext(Dispatchers.IO) {
        val oldNotesList = contactDao.getNoteList()
        val rawList = contactDao.getAllDeleteRawId()
        val newNoteList = arrayListOf<NoteEntity>()
        val projectionE = arrayOf(
            ContactsContract.CommonDataKinds.Note._ID,
            ContactsContract.CommonDataKinds.Note.RAW_CONTACT_ID,
            ContactsContract.CommonDataKinds.Note.NOTE
        )

        val selection = ("${ContactsContract.Data.MIMETYPE} = ?")
        val selectionArgs = arrayOf(
            ContactsContract.CommonDataKinds.Note.CONTENT_ITEM_TYPE
        )
        val cursor = context.contentResolver.query(
            ContactsContract.Data.CONTENT_URI, projectionE, selection, selectionArgs, null
        )

        cursor?.use { itCursor ->
            val idIndex = itCursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Note._ID)
            val rawIdIndex =
                itCursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Note.RAW_CONTACT_ID)
            val noteIndex =
                itCursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Note.NOTE)

            while (itCursor.moveToNext()) {
                val id = itCursor.getLong(idIndex)
                val rawId = itCursor.getLong(rawIdIndex)
                val note = itCursor.getString(noteIndex) ?: ""

                if (note.isNotEmpty()) {
                    newNoteList.add(
                        NoteEntity(
                            id = id, rawId = rawId, note = note
                        )
                    )
                }
            }
        }
        val noteToInsert = newNoteList.filter { newNote ->
            oldNotesList.none { it.id == newNote.id && it.rawId == newNote.rawId && it.note == newNote.note }
        }
        val notesToDelete = oldNotesList.filter { existingNotes ->
            newNoteList.none { it.id == existingNotes.id && it.rawId == existingNotes.rawId && it.note == existingNotes.note }
        }.filter { existingIds ->
            !rawList.contains(existingIds.rawId)
        }

        contactDao.deleteNoteList(notesToDelete.map { it.id })

        return@withContext noteToInsert
    }

    suspend fun getContactWebsiteList(): List<WebsiteEntity> = withContext(Dispatchers.IO) {
        val oldWebsites = contactDao.getWebsitesList()
        val newWebsiteList = arrayListOf<WebsiteEntity>()
        val rawList = contactDao.getAllDeleteRawId()
        val projectionE = arrayOf(
            ContactsContract.CommonDataKinds.Website._ID,
            ContactsContract.CommonDataKinds.Website.RAW_CONTACT_ID,
            ContactsContract.CommonDataKinds.Website.URL
        )

        val selection = ("${ContactsContract.Data.MIMETYPE} = ?")
        val selectionArgs = arrayOf(
            ContactsContract.CommonDataKinds.Website.CONTENT_ITEM_TYPE
        )
        val cursor = context.contentResolver.query(
            ContactsContract.Data.CONTENT_URI, projectionE, selection, selectionArgs, null
        )

        cursor?.use { itCursor ->
            val idIndex =
                itCursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Website._ID)
            val rawIdIndex =
                itCursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Website.RAW_CONTACT_ID)
            val urlIndex =
                itCursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Website.URL)

            while (itCursor.moveToNext()) {
                val id = itCursor.getLong(idIndex)
                val rawId = itCursor.getLong(rawIdIndex)
                val website = itCursor.getString(urlIndex) ?: ""

                if (website.isNotEmpty()) {
                    newWebsiteList.add(
                        WebsiteEntity(
                            id = id, rawId = rawId, website = website
                        )
                    )
                }
            }
        }
        val websitesToInsert = newWebsiteList.filter { newIds ->
            oldWebsites.none { it.id == newIds.id && it.rawId == newIds.rawId && it.website == newIds.website }
        }
        val websitesToDelete = oldWebsites.filter { existingIds ->
            newWebsiteList.none { it.id == existingIds.id && it.rawId == existingIds.rawId && it.website == existingIds.website }
        }.filter { existingIds ->
            !rawList.contains(existingIds.rawId)
        }

        contactDao.deleteWebsites(websitesToDelete.map { it.id })

        return@withContext websitesToInsert
    }

    suspend fun getRelationShipsList(): List<RelationsEntity> = withContext(Dispatchers.IO) {
        val oldRelationShipsList = contactDao.getRelationList()
        val rawList = contactDao.getAllDeleteRawId()
        val newRelationShipList = arrayListOf<RelationsEntity>()
        val projectionE = arrayOf(
            ContactsContract.Data.RAW_CONTACT_ID,
            ContactsContract.CommonDataKinds.Relation._ID,
            ContactsContract.CommonDataKinds.Relation.NAME,
            ContactsContract.CommonDataKinds.Relation.TYPE,
        )

        val selection = ("${ContactsContract.Data.MIMETYPE} = ?")
        val selectionArgs = arrayOf(
            ContactsContract.CommonDataKinds.Relation.CONTENT_ITEM_TYPE
        )
        val cursor = context.contentResolver.query(
            ContactsContract.Data.CONTENT_URI, projectionE, selection, selectionArgs, null
        )

        cursor?.use { itCursor ->
            val idIndex = itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Relation._ID)
            val rawIdIndex = itCursor.getColumnIndex(ContactsContract.Data.RAW_CONTACT_ID)
            val nameIndex = itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Relation.NAME)
            val typeIndex = itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Relation.TYPE)

            while (itCursor.moveToNext()) {
                val id = itCursor.getLong(idIndex)
                val rawId = itCursor.getLong(rawIdIndex)
                val name = itCursor.getString(nameIndex) ?: ""
                val type = itCursor.getInt(typeIndex)

                if (name.isNotEmpty()) {
                    newRelationShipList.add(
                        RelationsEntity(
                            id = id, rawId = rawId, name = name, type = type
                        )
                    )
                }
            }
        }
        val relationShipsToInsert = newRelationShipList.filter { newNote ->
            oldRelationShipsList.none { it.id == newNote.id && it.rawId == newNote.rawId && it.name == newNote.name && it.type == newNote.type }
        }
        val relationShipsToDelete = oldRelationShipsList.filter { existingNotes ->
            newRelationShipList.none { it.id == existingNotes.id && it.rawId == existingNotes.rawId && it.name == existingNotes.name && it.type == existingNotes.type }
        }.filter { existingIds ->
            !rawList.contains(existingIds.rawId)
        }

        contactDao.deleteRelationsList(relationShipsToDelete.map { it.id })

        return@withContext relationShipsToInsert
    }

    suspend fun getWorkInfoList(): List<WorkEntity> = withContext(Dispatchers.IO) {
        val oldWorkInfoList = contactDao.getWorkInfo()
        val rawList = contactDao.getAllDeleteRawId()
        val newWorkInfoList = arrayListOf<WorkEntity>()

        val projectionE = arrayOf(
            ContactsContract.Data.RAW_CONTACT_ID,
            ContactsContract.CommonDataKinds.Organization.COMPANY,
            ContactsContract.CommonDataKinds.Organization.TITLE,
            ContactsContract.CommonDataKinds.Organization.DEPARTMENT
        )

        val selection = ("${ContactsContract.Data.MIMETYPE} = ?")
        val selectionArgs = arrayOf(
            ContactsContract.CommonDataKinds.Organization.CONTENT_ITEM_TYPE
        )
        val cursor = context.contentResolver.query(
            ContactsContract.Data.CONTENT_URI, projectionE, selection, selectionArgs, null
        )

        cursor?.use { itCursor ->
            val rawIdIndex = itCursor.getColumnIndex(ContactsContract.Data.RAW_CONTACT_ID)
            val companyIndex =
                itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Organization.COMPANY)
            val titleIndex =
                itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Organization.TITLE)
            val departmentIndex =
                itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Organization.DEPARTMENT)

            while (itCursor.moveToNext()) {
                val rawId = itCursor.getLong(rawIdIndex)
                val company = itCursor.getString(companyIndex) ?: ""
                val title = itCursor.getString(titleIndex) ?: ""
                val department = itCursor.getString(departmentIndex) ?: ""

                if (rawId != -1L) {
                    newWorkInfoList.add(
                        WorkEntity(
                            rawId = rawId, company = company, title = title, department = department
                        )
                    )
                }
            }
        }
        val workInfoToInsert = newWorkInfoList.filter { newNote ->
            oldWorkInfoList.none { it.rawId == newNote.rawId && it.company == newNote.company && it.title == newNote.title && it.department == newNote.department }
        }
        val workInfoToDelete = oldWorkInfoList.filter { existingNotes ->
            newWorkInfoList.none { it.rawId == existingNotes.rawId && it.company == existingNotes.company && it.title == existingNotes.title && it.department == existingNotes.department }
        }.filter { existingIds ->
            !rawList.contains(existingIds.rawId)
        }

        contactDao.deleteWorkInfo(workInfoToDelete.map { it.rawId })

        return@withContext workInfoToInsert
    }

    suspend fun getAddressList(): List<AddressEntity> = withContext(Dispatchers.IO) {
        val oldAddressList = contactDao.getAddressList()
        val rawList = contactDao.getAllDeleteRawId()
        val newAddressList = arrayListOf<AddressEntity>()

        val projectionE = arrayOf(
            ContactsContract.Data.RAW_CONTACT_ID,
            ContactsContract.CommonDataKinds.StructuredPostal._ID,
            ContactsContract.CommonDataKinds.StructuredPostal.STREET,
            ContactsContract.CommonDataKinds.StructuredPostal.POBOX,
            ContactsContract.CommonDataKinds.StructuredPostal.NEIGHBORHOOD,
            ContactsContract.CommonDataKinds.StructuredPostal.CITY,
            ContactsContract.CommonDataKinds.StructuredPostal.REGION,
            ContactsContract.CommonDataKinds.StructuredPostal.POSTCODE,
            ContactsContract.CommonDataKinds.StructuredPostal.COUNTRY,
            ContactsContract.CommonDataKinds.StructuredPostal.FORMATTED_ADDRESS,
            ContactsContract.CommonDataKinds.StructuredPostal.TYPE,
        )

        val selection = ("${ContactsContract.Data.MIMETYPE} = ?")
        val selectionArgs = arrayOf(
            ContactsContract.CommonDataKinds.StructuredPostal.CONTENT_ITEM_TYPE
        )
        val cursor = context.contentResolver.query(
            ContactsContract.Data.CONTENT_URI, projectionE, selection, selectionArgs, null
        )

        cursor?.use { itCursor ->
            val idIndex =
                itCursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredPostal._ID)
            val rawIdIndex = itCursor.getColumnIndex(ContactsContract.Data.RAW_CONTACT_ID)
            val streetIndex =
                itCursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredPostal.STREET)
            val poBoxIndex =
                itCursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredPostal.POBOX)
            val neighborhoodIndex =
                itCursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredPostal.NEIGHBORHOOD)
            val cityIndex =
                itCursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredPostal.CITY)
            val regionIndex =
                itCursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredPostal.REGION)
            val postcodeIndex =
                itCursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredPostal.POSTCODE)
            val countryIndex =
                itCursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredPostal.COUNTRY)
            val formattedAddressIndex =
                itCursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredPostal.FORMATTED_ADDRESS)
            val typeIndex =
                itCursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredPostal.TYPE)


            while (itCursor.moveToNext()) {
                val id = itCursor.getLong(idIndex)
                val rawId = itCursor.getLong(rawIdIndex)
                val street = itCursor.getString(streetIndex) ?: ""
                val poBox = itCursor.getString(poBoxIndex) ?: ""
                val neighborhood = itCursor.getString(neighborhoodIndex) ?: ""
                val city = itCursor.getString(cityIndex) ?: ""
                val region = itCursor.getString(regionIndex) ?: ""
                val postcode = itCursor.getString(postcodeIndex) ?: ""
                val country = itCursor.getString(countryIndex) ?: ""
                val formattedAddress = itCursor.getString(formattedAddressIndex) ?: ""
                val type = itCursor.getInt(typeIndex)

                if (rawId != -1L) {
                    newAddressList.add(
                        AddressEntity(
                            id = id,
                            rawId = rawId,
                            street = street,
                            poBox = poBox,
                            neighborhood = neighborhood,
                            city = city,
                            region = region,
                            postcode = postcode,
                            country = country,
                            formattedAddress = formattedAddress,
                            type = type
                        )
                    )
                }
            }
        }
        val addressToInsert = newAddressList.filter { newNote ->
            oldAddressList.none { it.id == newNote.id && it.rawId == newNote.rawId && it.street == newNote.street && it.city == newNote.city && it.region == newNote.region && it.postcode == newNote.postcode && it.country == newNote.country && it.formattedAddress == newNote.formattedAddress && it.type == newNote.type }
        }
        val addressToDelete = oldAddressList.filter { existingNotes ->
            newAddressList.none { it.id == existingNotes.id && it.rawId == existingNotes.rawId && it.street == existingNotes.street && it.city == existingNotes.city && it.region == existingNotes.region && it.postcode == existingNotes.postcode && it.country == existingNotes.country && it.formattedAddress == existingNotes.formattedAddress && it.type == existingNotes.type }
        }.filter { existingIds ->
            !rawList.contains(existingIds.rawId)
        }

        contactDao.deleteAddressList(addressToDelete.map { it.id })

        return@withContext addressToInsert
    }

    fun deleteContactList(contactIds: List<Long>) {
        val idString = contactIds.joinToString(separator = ",") { it.toString() }
        val selection = "${ContactsContract.RawContacts.CONTACT_ID} IN ($idString)"
        try {
            context.contentResolver.delete(
                ContactsContract.RawContacts.CONTENT_URI, selection, null
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun addContact(contactModel: ContactAddEditModel): Boolean {
        val contactProviderOperation = ArrayList<ContentProviderOperation>()
        if (contactModel.accountName != "Phone Storage") {
            contactProviderOperation.add(
                ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
                    .withValue(
                        ContactsContract.RawContacts.ACCOUNT_NAME, contactModel.accountName
                    ).withValue(
                        ContactsContract.RawContacts.ACCOUNT_TYPE, contactModel.accountType
                    ).build()
            )
        }

        val newInsert2 = ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
        newInsert2.withValueBackReference(ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0)
        newInsert2.withValue(ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/name")
        newInsert2.withValue(
            ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME, contactModel.displayName
        )
        newInsert2.withValue(
            ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME, contactModel.givenName
        )
        newInsert2.withValue(
            ContactsContract.CommonDataKinds.StructuredName.MIDDLE_NAME, contactModel.middleName
        )
        newInsert2.withValue(
            ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME, contactModel.familyName
        )
        contactProviderOperation.add(newInsert2.build())


        for (phoneNumber in contactModel.numberList) {
            if (phoneNumber.number.isNotEmpty()) {
                val newInsert3 =
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                newInsert3.withValueBackReference(
                    ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0
                )
                newInsert3.withValue(
                    ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/phone_v2"
                )
                newInsert3.withValue(
                    ContactsContract.CommonDataKinds.Phone.NUMBER, phoneNumber.number
                )
                newInsert3.withValue(ContactsContract.CommonDataKinds.Phone.TYPE, phoneNumber.type)
                newInsert3.withValue(
                    ContactsContract.CommonDataKinds.Phone.LABEL, phoneNumber.label
                )
                contactProviderOperation.add(newInsert3.build())
            }
        }

        for (email in contactModel.emailList) {
            val newInsert4 = ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
            newInsert4.withValueBackReference(ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0)
            newInsert4.withValue(ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/email_v2")
            newInsert4.withValue(ContactsContract.CommonDataKinds.Email.ADDRESS, email.email)
            newInsert4.withValue(ContactsContract.CommonDataKinds.Email.TYPE, email.type)
            newInsert4.withValue(ContactsContract.CommonDataKinds.Email.LABEL, email.label)
            contactProviderOperation.add(newInsert4.build())
        }

        for (event in contactModel.eventList) {
            val newInsert6 = ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
            newInsert6.withValueBackReference(ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0)
            newInsert6.withValue(
                ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/contact_event"
            )
            newInsert6.withValue(ContactsContract.CommonDataKinds.Event.START_DATE, event.eventDate)
            newInsert6.withValue(ContactsContract.CommonDataKinds.Event.TYPE, event.type)
            newInsert6.withValue(ContactsContract.CommonDataKinds.Event.LABEL, event.label)
            contactProviderOperation.add(newInsert6.build())
        }

        val newInsert7 = ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
        newInsert7.withValueBackReference(ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0)
        newInsert7.withValue(ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/note")
        newInsert7.withValue(ContactsContract.CommonDataKinds.Note.NOTE, contactModel.note)
        contactProviderOperation.add(newInsert7.build())

        for (website in contactModel.websiteList) {
            val newInsert9 = ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
            newInsert9.withValueBackReference(ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0)
            newInsert9.withValue(ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/website")
            newInsert9.withValue(ContactsContract.CommonDataKinds.Website.URL, website.website)
            newInsert9.withValue(
                ContactsContract.CommonDataKinds.Website.TYPE,
                ContactsContract.CommonDataKinds.Website.TYPE_HOMEPAGE
            )
            contactProviderOperation.add(newInsert9.build())
        }
        for (address in contactModel.addressList) {
            val newInsert10 = ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
            newInsert10.withValueBackReference(ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0)
            newInsert10.withValue(
                ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/postal-address_v2"
            )
            newInsert10.withValue(
                ContactsContract.CommonDataKinds.StructuredPostal.STREET, address.street
            )
            newInsert10.withValue(
                ContactsContract.CommonDataKinds.StructuredPostal.POBOX, address.poBox
            )
            newInsert10.withValue(
                ContactsContract.CommonDataKinds.StructuredPostal.NEIGHBORHOOD, address.neigherhood
            )
            newInsert10.withValue(
                ContactsContract.CommonDataKinds.StructuredPostal.CITY, address.city
            )
            newInsert10.withValue(
                ContactsContract.CommonDataKinds.StructuredPostal.REGION, address.state
            )
            newInsert10.withValue(
                ContactsContract.CommonDataKinds.StructuredPostal.POSTCODE, address.postcode
            )
            newInsert10.withValue(
                ContactsContract.CommonDataKinds.StructuredPostal.COUNTRY, address.country
            )
            newInsert10.withValue(
                ContactsContract.CommonDataKinds.StructuredPostal.TYPE, address.type
            )
            contactProviderOperation.add(newInsert10.build())
        }

        for (relation in contactModel.relationList) {
            val newInsert11 = ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
            newInsert11.withValueBackReference(ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0)
            newInsert11.withValue(
                ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/relation"
            )
            newInsert11.withValue(
                ContactsContract.CommonDataKinds.Relation.NAME, relation.relation
            )
            newInsert11.withValue(
                ContactsContract.CommonDataKinds.Relation.TYPE, relation.type
            )
            contactProviderOperation.add(newInsert11.build())
        }

        val newInsert12 = ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
        newInsert12.withValueBackReference(ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0)
        newInsert12.withValue(
            ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/organization"
        )
        newInsert12.withValue(
            ContactsContract.CommonDataKinds.Organization.COMPANY, contactModel.workInfoList.company
        )
        newInsert12.withValue(
            ContactsContract.CommonDataKinds.Organization.TITLE, contactModel.workInfoList.title
        )
        newInsert12.withValue(
            ContactsContract.CommonDataKinds.Organization.DEPARTMENT,
            contactModel.workInfoList.department
        )
        contactProviderOperation.add(newInsert12.build())

        return try {
            val applyBatchResult = context.contentResolver.applyBatch(
                ContactsContract.AUTHORITY, contactProviderOperation
            )
            val uri = applyBatchResult[0].uri
            val lastPathSegment = uri?.lastPathSegment

            val contactPhotoUri = contactModel.photoUri
            val bArr: ByteArray? = if (contactPhotoUri.isNotEmpty()) {
                val openInputStream =
                    context.contentResolver.openInputStream(Uri.parse(contactPhotoUri))
                openInputStream?.readBytes()
            } else {
                null
            }

            val parseId = ContentUris.parseId(uri!!)
            if (lastPathSegment != null && lastPathSegment != "") {
                if (bArr != null) {
                    addFullSizePhoto(parseId, bArr)
                }
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun addFullSizePhoto(contactId: Long, byteArray: ByteArray) {
        val withAppendedId =
            ContentUris.withAppendedId(ContactsContract.RawContacts.CONTENT_URI, contactId)
        val contentResolver = context.contentResolver
        val uri = Uri.withAppendedPath(withAppendedId, "display_photo")

        contentResolver.openAssetFileDescriptor(uri, "rw").use { assetFileDescriptor ->
            assetFileDescriptor?.createOutputStream()?.use { outputStream ->
                outputStream.write(byteArray)
            }
        }
    }

    fun updateContact(contactModel: ContactAddEditModel): Boolean {
        val contactProviderOperation = ArrayList<ContentProviderOperation>()

        contactProviderOperation.add(
            ContentProviderOperation.newUpdate(ContactsContract.Data.CONTENT_URI).withSelection(
                "${ContactsContract.Data.RAW_CONTACT_ID}=? AND ${ContactsContract.Data.MIMETYPE}=?",
                arrayOf(
                    contactModel.rawId.toString(),
                    ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE
                )
            ).withValue(
                ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME,
                contactModel.givenName
            ).withValue(
                ContactsContract.CommonDataKinds.StructuredName.MIDDLE_NAME,
                contactModel.middleName
            ).withValue(
                ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME,
                contactModel.familyName
            ).build()
        )

        contactProviderOperation.add(
            ContentProviderOperation.newDelete(ContactsContract.Data.CONTENT_URI).withSelection(
                "${ContactsContract.Data.RAW_CONTACT_ID}=? AND " + "${ContactsContract.Data.MIMETYPE}=?",
                arrayOf(
                    contactModel.rawId.toString(),
                    ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE
                )
            ).build()
        )
        for (phoneNumber in contactModel.numberList) {
            contactProviderOperation.add(
                ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                    .withValue(ContactsContract.Data.RAW_CONTACT_ID, contactModel.rawId).withValue(
                        ContactsContract.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE
                    ).withValue(ContactsContract.CommonDataKinds.Phone.NUMBER, phoneNumber.number)
                    .withValue(ContactsContract.CommonDataKinds.Phone.TYPE, phoneNumber.type)
                    .withValue(ContactsContract.CommonDataKinds.Phone.LABEL, phoneNumber.label)
                    .withValue(
                        ContactsContract.CommonDataKinds.Phone.IS_PRIMARY, phoneNumber.isDefault
                    ).build()
            )
        }

        contactProviderOperation.add(
            ContentProviderOperation.newDelete(ContactsContract.Data.CONTENT_URI).withSelection(
                "${ContactsContract.Data.RAW_CONTACT_ID}=? AND " + "${ContactsContract.Data.MIMETYPE}=?",
                arrayOf(
                    contactModel.rawId.toString(),
                    ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE
                )
            ).build()
        )

        for (email in contactModel.emailList) {
            contactProviderOperation.add(
                ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                    .withValue(ContactsContract.Data.RAW_CONTACT_ID, contactModel.rawId).withValue(
                        ContactsContract.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE
                    ).withValue(ContactsContract.CommonDataKinds.Email.ADDRESS, email.email)
                    .withValue(ContactsContract.CommonDataKinds.Email.TYPE, email.type)
                    .withValue(ContactsContract.CommonDataKinds.Email.LABEL, email.label).build()
            )
        }

        contactProviderOperation.add(
            ContentProviderOperation.newDelete(ContactsContract.Data.CONTENT_URI).withSelection(
                "${ContactsContract.Data.RAW_CONTACT_ID}=? AND " + "${ContactsContract.Data.MIMETYPE}=?",
                arrayOf(
                    contactModel.rawId.toString(),
                    ContactsContract.CommonDataKinds.Event.CONTENT_ITEM_TYPE
                )
            ).build()
        )

        for (event in contactModel.eventList) {
            contactProviderOperation.add(
                ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                    .withValue(ContactsContract.Data.RAW_CONTACT_ID, contactModel.rawId).withValue(
                        ContactsContract.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.Event.CONTENT_ITEM_TYPE
                    ).withValue(ContactsContract.CommonDataKinds.Event.START_DATE, event.eventDate)
                    .withValue(ContactsContract.CommonDataKinds.Event.TYPE, event.type).build()
            )
        }

        contactProviderOperation.add(
            ContentProviderOperation.newDelete(ContactsContract.Data.CONTENT_URI).withSelection(
                "${ContactsContract.Data.RAW_CONTACT_ID}=? AND " + "${ContactsContract.Data.MIMETYPE}=?",
                arrayOf(
                    contactModel.rawId.toString(),
                    ContactsContract.CommonDataKinds.Note.CONTENT_ITEM_TYPE
                )
            ).build()
        )

        contactProviderOperation.add(
            ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                .withValue(ContactsContract.Data.RAW_CONTACT_ID, contactModel.rawId).withValue(
                    ContactsContract.Data.MIMETYPE,
                    ContactsContract.CommonDataKinds.Note.CONTENT_ITEM_TYPE
                ).withValue(ContactsContract.CommonDataKinds.Note.NOTE, contactModel.note).build()
        )


        contactProviderOperation.add(
            ContentProviderOperation.newDelete(ContactsContract.Data.CONTENT_URI).withSelection(
                "${ContactsContract.Data.RAW_CONTACT_ID}=? AND " + "${ContactsContract.Data.MIMETYPE}=?",
                arrayOf(
                    contactModel.rawId.toString(),
                    ContactsContract.CommonDataKinds.Website.CONTENT_ITEM_TYPE
                )
            ).build()
        )

        for (website in contactModel.websiteList) {
            contactProviderOperation.add(
                ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                    .withValue(ContactsContract.Data.RAW_CONTACT_ID, contactModel.rawId).withValue(
                        ContactsContract.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.Website.CONTENT_ITEM_TYPE
                    ).withValue(ContactsContract.CommonDataKinds.Website.URL, website.website)
                    .build()
            )
        }
        contactProviderOperation.add(
            ContentProviderOperation.newDelete(ContactsContract.Data.CONTENT_URI).withSelection(
                "${ContactsContract.Data.RAW_CONTACT_ID}=? AND " + "${ContactsContract.Data.MIMETYPE}=?",
                arrayOf(
                    contactModel.rawId.toString(),
                    ContactsContract.CommonDataKinds.StructuredPostal.CONTENT_ITEM_TYPE
                )
            ).build()
        )

        for (address in contactModel.addressList) {
            contactProviderOperation.add(
                ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                    .withValue(ContactsContract.Data.RAW_CONTACT_ID, contactModel.rawId).withValue(
                        ContactsContract.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.StructuredPostal.CONTENT_ITEM_TYPE
                    ).withValue(
                        ContactsContract.CommonDataKinds.StructuredPostal.STREET, address.street
                    ).withValue(
                        ContactsContract.CommonDataKinds.StructuredPostal.POBOX, address.poBox
                    ).withValue(
                        ContactsContract.CommonDataKinds.StructuredPostal.NEIGHBORHOOD,
                        address.neigherhood
                    )
                    .withValue(ContactsContract.CommonDataKinds.StructuredPostal.CITY, address.city)
                    .withValue(
                        ContactsContract.CommonDataKinds.StructuredPostal.REGION, address.state
                    ).withValue(
                        ContactsContract.CommonDataKinds.StructuredPostal.POSTCODE, address.postcode
                    ).withValue(
                        ContactsContract.CommonDataKinds.StructuredPostal.COUNTRY, address.country
                    )
                    .withValue(ContactsContract.CommonDataKinds.StructuredPostal.TYPE, address.type)
                    .build()
            )
        }

        contactProviderOperation.add(
            ContentProviderOperation.newDelete(ContactsContract.Data.CONTENT_URI).withSelection(
                "${ContactsContract.Data.RAW_CONTACT_ID}=? AND " + "${ContactsContract.Data.MIMETYPE}=?",
                arrayOf(
                    contactModel.rawId.toString(),
                    ContactsContract.CommonDataKinds.Relation.CONTENT_ITEM_TYPE
                )
            ).build()
        )

        for (relation in contactModel.relationList) {
            contactProviderOperation.add(
                ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                    .withValue(ContactsContract.Data.RAW_CONTACT_ID, contactModel.rawId).withValue(
                        ContactsContract.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.Relation.CONTENT_ITEM_TYPE
                    ).withValue(
                        ContactsContract.CommonDataKinds.Relation.NAME, relation.relation
                    ).withValue(
                        ContactsContract.CommonDataKinds.Relation.TYPE, relation.type
                    ).build()
            )
        }

        contactProviderOperation.add(
            ContentProviderOperation.newDelete(ContactsContract.Data.CONTENT_URI).withSelection(
                "${ContactsContract.Data.RAW_CONTACT_ID}=? AND " + "${ContactsContract.Data.MIMETYPE}=?",
                arrayOf(
                    contactModel.rawId.toString(),
                    ContactsContract.CommonDataKinds.Organization.CONTENT_ITEM_TYPE
                )
            ).build()
        )

        contactModel.workInfoList?.let {
            contactProviderOperation.add(
                ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                    .withValue(ContactsContract.Data.RAW_CONTACT_ID, contactModel.rawId).withValue(
                        ContactsContract.Data.MIMETYPE,
                        ContactsContract.CommonDataKinds.Organization.CONTENT_ITEM_TYPE
                    ).withValue(
                        ContactsContract.CommonDataKinds.Organization.COMPANY,
                        contactModel.workInfoList.company
                    ).withValue(
                        ContactsContract.CommonDataKinds.Organization.TITLE,
                        contactModel.workInfoList.title
                    ).withValue(
                        ContactsContract.CommonDataKinds.Organization.DEPARTMENT,
                        contactModel.workInfoList.department
                    ).build()
            )
        }


        if (contactModel.photoUri.isNotEmpty()) {
            val bitmap: Bitmap? = getBitmapFromUri(context, Uri.parse(contactModel.photoUri))
            contactModel.rawId?.let {
                if (!updateContactPhoto(
                        context.contentResolver, toByteArray(bitmap!!), it
                    )
                ) {
                    if (contactModel.photoUri != "") {
                        contactProviderOperation.add(
                            ContentProviderOperation.newUpdate(ContactsContract.Data.CONTENT_URI)
                                .withSelection(
                                    ContactsContract.Data.RAW_CONTACT_ID + "=?",
                                    arrayOf(contactModel.rawId.toString())
                                ).withValue(
                                    ContactsContract.Data.MIMETYPE,
                                    ContactsContract.CommonDataKinds.Photo.CONTENT_ITEM_TYPE
                                ).withValue(
                                    ContactsContract.CommonDataKinds.Photo.PHOTO,
                                    toByteArray(bitmap)
                                ).build()
                        )
                    } else {
                        contactProviderOperation.add(
                            ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                                .withValue(ContactsContract.Data.RAW_CONTACT_ID, contactModel.rawId)
                                .withValue(
                                    ContactsContract.Data.MIMETYPE,
                                    ContactsContract.CommonDataKinds.Photo.CONTENT_ITEM_TYPE
                                ).withValue(
                                    ContactsContract.CommonDataKinds.Photo.PHOTO,
                                    toByteArray(bitmap)
                                ).build()
                        )
                    }
                }
            }

        }
        return try {
            context.contentResolver.applyBatch(
                ContactsContract.AUTHORITY, contactProviderOperation
            )
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun getBitmapFromUri(context: Context, uri: Uri?): Bitmap? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri!!)
            BitmapFactory.decodeStream(inputStream)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun updateContactPhoto(
        contentResolver: ContentResolver, bytes: ByteArray?, personId: Long,
    ): Boolean {
        val values = ContentValues().apply {
            put(ContactsContract.Data.RAW_CONTACT_ID, personId)
            put(ContactsContract.Data.IS_SUPER_PRIMARY, 1)
            put(ContactsContract.CommonDataKinds.Photo.PHOTO, bytes)
            put(
                ContactsContract.Data.MIMETYPE,
                ContactsContract.CommonDataKinds.Photo.CONTENT_ITEM_TYPE
            )
        }

        val where =
            ContactsContract.Data.RAW_CONTACT_ID + " = " + personId + " AND " + ContactsContract.Data.MIMETYPE + "=='" + ContactsContract.CommonDataKinds.Photo.CONTENT_ITEM_TYPE + "'"
        val cursor = contentResolver.query(
            ContactsContract.Data.CONTENT_URI, null, where, null, null
        )

        cursor?.use {
            val idIdx = it.getColumnIndexOrThrow(ContactsContract.Data._ID)
            if (it.moveToFirst()) {
                val photoRow = it.getInt(idIdx)
                val result = contentResolver.update(
                    ContactsContract.Data.CONTENT_URI,
                    values,
                    ContactsContract.Data._ID + " = $photoRow",
                    null
                )
                return result == 1
            } else {
                try {
                    val resultUri =
                        contentResolver.insert(ContactsContract.Data.CONTENT_URI, values)
                    return resultUri != null
                } catch (e: Exception) {
                    return false
                }
            }
        }
        return false
    }

    private fun toByteArray(bitmap: Bitmap): ByteArray? {
        val newBitmap = resizeBitmap(bitmap, 500)
        val stream = ByteArrayOutputStream()
        newBitmap?.compress(Bitmap.CompressFormat.JPEG, 50, stream)
        return stream.toByteArray()
    }

    private fun resizeBitmap(source: Bitmap, maxLength: Int): Bitmap? {
        return try {
            if (source.height >= source.width) {
                if (source.height <= maxLength) {
                    return source
                }
                val aspectRatio = source.width.toDouble() / source.height.toDouble()
                val targetWidth = (maxLength * aspectRatio).toInt()
                val result = Bitmap.createScaledBitmap(
                    source, targetWidth, maxLength, false
                )
                result
            } else {
                if (source.width <= maxLength) {
                    return source
                }
                val aspectRatio = source.height.toDouble() / source.width.toDouble()
                val targetHeight = (maxLength * aspectRatio).toInt()
                val result = Bitmap.createScaledBitmap(
                    source, maxLength, targetHeight, false
                )
                result
            }
        } catch (e: java.lang.Exception) {
            source
        }
    }

    fun updateFavorite(contactId: Long, isFavorite: Boolean) {
        if (context.hasPermissions(*CONTACT_PERMISSION)) {
            val contentValues = ContentValues().apply {
                put(ContactsContract.Contacts.STARRED, if (isFavorite) 1 else 0)
            }

            val selection = "${ContactsContract.Contacts._ID} = ?"
            val selectionArgs = arrayOf(contactId.toString())

            context.contentResolver.update(
                ContactsContract.Contacts.CONTENT_URI, contentValues, selection, selectionArgs
            )
        }
    }

    fun isFavorite(contactId: Long): Boolean {
        val selection = "${ContactsContract.Contacts._ID} = ?"
        val selectionArgs = arrayOf(contactId.toString())
        val cursor = context.contentResolver.query(
            ContactsContract.Contacts.CONTENT_URI, null, selection, selectionArgs, null
        )
        cursor?.use {
            if (it.moveToFirst()) {
                return it.getInt(it.getColumnIndexOrThrow(ContactsContract.Contacts.STARRED)) == 1
            }
        }
        return false
    }

    fun deleteUri(): List<Long> {
        val contactIds = mutableListOf<Long>()
        val selection =
            ContactsContract.DeletedContacts.CONTACT_DELETED_TIMESTAMP + " > " + SharedPref.syncTime
        val cursor = context.contentResolver.query(
            ContactsContract.DeletedContacts.CONTENT_URI, null, selection, null, null
        )
        cursor?.use { itCursor ->
            while (itCursor.moveToNext()) {
                val contactId =
                    itCursor.getLong(itCursor.getColumnIndexOrThrow(ContactsContract.DeletedContacts.CONTACT_ID))
                contactIds.add(contactId)
            }
        }
        return contactIds
    }

    suspend fun updateContactDatabase(rawId: Long) = withContext(Dispatchers.IO) {
        val contactJob = async { getAllContactsFromRawId(rawId) }
        val numberJob = async { getAllContactsPhoneNumberRawId(rawId) }
        val conicalNameJob = async { getAllContactNamesRawId(rawId) }
        val emailJob = async { getContactEmailList() }
        val websiteJob = async { getContactWebsiteList() }
        val eventJob = async { getContactEventList() }
        val noteJob = async { getContactNoteList() }
        val relationJob = async { getRelationShipsList() }
        val workInfoJob = async { getWorkInfoList() }
        val addressJob = async { getAddressList() }

        val contacts = contactJob.await()
        val numbers = numberJob.await()
        val conicalNames = conicalNameJob.await()
        val emails = emailJob.await()
        val websites = websiteJob.await()
        val events = eventJob.await()
        val notes = noteJob.await()
        val relation = relationJob.await()
        val workInfo = workInfoJob.await()
        val address = addressJob.await()

        contactDao.insertAllContacts(contacts)

        val existingContactIds = contactDao.getExistingContactIds().map { it.rawId }

        val validConicalNames = conicalNames.filter { it.rawId in existingContactIds }
        val validEmails = emails.filter { it.rawId in existingContactIds }

        val validWebsites = websites.filter { it.rawId in existingContactIds }
        val validEvents = events.filter { it.rawId in existingContactIds }
        val validNotes = notes.filter { it.rawId in existingContactIds }
        val validNumbers = numbers.filter { it.rawId in existingContactIds }
        val validRelation = relation.filter { it.rawId in existingContactIds }
        val validWorkInfo = workInfo.filter { it.rawId in existingContactIds }
        val validAddress = address.filter { it.rawId in existingContactIds }

        contactDao.insertAllNumbers(validNumbers)
        contactDao.insertAllConicalNames(validConicalNames)
        contactDao.insertAllEmails(validEmails)
        contactDao.insertAllWebsites(validWebsites)
        contactDao.insertAllEvents(validEvents)
        contactDao.insertAllNotes(validNotes)
        contactDao.insertAllRelations(validRelation)
        contactDao.insertAllWorkInfo(validWorkInfo)
        contactDao.insertAllAddress(validAddress)
        isChangeMy = false
    }

    private suspend fun getAllContactsFromRawId(rawIds: Long): List<ContactEntity> =
        withContext(Dispatchers.IO) {
            val sortOrder =
                ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME_PRIMARY + " ASC"
            val contactsNumberMap: ArrayList<ContactEntity> = arrayListOf()

            val selection = "${ContactsContract.CommonDataKinds.Phone.RAW_CONTACT_ID} = ?"
            val selectionArgs = arrayOf(rawIds.toString())

            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.RAW_CONTACT_ID,
                ContactsContract.RawContacts.CONTACT_ID,
                ContactsContract.RawContacts.ACCOUNT_TYPE,
                ContactsContract.RawContacts.ACCOUNT_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.NORMALIZED_NUMBER,
                ContactsContract.CommonDataKinds.Phone.TYPE,
                ContactsContract.Contacts.DISPLAY_NAME,
                ContactsContract.Contacts.DISPLAY_NAME_ALTERNATIVE,
                ContactsContract.CommonDataKinds.Phone.TYPE,
                ContactsContract.CommonDataKinds.Phone.LABEL,
                ContactsContract.CommonDataKinds.Photo.PHOTO_URI,
                ContactsContract.CommonDataKinds.Phone.STARRED,
                ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY,
            )

            val phoneCursor: Cursor? = context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                sortOrder
            )

            phoneCursor?.use { itCursor ->
                val accountTypeIndex =
                    itCursor.getColumnIndex(ContactsContract.RawContacts.ACCOUNT_TYPE)
                val accountNameIndex =
                    itCursor.getColumnIndex(ContactsContract.RawContacts.ACCOUNT_NAME)
                val displayNameIndex =
                    itCursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
                val rawIdIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.RAW_CONTACT_ID)
                val contactIdIndex =
                    itCursor.getColumnIndex(ContactsContract.RawContacts.CONTACT_ID)
                val displayAlternativeNameIndex =
                    itCursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME_ALTERNATIVE)
                val labelTypeIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.TYPE)
                val photoUriIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.PHOTO_URI)
                val starredIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.STARRED)
                val lookupKeyIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY)
                val numberIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)

                while (itCursor.moveToNext()) {
                    val accountType: String =
                        itCursor.getStringOrNull(accountTypeIndex).toString()
                    val accountName = itCursor.getStringOrNull(accountNameIndex)
                    if (accountType.contains("whatsapp", ignoreCase = true) || accountType.contains(
                            "telegram",
                            ignoreCase = true
                        ) || accountType.contains(
                            "com.google.android.apps.tachyon", ignoreCase = true
                        )
                    ) {
                    } else {
                        val rawId: Long = itCursor.getLong(rawIdIndex)
                        val contactId = itCursor.getString(contactIdIndex)
                        val displayName: String = itCursor.getString(displayNameIndex)
                        val displayAlternativeName: String =
                            itCursor.getString(displayAlternativeNameIndex)
                        val labelType = itCursor.getInt(labelTypeIndex)
                        val photoUri: String? =
                            itCursor.getStringOrNull(photoUriIndex)
                        val starred: Int = itCursor.getInt(starredIndex)
                        val lookupKey: String = itCursor.getString(lookupKeyIndex)
                        val number =
                            itCursor.getStringOrNull(numberIndex).orEmpty().replace("tel:", "")
                        val normalizedNumber = number.removeCountryCode()

                        contactsNumberMap.add(
                            ContactEntity(
                                rawId = rawId,
                                contactId = contactId.toLong(),
                                accountType = accountType,
                                accountName = accountName ?: "Phone Storage",
                                displayName = displayName,
                                number = number,
                                normalizedNumber = normalizedNumber,
                                labelType = labelType,
                                displayAlternativeName = displayAlternativeName,
                                photoUri = photoUri ?: "",
                                starred = starred,
                                lookupKey = lookupKey,
                                deleteDate = 0L,
                                isDeleted = 0,
                            )
                        )
                    }
                }
            }
            return@withContext contactsNumberMap
        }

    private suspend fun getAllContactsPhoneNumberRawId(rawIds: Long): List<PhoneNumberEntity> =
        withContext(Dispatchers.IO) {
            val databaseContactsList = contactDao.getNumberListByID(rawIds)

            val sortOrder =
                ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME_PRIMARY + " ASC"
            val contactsNumberMap: ArrayList<PhoneNumberEntity> = arrayListOf()

            val selection = "${ContactsContract.CommonDataKinds.Phone.RAW_CONTACT_ID} = ?"
            val selectionArgs = arrayOf(rawIds.toString())

            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone._ID,
                ContactsContract.CommonDataKinds.Phone.RAW_CONTACT_ID,
                ContactsContract.RawContacts.ACCOUNT_TYPE,
                ContactsContract.RawContacts.ACCOUNT_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.TYPE,
                ContactsContract.CommonDataKinds.Phone.LABEL,
                ContactsContract.CommonDataKinds.Phone.IS_PRIMARY
            )

            val phoneCursor: Cursor? = context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                sortOrder
            )
            val contactsNumberList: ArrayList<PhoneNumberEntity> = arrayListOf()

            phoneCursor?.use { itCursor ->
                val accountTypeIndex =
                    itCursor.getColumnIndex(ContactsContract.RawContacts.ACCOUNT_TYPE)
                val accountNameIndex =
                    itCursor.getColumnIndex(ContactsContract.RawContacts.ACCOUNT_NAME)
                val rawIdIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.RAW_CONTACT_ID)
                val numberIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val idIndex = itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone._ID)
                val labelTypeIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.TYPE)
                val isPrimaryIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.IS_PRIMARY)
                val labelTextIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.LABEL)

                while (itCursor.moveToNext()) {
                    val accountType: String = itCursor.getStringOrNull(accountTypeIndex).toString()
                    val accountName = itCursor.getStringOrNull(accountNameIndex) ?: "Phone Storage"
                    val rawId = itCursor.getLong(rawIdIndex)
                    val id = itCursor.getLong(idIndex)
                    val number = itCursor.getStringOrNull(numberIndex).orEmpty().replace("tel:", "")

                    if (number.isNotBlank()) {
                        val isWhatsAppAccount = accountType.contains("whatsapp", ignoreCase = true)
                        val labelType = itCursor.getInt(labelTypeIndex)
                        val isPrimary = itCursor.getInt(isPrimaryIndex)
                        val labelText =
                            itCursor.getStringOrNull(labelTextIndex) ?: getOriginalTypeEnum(
                                labelType
                            ).phoneType
                        val normalizedNumber = number.removeCountryCode()

                        val phoneEntity = PhoneNumberEntity(
                            id = id,
                            rawId = rawId,
                            number = number,
                            normalizedNumber = normalizedNumber,
                            accountType = if (accountName.matches("[0-9]+".toRegex())) "phone" else accountType,
                            accountName = if (accountName.matches("[0-9]+".toRegex())) "Phone Storage" else accountName,
                            labelType = labelType,
                            labelText = labelText,
                            isWhatsapp = isWhatsAppAccount,
                            isPrimary = isPrimary
                        )
                        contactsNumberList.add(phoneEntity)
                    }
                }
                val groupedContacts = contactsNumberList.groupBy { it.normalizedNumber }

                groupedContacts.forEach { (_, contacts) ->
                    val groupedByRawId = contacts.groupBy { it.rawId }
                    groupedByRawId.forEach { (_, contactsWithSameRawId) ->
                        val phoneStorageEntry = contactsWithSameRawId.find {
                            it.accountType.contains(
                                "phone", ignoreCase = true
                            ) || it.accountType.contains(
                                "local", ignoreCase = true
                            ) || it.accountType.contains(
                                "gmail", ignoreCase = true
                            ) || it.accountName.contains(
                                "gmail", ignoreCase = true
                            ) || it.accountName.contains(
                                "Phone Storage", ignoreCase = true
                            ) || it.accountName.contains("SIM", ignoreCase = true)
                        }

                        if (phoneStorageEntry != null) {
                            val hasWhatsAppAccount = contacts.any {
                                it.accountType.contains("whatsapp", ignoreCase = true)
                            }

                            phoneStorageEntry.isWhatsapp = hasWhatsAppAccount
                            contactsNumberMap.add(phoneStorageEntry)
                        }
                    }
                }
            }

            val contactsToDelete = databaseContactsList.filter { dbEntry ->
                contactsNumberMap.none { it.id == dbEntry.id && it.rawId == dbEntry.rawId && it.number == dbEntry.number && it.normalizedNumber == dbEntry.normalizedNumber && it.labelType == dbEntry.labelType && it.isPrimary == dbEntry.isPrimary }
            }
            val contactsToAdd = contactsNumberMap.filter { newEntry ->
                databaseContactsList.none { it.id == newEntry.id && it.rawId == newEntry.rawId && it.number == newEntry.number && it.normalizedNumber == newEntry.normalizedNumber && it.labelType == newEntry.labelType && it.isPrimary == newEntry.isPrimary }
            }

            if (contactsToDelete.isNotEmpty()) {
                contactDao.deleteByRawIdAndNumber(contactsToDelete.map { it.id })
            }
            return@withContext contactsToAdd
        }

    private suspend fun getAllContactNamesRawId(rawId: Long): List<ConicalNamesEntity> =
        withContext(Dispatchers.IO) {
            val selection =
                ("${ContactsContract.Data.RAW_CONTACT_ID} = ? AND " + "${ContactsContract.Data.MIMETYPE} = ?")

            val selectionArgs = arrayOf(
                rawId.toString(), ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE
            )
            val contactsList = arrayListOf<ConicalNamesEntity>()
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.StructuredName.RAW_CONTACT_ID,
                ContactsContract.CommonDataKinds.StructuredName.MIDDLE_NAME,
                ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME,
                ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME
            )
            val phoneCursor: Cursor? = context.contentResolver.query(
                ContactsContract.Data.CONTENT_URI, projection, selection, selectionArgs, null
            )

            phoneCursor?.use { itCursor ->
                val rawIdIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredName.RAW_CONTACT_ID)
                val middleNameIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredName.MIDDLE_NAME)
                val familyNameIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME)
                val givenNameIndex =
                    itCursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME)

                while (itCursor.moveToNext()) {
                    val rawID = itCursor.getLong(rawIdIndex)
                    val middleName = itCursor.getString(middleNameIndex) ?: ""
                    val familyName = itCursor.getString(familyNameIndex) ?: ""
                    val givenName = itCursor.getString(givenNameIndex) ?: ""

                    contactsList.add(
                        ConicalNamesEntity(
                            rawId = rawID,
                            givenName = givenName,
                            familyName = familyName,
                            middleName = middleName,
                        )
                    )
                }
            }
            return@withContext contactsList
        }

    fun restoreContact(contactModel: ContactDetailModel): Boolean {
        val contactProviderOperation = ArrayList<ContentProviderOperation>()
        contactProviderOperation.add(
            ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI).withValue(
                ContactsContract.RawContacts.ACCOUNT_NAME, contactModel.contact.accountName
            ).withValue(
                ContactsContract.RawContacts.ACCOUNT_TYPE, contactModel.contact.accountType
            ).withValue(ContactsContract.RawContacts.STARRED, contactModel.contact.starred)
                .build()
        )
        val newInsert2 = ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
        newInsert2.withValueBackReference(ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0)
        newInsert2.withValue(ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/name")
        newInsert2.withValue(
            ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME,
            contactModel.contact.displayName
        )
        newInsert2.withValue(
            ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME,
            contactModel.conicalNames?.givenName
        )
        newInsert2.withValue(
            ContactsContract.CommonDataKinds.StructuredName.MIDDLE_NAME,
            contactModel.conicalNames?.middleName
        )
        newInsert2.withValue(
            ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME,
            contactModel.conicalNames?.familyName
        )
        contactProviderOperation.add(newInsert2.build())


        val numberList = extractNumberModels(contactModel)
        for (phoneNumber in numberList) {
            if (phoneNumber.number.isNotEmpty()) {
                val newInsert3 =
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                newInsert3.withValueBackReference(
                    ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0
                )
                newInsert3.withValue(
                    ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/phone_v2"
                )
                newInsert3.withValue(
                    ContactsContract.CommonDataKinds.Phone.NUMBER, phoneNumber.number
                )
                newInsert3.withValue(
                    ContactsContract.CommonDataKinds.Phone.TYPE, phoneNumber.labelType
                )
                newInsert3.withValue(
                    ContactsContract.CommonDataKinds.Phone.LABEL, phoneNumber.labelText
                )
                contactProviderOperation.add(newInsert3.build())
            }
        }

        for (email in contactModel.emails) {
            val newInsert4 = ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
            newInsert4.withValueBackReference(ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0)
            newInsert4.withValue(ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/email_v2")
            newInsert4.withValue(ContactsContract.CommonDataKinds.Email.ADDRESS, email.emailAddress)
            newInsert4.withValue(ContactsContract.CommonDataKinds.Email.TYPE, email.type)
            newInsert4.withValue(ContactsContract.CommonDataKinds.Email.LABEL, email.label)
            contactProviderOperation.add(newInsert4.build())
        }

        for (event in contactModel.events) {
            val newInsert6 = ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
            newInsert6.withValueBackReference(ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0)
            newInsert6.withValue(
                ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/contact_event"
            )
            newInsert6.withValue(ContactsContract.CommonDataKinds.Event.START_DATE, event.eventDate)
            newInsert6.withValue(ContactsContract.CommonDataKinds.Event.TYPE, event.eventType)
            contactProviderOperation.add(newInsert6.build())
        }

        for (note in contactModel.notes) {
            val newInsert7 = ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
            newInsert7.withValueBackReference(ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0)
            newInsert7.withValue(ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/note")
            newInsert7.withValue(ContactsContract.CommonDataKinds.Note.NOTE, note.note)
            contactProviderOperation.add(newInsert7.build())
        }

        for (website in contactModel.websites) {
            val newInsert9 = ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
            newInsert9.withValueBackReference(ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0)
            newInsert9.withValue(ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/website")
            newInsert9.withValue(ContactsContract.CommonDataKinds.Website.URL, website.website)
            newInsert9.withValue(
                ContactsContract.CommonDataKinds.Website.TYPE,
                ContactsContract.CommonDataKinds.Website.TYPE_HOMEPAGE
            )
            contactProviderOperation.add(newInsert9.build())
        }

        for (address in contactModel.address) {
            val newInsert10 = ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
            newInsert10.withValueBackReference(ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0)
            newInsert10.withValue(
                ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/postal-address_v2"
            )
            newInsert10.withValue(
                ContactsContract.CommonDataKinds.StructuredPostal.STREET, address.street
            )
            newInsert10.withValue(
                ContactsContract.CommonDataKinds.StructuredPostal.POBOX, address.poBox
            )
            newInsert10.withValue(
                ContactsContract.CommonDataKinds.StructuredPostal.NEIGHBORHOOD, address.neighborhood
            )
            newInsert10.withValue(
                ContactsContract.CommonDataKinds.StructuredPostal.CITY, address.city
            )
            newInsert10.withValue(
                ContactsContract.CommonDataKinds.StructuredPostal.REGION, address.region
            )
            newInsert10.withValue(
                ContactsContract.CommonDataKinds.StructuredPostal.POSTCODE, address.postcode
            )
            newInsert10.withValue(
                ContactsContract.CommonDataKinds.StructuredPostal.COUNTRY, address.country
            )
            newInsert10.withValue(
                ContactsContract.CommonDataKinds.StructuredPostal.TYPE, address.type
            )
            contactProviderOperation.add(newInsert10.build())
        }

        for (relation in contactModel.relations) {
            val newInsert11 = ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
            newInsert11.withValueBackReference(ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0)
            newInsert11.withValue(
                ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/relation"
            )
            newInsert11.withValue(
                ContactsContract.CommonDataKinds.Relation.NAME, relation.name
            )
            newInsert11.withValue(
                ContactsContract.CommonDataKinds.Relation.TYPE, relation.type
            )
            contactProviderOperation.add(newInsert11.build())
        }

        if (contactModel.workInfo?.company?.isNotEmpty() == true || contactModel.workInfo?.title?.isNotEmpty() == true || contactModel.workInfo?.department?.isNotEmpty() == true) {
            val newInsert12 = ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
            newInsert12.withValueBackReference(ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0)
            newInsert12.withValue(
                ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/organization"
            )
            newInsert12.withValue(
                ContactsContract.CommonDataKinds.Organization.COMPANY, contactModel.workInfo.company
            )
            newInsert12.withValue(
                ContactsContract.CommonDataKinds.Organization.TITLE, contactModel.workInfo.title
            )
            newInsert12.withValue(
                ContactsContract.CommonDataKinds.Organization.DEPARTMENT,
                contactModel.workInfo.department
            )
            contactProviderOperation.add(newInsert12.build())
        }

        return try {
            val applyBatchResult = context.contentResolver.applyBatch(
                ContactsContract.AUTHORITY, contactProviderOperation
            )
            val uri = applyBatchResult[0].uri
            val lastPathSegment = uri?.lastPathSegment
            val contactPhotoUri = contactModel.contact.photoUri
            val bArr: ByteArray? = if (!contactPhotoUri.isNullOrEmpty()) {
                val openInputStream =
                    context.contentResolver.openInputStream(Uri.parse(contactPhotoUri))
                openInputStream?.readBytes()
            } else {
                null
            }
            val parseId = ContentUris.parseId(uri!!)

            if (lastPathSegment != null && lastPathSegment != "") {
                if (bArr != null) {
                    addFullSizePhoto(parseId, bArr)
                }
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun restoreContact(contactList: List<ContactDetailModel>) = withContext(Dispatchers.IO) {
        contactList.forEachIndexed { index, contactModel ->
            isChangeMy = true
            val contactProviderOperation = ArrayList<ContentProviderOperation>()
            contactProviderOperation.add(
                ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
                    .withValue(
                        ContactsContract.RawContacts.ACCOUNT_NAME, contactModel.contact.accountName
                    ).withValue(
                        ContactsContract.RawContacts.ACCOUNT_TYPE, contactModel.contact.accountType
                    ).withValue(
                        ContactsContract.RawContacts.STARRED, contactModel.contact.starred
                    ).build()
            )
            val newInsert2 = ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
            newInsert2.withValueBackReference(
                ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0
            )
            newInsert2.withValue(ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/name")
            newInsert2.withValue(
                ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME,
                contactModel.contact.displayName
            )
            newInsert2.withValue(
                ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME,
                contactModel.conicalNames?.givenName
            )
            newInsert2.withValue(
                ContactsContract.CommonDataKinds.StructuredName.MIDDLE_NAME,
                contactModel.conicalNames?.middleName
            )
            newInsert2.withValue(
                ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME,
                contactModel.conicalNames?.familyName
            )
            contactProviderOperation.add(newInsert2.build())

            val numberList = extractNumberModels(contactModel)
            for (phoneNumber in numberList) {
                if (phoneNumber.number.isNotEmpty()) {
                    val newInsert3 =
                        ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                    newInsert3.withValueBackReference(
                        ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0
                    )
                    newInsert3.withValue(
                        ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/phone_v2"
                    )
                    newInsert3.withValue(
                        ContactsContract.CommonDataKinds.Phone.NUMBER, phoneNumber.number
                    )
                    newInsert3.withValue(
                        ContactsContract.CommonDataKinds.Phone.TYPE, phoneNumber.labelType
                    )
                    newInsert3.withValue(
                        ContactsContract.CommonDataKinds.Phone.LABEL, phoneNumber.labelText
                    )
                    contactProviderOperation.add(newInsert3.build())
                }
            }

            for (email in contactModel.emails) {
                val newInsert4 =
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                newInsert4.withValueBackReference(
                    ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0
                )
                newInsert4.withValue(
                    ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/email_v2"
                )
                newInsert4.withValue(
                    ContactsContract.CommonDataKinds.Email.ADDRESS, email.emailAddress
                )
                newInsert4.withValue(ContactsContract.CommonDataKinds.Email.TYPE, email.type)
                newInsert4.withValue(ContactsContract.CommonDataKinds.Email.LABEL, email.label)
                contactProviderOperation.add(newInsert4.build())
            }

            for (event in contactModel.events) {
                val newInsert6 =
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                newInsert6.withValueBackReference(
                    ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0
                )
                newInsert6.withValue(
                    ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/contact_event"
                )
                newInsert6.withValue(
                    ContactsContract.CommonDataKinds.Event.START_DATE, event.eventDate
                )
                newInsert6.withValue(
                    ContactsContract.CommonDataKinds.Event.TYPE, event.eventType
                )
                contactProviderOperation.add(newInsert6.build())
            }

            for (note in contactModel.notes) {
                val newInsert7 =
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                newInsert7.withValueBackReference(
                    ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0
                )
                newInsert7.withValue(
                    ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/note"
                )
                newInsert7.withValue(ContactsContract.CommonDataKinds.Note.NOTE, note.note)
                contactProviderOperation.add(newInsert7.build())
            }

            for (website in contactModel.websites) {
                val newInsert9 =
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                newInsert9.withValueBackReference(
                    ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0
                )
                newInsert9.withValue(
                    ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/website"
                )
                newInsert9.withValue(
                    ContactsContract.CommonDataKinds.Website.URL, website.website
                )
                newInsert9.withValue(
                    ContactsContract.CommonDataKinds.Website.TYPE,
                    ContactsContract.CommonDataKinds.Website.TYPE_HOMEPAGE
                )
                contactProviderOperation.add(newInsert9.build())
            }
            for (address in contactModel.address) {
                val newInsert10 =
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                newInsert10.withValueBackReference(
                    ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0
                )
                newInsert10.withValue(
                    ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/postal-address_v2"
                )
                newInsert10.withValue(
                    ContactsContract.CommonDataKinds.StructuredPostal.STREET, address.street
                )
                newInsert10.withValue(
                    ContactsContract.CommonDataKinds.StructuredPostal.POBOX, address.poBox
                )
                newInsert10.withValue(
                    ContactsContract.CommonDataKinds.StructuredPostal.NEIGHBORHOOD,
                    address.neighborhood
                )
                newInsert10.withValue(
                    ContactsContract.CommonDataKinds.StructuredPostal.CITY, address.city
                )
                newInsert10.withValue(
                    ContactsContract.CommonDataKinds.StructuredPostal.REGION, address.region
                )
                newInsert10.withValue(
                    ContactsContract.CommonDataKinds.StructuredPostal.POSTCODE, address.postcode
                )
                newInsert10.withValue(
                    ContactsContract.CommonDataKinds.StructuredPostal.COUNTRY, address.country
                )
                newInsert10.withValue(
                    ContactsContract.CommonDataKinds.StructuredPostal.TYPE, address.type
                )
                contactProviderOperation.add(newInsert10.build())
            }

            for (relation in contactModel.relations) {
                val newInsert11 =
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                newInsert11.withValueBackReference(
                    ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0
                )
                newInsert11.withValue(
                    ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/relation"
                )
                newInsert11.withValue(
                    ContactsContract.CommonDataKinds.Relation.NAME, relation.name
                )
                newInsert11.withValue(
                    ContactsContract.CommonDataKinds.Relation.TYPE, relation.type
                )
                contactProviderOperation.add(newInsert11.build())
            }

            if (contactModel.workInfo?.company?.isNotEmpty() == true || contactModel.workInfo?.title?.isNotEmpty() == true || contactModel.workInfo?.department?.isNotEmpty() == true) {
                val newInsert12 =
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                newInsert12.withValueBackReference(
                    ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0
                )
                newInsert12.withValue(
                    ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/organization"
                )
                newInsert12.withValue(
                    ContactsContract.CommonDataKinds.Organization.COMPANY,
                    contactModel.workInfo.company
                )
                newInsert12.withValue(
                    ContactsContract.CommonDataKinds.Organization.TITLE, contactModel.workInfo.title
                )
                newInsert12.withValue(
                    ContactsContract.CommonDataKinds.Organization.DEPARTMENT,
                    contactModel.workInfo.department
                )
                contactProviderOperation.add(newInsert12.build())
            }

            try {
                val applyBatchResult = context.contentResolver.applyBatch(
                    ContactsContract.AUTHORITY, contactProviderOperation
                )
                contactDao.deleteContactForRestore(contactModel.contact.contactId)
                EventBus.getDefault().post(ProgressBarProgress(contactList.size, (index + 1)))
                if (contactList.size == (index + 1)) {
                    isChangeMy = false
                }
                val uri = applyBatchResult[0].uri
                val lastPathSegment = uri?.lastPathSegment
                val contactPhotoUri = contactModel.contact.photoUri
                val bArr: ByteArray? = if (!contactPhotoUri.isNullOrEmpty()) {
                    val openInputStream =
                        context.contentResolver.openInputStream(Uri.parse(contactPhotoUri))
                    openInputStream?.readBytes()
                } else {
                    null
                }
                val parseId = ContentUris.parseId(uri!!)

                if (lastPathSegment != null && lastPathSegment != "") {
                    if (bArr != null) {
                        addFullSizePhoto(parseId, bArr)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun setDefaultPhoneNumber(phoneId: Long) {
        try {
            val contentResolver: ContentResolver = context.contentResolver

            val values = ContentValues().apply {
                put(ContactsContract.CommonDataKinds.Phone.IS_PRIMARY, 1)
                put(ContactsContract.CommonDataKinds.Phone.IS_SUPER_PRIMARY, 1)
            }

            val updateUri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI.buildUpon()
                .appendPath(phoneId.toString()).build()

            contentResolver.update(updateUri, values, null, null)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun insertDataInTransaction(contacts: List<ContactEntity>, type: Int) {
        if (contacts.isNotEmpty()) {
            val chunkSize = 900
            contacts.chunked(chunkSize).forEach { chunk ->
                contactDao.insertAllContacts(chunk)
            }
            isSyncContact = false
            SharedPref.syncTime = System.currentTimeMillis()
            SharedPref.syncTimeUpdate = System.currentTimeMillis()
        }
        val existingContactIds = contactDao.getExistingContactIds().map { it.rawId }

        if (existingContactIds.isEmpty()) return
        CoroutineScope(Dispatchers.IO).launch {
            isChangeMy = false
            launch {
                val numbers = getAllContactsPhoneNumber(type)
                val validNumbers = numbers.filter { it.rawId in existingContactIds }
                contactDao.insertAllNumbers(validNumbers)
            }
            launch {
                val conicalNames = getAllContactNames(type)
                val validConicalNames = conicalNames.filter { it.rawId in existingContactIds }
                contactDao.insertAllConicalNames(validConicalNames)
            }
            launch {
                val emails = getContactEmailList()
                val validEmails = emails.filter { it.rawId in existingContactIds }
                contactDao.insertAllEmails(validEmails)
            }
            launch {
                val websites = getContactWebsiteList()
                val validWebsites = websites.filter { it.rawId in existingContactIds }
                contactDao.insertAllWebsites(validWebsites)
            }
            launch {
                val events = getContactEventList()
                val validEvents = events.filter { it.rawId in existingContactIds }
                contactDao.insertAllEvents(validEvents)
            }
            launch {
                val notes = getContactNoteList()
                val validNotes = notes.filter { it.rawId in existingContactIds }
                contactDao.insertAllNotes(validNotes)
            }
            launch {
                val relations = getRelationShipsList()
                val validRelations = relations.filter { it.rawId in existingContactIds }
                contactDao.insertAllRelations(validRelations)
            }
            launch {
                val workInfo = getWorkInfoList()
                val validWorkInfo = workInfo.filter { it.rawId in existingContactIds }
                contactDao.insertAllWorkInfo(validWorkInfo)
            }
            launch {
                val address = getAddressList()
                val validAddress = address.filter { it.rawId in existingContactIds }
                contactDao.insertAllAddress(validAddress)
            }
        }
    }
}