package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.datasaurce

import android.annotation.SuppressLint
import android.content.Context
import android.database.Cursor
import android.os.Handler
import android.os.Looper
import android.provider.CallLog
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.database.ContactDao
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.DeleteRecent
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.RecentEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.removeCountryCode
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isSyncRecent
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

class RecentDataSource @Inject constructor(
    @ApplicationContext val context: Context,
    private val contactDao: ContactDao,
) {
    @SuppressLint("Range")
    suspend fun getRecentList() = withContext(Dispatchers.IO) {
        if (!isSyncRecent) {
            isSyncRecent = true
            val recentList: ArrayList<RecentEntity> = arrayListOf()

            val excludedIds = contactDao.getAllRecentListID().map { it.callId }.toList()

            val selection = "${CallLog.Calls._ID} NOT IN (${
                excludedIds.joinToString(",")
            })"

            val projection = arrayOf(
                CallLog.Calls._ID,
                CallLog.Calls.NUMBER,
                CallLog.Calls.DATE,
                CallLog.Calls.TYPE,
                CallLog.Calls.DURATION,
                CallLog.Calls.CACHED_NAME,
                CallLog.Calls.CACHED_NORMALIZED_NUMBER,
                CallLog.Calls.PHONE_ACCOUNT_ID,
            )
            val sortOrder = "${CallLog.Calls.DATE} DESC"

            val cursor = context.contentResolver.query(
                CallLog.Calls.CONTENT_URI, projection, selection, null, sortOrder
            )
            val callLogIds = mutableSetOf<String>()
            if (cursor != null && cursor.count == 0) {
                val projectionDelete = arrayOf(CallLog.Calls._ID)

                val cursorDelete = context.contentResolver.query(
                    CallLog.Calls.CONTENT_URI, projectionDelete, null, null, sortOrder
                )

                val remainingIds = mutableListOf<Long>()

                cursorDelete?.use { cursorDeletes ->
                    while (cursorDeletes.moveToNext()) {
                        val id = cursorDeletes.getLong(
                            cursorDeletes.getColumnIndex(CallLog.Calls._ID)
                        )
                        remainingIds.add(id)
                    }
                }
                val remainingContactIds =
                    excludedIds.filter { !remainingIds.contains(it.toLong()) }
                val remainingId1 = arrayListOf<String>()
                remainingContactIds.forEach { remainingId1.add(it) }

                if (remainingId1.isNotEmpty()) {
                    contactDao.deleteRecentEntries(remainingId1)
                }
                cursorDelete?.close()

            } else {
                if (cursor != null && cursor.count > 0) {

                    while (cursor.moveToNext()) {
                        val callId = cursor.getString(
                            cursor.getColumnIndexOrThrow(CallLog.Calls._ID)
                        )

                        val phoneNumber = cursor.getString(
                            cursor.getColumnIndexOrThrow(CallLog.Calls.NUMBER)
                        )

                        val callDate = cursor.getLong(cursor.getColumnIndexOrThrow(CallLog.Calls.DATE))
                        val callType = cursor.getInt(cursor.getColumnIndexOrThrow(CallLog.Calls.TYPE))
                        val callDuration =
                            cursor.getLong(cursor.getColumnIndexOrThrow(CallLog.Calls.DURATION))

                        val name =
                            cursor.getString(cursor.getColumnIndexOrThrow(CallLog.Calls.CACHED_NAME))
                        val simIndex = cursor.getColumnIndex(CallLog.Calls.PHONE_ACCOUNT_ID).takeIf { it >= 0 }?.let {
                            cursor.getInt(it)
                        } ?: -1

                        val simIndex1 = cursor.getColumnIndex(CallLog.Calls.PHONE_ACCOUNT_ID).takeIf { it >= 0 }?.let {
                            cursor.getString(it)
                        } ?: ""

                        recentList.add(
                            RecentEntity(
                                callId = callId,
                                phoneNumber = phoneNumber,
                                callDate = callDate,
                                callType = callType,
                                callDuration = callDuration,
                                simSlot = simIndex,
                                simSlot1 = simIndex1,
                                name = name ?: "",
                                normalizeNumber = phoneNumber.removeCountryCode(),
                                profilePic = ""
                            )
                        )
                        callLogIds.add(callId)
                    }
                    cursor.close()
                }
                contactDao.insertAllRecent(recentList)
            }
            isSyncRecent = false
        }
    }

    suspend fun deleteCallLogWithID(id: List<String>) {
        try {
            val batchSize = 900
            val batches = id.chunked(batchSize)
            for (batch in batches) {
                contactDao.deleteRecentEntries(batch)
            }
            val idString = id.joinToString(separator = ",") { it }
            val selection = "${CallLog.Calls._ID} IN ($idString)"

            context.contentResolver.delete(
                CallLog.Calls.CONTENT_URI,
                selection,
                null
            )
            Handler(Looper.getMainLooper()).postDelayed({
                EventBus.getDefault().post(DeleteRecent(true))
                Handler(Looper.getMainLooper()).postDelayed({
                    EventBus.getDefault().post(DeleteRecent(true))
                    Handler(Looper.getMainLooper()).postDelayed({
                        EventBus.getDefault().post(DeleteRecent(true))
                        Handler(Looper.getMainLooper()).postDelayed({
                            EventBus.getDefault().post(DeleteRecent(true))
                            Handler(Looper.getMainLooper()).postDelayed({
                                EventBus.getDefault().post(DeleteRecent(true))
                            }, 1000)
                        }, 1000)
                    }, 1000)
                }, 1000)
            }, 1000)
        } catch (e: SecurityException) {
            e.printStackTrace()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getMostRecentCallNumber(): String? {
        val projection = arrayOf(CallLog.Calls.NUMBER)
        val sortOrder = "${CallLog.Calls.DATE} DESC"

        val cursor: Cursor? = context.contentResolver.query(
            CallLog.Calls.CONTENT_URI, projection, null, null, sortOrder
        )

        cursor?.use {
            if (it.moveToFirst()) {
                return it.getString(it.getColumnIndexOrThrow(CallLog.Calls.NUMBER))
            }
        }
        return null
    }
}