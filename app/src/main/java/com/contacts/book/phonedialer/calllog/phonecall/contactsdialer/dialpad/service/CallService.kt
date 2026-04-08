package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service

import android.app.KeyguardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorManager
import android.os.Handler
import android.os.Looper
import android.provider.CallLog
import android.speech.tts.TextToSpeech
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.activity.ActivityCallEnd
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.database.ContactDatabase
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.datasaurce.RecentDataSource
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.CallContact
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed.PhoneState
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.repository.RecentRepository
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.CallManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.CallNotificationManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.getCallContact
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.getCallDuration
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.getStateCompat
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.isOutgoing
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity.CallingActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CALL_CONTACT
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CALL_DURATION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.LOG_PERMISSION_GRANTED
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.audioManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.hasPermissions
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.powerManager
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.sqrt


class CallService : InCallService() {

    private lateinit var recentRepository: RecentRepository

    private val callNotificationManager by lazy {
        CallNotificationManager(
            this, ContactDatabase.getDatabase(this).contactDao()
        )
    }

    override fun onCreate() {
        super.onCreate()
        recentRepository = RecentRepository(
            this, ContactDatabase.getDatabase(this).contactDao(),
            RecentDataSource(this, ContactDatabase.getDatabase(this).contactDao())
        )
    }

    companion object {
        var lastState = -1
        var isCallCutByMe = false
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    private val callListener = object : Call.Callback() {
        override fun onStateChanged(call: Call, state: Int) {
            super.onStateChanged(call, state)
            if ((state == Call.STATE_DISCONNECTED || state == Call.STATE_DISCONNECTING) && (lastState == Call.STATE_RINGING) && !isCallCutByMe) {
                lastState = state
                callNotificationManager.cancelNotification()
                if (call.getCallDuration() <= 0) {
                    callNotificationManager.setupMissedNotification(call)
                }

            } else if (state == Call.STATE_DISCONNECTED || state == Call.STATE_DISCONNECTING) {
                lastState = -1
                callNotificationManager.cancelNotification()
            } else if (state == Call.STATE_ACTIVE) {
                callNotificationManager.setupNotification(inCallService = this@CallService)
            } else {
                lastState = state
                callNotificationManager.setupNotification(inCallService = this@CallService)
            }
            isCallCutByMe = false
        }
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        CallManager.onCallAdded(call)
        CallManager.inCallService = this
        call.registerCallback(callListener)
        if (CallManager.firstCall == null) {
            CallManager.firstCall = call
        }

        lastState = call.state
        val isScreenLocked =
            (getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager).isDeviceLocked
        if (!powerManager.isInteractive || call.isOutgoing() || isScreenLocked) {
            try {
                callNotificationManager.setupNotification(
                    inCallService = this@CallService
                )
                if (CallingActivity.instance == null) {
                    startActivity(CallingActivity.getStartIntent(this))
                }
            } catch (e: Exception) {
                callNotificationManager.setupNotification(inCallService = this@CallService)
            }
        } else {
            callNotificationManager.setupNotification(inCallService = this@CallService)
        }

        if (SharedPref.autoAns && (audioManager.isWiredHeadsetOn || audioManager.isBluetoothScoOn || audioManager.isBluetoothA2dpOn)) {
            Handler(Looper.getMainLooper()).postDelayed({
                receiveCall()
            }, SharedPref.autoCount * 1000L)
        }
    }

    private fun receiveCall() {
        val calls = CallManager.calls

        val isCallRinging = calls.any { it.getStateCompat() == Call.STATE_RINGING }
        val isCallOnHold = calls.any { it.getStateCompat() == Call.STATE_HOLDING }
        val isCallRunning = calls.any { it.getStateCompat() == Call.STATE_ACTIVE }

        if (isCallRinging && isCallOnHold && isCallRunning && (calls.size - CallManager.getConferenceCalls().size) > 2) {
            startActivity(CallingActivity.getStartIntent(this))
        } else {
            CallManager.accept()
        }
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        call.unregisterCallback(callListener)

        val wasPrimaryCall = call == CallManager.getPrimaryCall()
        CallManager.onCallRemoved(call)
        if (CallManager.getPhoneState() == PhoneState.NoCall) {
            Handler(Looper.getMainLooper()).postDelayed({
                checkMissedCall(this)
                CoroutineScope(Dispatchers.IO).launch {
                    if (::recentRepository.isInitialized && hasPermissions(*LOG_PERMISSION_GRANTED)) {
                        recentRepository.getRecentList()
                    }
                }
            }, 1000)
            CallManager.inCallService = null
            Handler(Looper.getMainLooper()).postDelayed({
                val calls = CallManager.firstCall
                getCallContact(
                    applicationContext,
                    calls, ContactDatabase.getDatabase(this).contactDao()
                ) { contact ->
                    if (SharedPref.showCallEndView) {
                        showCallEnd(call, contact)
                    }
                }
                CallManager.firstCall = null
            }, 3500)
            callNotificationManager.cancelNotification()
        } else {
            callNotificationManager.setupNotification(inCallService = this@CallService)
            if (wasPrimaryCall) {
                if (CallingActivity.instance == null) {
                    startActivity(CallingActivity.getStartIntent(this))
                }
            }
        }
    }

    private fun showCallEnd(call: Call, contact: CallContact) {
        val openAppIntent = Intent(this, ActivityCallEnd::class.java)
        openAppIntent.putExtra(CALL_CONTACT, Gson().toJson(contact))
        openAppIntent.putExtra(CALL_DURATION, call.getCallDuration())
        openAppIntent.flags =
            Intent.FLAG_ACTIVITY_BROUGHT_TO_FRONT or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
        startActivity(openAppIntent)
    }

    private fun checkMissedCall(context: Context) {
        if (context.hasPermissions(*LOG_PERMISSION_GRANTED)) {
            val resolver = context.contentResolver
            val cursor = resolver.query(
                CallLog.Calls.CONTENT_URI,
                null,
                "${CallLog.Calls.TYPE} = ? AND ${CallLog.Calls.NEW} = ?",
                arrayOf(CallLog.Calls.MISSED_TYPE.toString(), "1"),
                "${CallLog.Calls.DATE} DESC"
            )

            cursor?.use {
                if (it.moveToFirst()) {
                    val missedCallId = it.getLong(it.getColumnIndexOrThrow(CallLog.Calls._ID))
                    val missedCallNumber =
                        it.getString(it.getColumnIndexOrThrow(CallLog.Calls.NUMBER))
                    markMissedCallAsRead(context, missedCallId)
                }
            }
        }
    }

    private fun markMissedCallAsRead(context: Context, missedCallId: Long) {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(CallLog.Calls.NEW, 0)
        }
        resolver.update(
            CallLog.Calls.CONTENT_URI, values,
            "${CallLog.Calls._ID} = ?", arrayOf(missedCallId.toString())
        )
    }

    override fun onCallAudioStateChanged(audioState: CallAudioState?) {
        super.onCallAudioStateChanged(audioState)
        CallManager.updateAudioRoot()
    }
}