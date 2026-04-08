package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Person
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.telecom.Call
import android.telecom.TelecomManager
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.database.ContactDao
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed.PhoneState
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.CallActionReceiver
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.CallService
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.CountNotificationReceiver
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.RecreateNotificationReceiver
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity.CallingActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity.MainActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.ACCEPT_CALL
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.DECLINE_CALL
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.FRAGMENT_POS
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.changeLanguage
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isOreoPlus
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.notificationManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.powerManager

class CallNotificationManager(private val context: Context, private val contactDao: ContactDao) {
    private val CALL_NOTIFICATION_ID = 1042
    private val ACCEPT_CALL_CODE = 0
    private val DECLINE_CALL_CODE = 1
    private val RECREATE_CALL_CODE = 2
    private val notificationManager = context.notificationManager
    private val callerImageHelper = CallerImageHelper(context)

    fun setupNotification(forceLowPriority: Boolean = false, inCallService: CallService? = null) {
        getCallContact(
            context.applicationContext,
            CallManager.getPrimaryCall(),
            contactDao
        ) { callContact ->
            val callContactAvatar = callerImageHelper.getCallContactAvatar(callContact)
            val callState = CallManager.getState()
            val ifOneCallRunning = CallManager.getPhoneState()

            val isHighPriority = if (ifOneCallRunning is PhoneState.TwoCalls) {
                false
            } else {
                context.powerManager.isInteractive && callState == Call.STATE_RINGING && !forceLowPriority
            }

            val channelId =
                if (isHighPriority) "simple_dialer_call_high_priority" else "simple_dialer_call"

            if (isOreoPlus()) {
                val importance =
                    if (isHighPriority) NotificationManager.IMPORTANCE_HIGH else NotificationManager.IMPORTANCE_DEFAULT
                val name =
                    if (isHighPriority) "call_notification_channel_high_priority" else "call_notification_channel"

                NotificationChannel(channelId, name, importance).apply {
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                    setSound(null, null)
                    notificationManager.createNotificationChannel(this)
                }
            }
            val openAppIntent = CallingActivity.getStartIntent(context)
            val openAppPendingIntent = PendingIntent.getActivity(
                context, 0, openAppIntent,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_IMMUTABLE
                else PendingIntent.FLAG_UPDATE_CURRENT
            )

            val acceptCallIntent = Intent(context, CallActionReceiver::class.java).apply {
                action = ACCEPT_CALL
            }
            val acceptPendingIntent =
                PendingIntent.getBroadcast(
                    context, ACCEPT_CALL_CODE, acceptCallIntent,
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_IMMUTABLE
                    else PendingIntent.FLAG_CANCEL_CURRENT
                )

            val declineCallIntent = Intent(context, CallActionReceiver::class.java).apply {
                action = DECLINE_CALL
            }

            val deleteCallIntent = Intent(context, RecreateNotificationReceiver::class.java)

            val declinePendingIntent =
                PendingIntent.getBroadcast(
                    context, DECLINE_CALL_CODE, declineCallIntent,
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_IMMUTABLE
                    else PendingIntent.FLAG_CANCEL_CURRENT
                )
            val deletePendingIntent =
                PendingIntent.getBroadcast(
                    context, RECREATE_CALL_CODE, deleteCallIntent,
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_IMMUTABLE
                    else PendingIntent.FLAG_CANCEL_CURRENT
                )

            val lang = context.changeLanguage(SharedPref.language)
            var callerName =
                callContact.name.ifEmpty {
                    callContact.number.ifEmpty {
                        lang.getString(R.string.unknown_caller)
                    }
                }
            if (callContact.numberLabel.isNotEmpty()) {
                callerName += " - ${callContact.numberLabel}"
            }

            val contentTextId = when (callState) {
                Call.STATE_RINGING -> R.string.is_calling
                Call.STATE_DIALING -> R.string.dialing
                Call.STATE_DISCONNECTED -> R.string.call_ended
                Call.STATE_DISCONNECTING -> R.string.call_ending
                else -> R.string.ongoing_call
            }


            val contentText = lang.getString(contentTextId)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val icon = Icon.createWithResource(context, R.drawable.ic_profile_with_back)
                val person = Person.Builder().setName(callerName).setIcon(icon)
                    .setImportant(true).build()

                val builder = Notification.Builder(context, channelId)
                    .setSmallIcon(R.drawable.ic_logs_call_swipe)
                    .setContentTitle(callerName)
                    .setContentText(contentText)
                    .setContentIntent(openAppPendingIntent)
                    .setPriority(if (isHighPriority) Notification.PRIORITY_HIGH else Notification.PRIORITY_LOW)
                    .setCategory(Notification.CATEGORY_CALL)
                    .setOngoing(true)
                    .setSound(null)
                    .setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE)
                    .setUsesChronometer(callState == Call.STATE_ACTIVE)
                    .setChannelId(channelId)
                    .setStyle(
                        if (callState == Call.STATE_RINGING)
                            Notification.CallStyle.forIncomingCall(
                                person, declinePendingIntent, acceptPendingIntent
                            ) else
                            Notification.CallStyle.forOngoingCall(
                                person, declinePendingIntent
                            )
                    ).addPerson(person)
                builder.setFullScreenIntent(openAppPendingIntent, true)

                if (callState == Call.STATE_ACTIVE) {
                    var call1: Call? = CallManager.getPrimaryCall()
                    val details = call1?.details
                    details?.let {
                        if (it.hasProperty(Call.Details.PROPERTY_CONFERENCE)) {
                            if (CallManager.calls.isNotEmpty()) {
                                call1 = CallManager.calls[0]
                            }
                        }
                    }
                    val connectTimeMillis =
                        call1?.details?.connectTimeMillis ?: 0L
                    if (connectTimeMillis > 0) {
                        builder.setWhen(connectTimeMillis)
                        builder.setUsesChronometer(true)
                    }
                }

                val notification = builder.build()
                notification.deleteIntent = deletePendingIntent
                if (CallManager.getState() == callState) {
                    if (inCallService != null) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            inCallService.startForeground(
                                CALL_NOTIFICATION_ID,
                                notification,
                                ServiceInfo.FOREGROUND_SERVICE_TYPE_PHONE_CALL
                            )
                        } else {
                            inCallService.startForeground(CALL_NOTIFICATION_ID, notification)
                        }
                    } else {
                        notificationManager.notify(CALL_NOTIFICATION_ID, notification)
                    }
                }
            } else {
                val collapsedView = RemoteViews(context.packageName, R.layout.call_notification).apply {
                    setText(R.id.notification_caller_name, callerName)
                    setText(R.id.notification_call_status, lang.getString(contentTextId))
                    setVisibleIf(R.id.notification_accept_call, callState == Call.STATE_RINGING)
                    setVisibleIf(
                        R.id.notification_call_duration,
                        callState == Call.STATE_ACTIVE || callState == Call.STATE_HOLDING
                    )

                    setOnClickPendingIntent(R.id.notification_decline_call, declinePendingIntent)
                    setOnClickPendingIntent(R.id.notification_accept_call, acceptPendingIntent)

                    if (callContactAvatar != null) {
                        setImageViewBitmap(
                            R.id.notification_thumbnail,
                            callerImageHelper.getCircularBitmap(callContactAvatar)
                        )
                    }

                    val connectTimeMillis =
                        CallManager.getPrimaryCall()?.details?.connectTimeMillis ?: 0L
                    val baseTime: Long =
                        SystemClock.elapsedRealtime() - (System.currentTimeMillis() - connectTimeMillis)

                    if (callState == Call.STATE_ACTIVE || callState == Call.STATE_HOLDING) {
                        setChronometer(
                            R.id.notification_call_duration, baseTime, null, true
                        )
                    }
                }

                val builder = NotificationCompat.Builder(context, channelId)
                    .setSmallIcon(R.drawable.ic_logs_call_swipe)
                    .setContentTitle(callerName)
                    .setContentText(contentText)
                    .setContentIntent(openAppPendingIntent)
                    .setPriority(if (isHighPriority) NotificationManager.IMPORTANCE_HIGH else NotificationCompat.PRIORITY_DEFAULT)
                    .setCategory(Notification.CATEGORY_CALL)
                    .setCustomContentView(collapsedView)
                    .setOngoing(true)
                    .setSound(null)
                    .setChannelId(channelId)
                    .setStyle(NotificationCompat.DecoratedCustomViewStyle())

                builder.setFullScreenIntent(openAppPendingIntent, true)

                val notification = builder.build()
                notification.deleteIntent = deletePendingIntent
                if (CallManager.getState() == callState) {
                    if (inCallService != null) {
                        inCallService.startForeground(CALL_NOTIFICATION_ID, notification)
                    } else {
                        notificationManager.notify(CALL_NOTIFICATION_ID, notification)
                    }
                }
            }
        }
    }

    fun setupMissedNotification(call: Call) {
        try {
            val tm = context.getSystemService(Context.TELECOM_SERVICE) as TelecomManager
            tm.cancelMissedCallsNotification()
            Handler(Looper.getMainLooper()).postDelayed({
                tm.cancelMissedCallsNotification()
            }, 700)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        try {
            val tm = context.getSystemService(Context.TELECOM_SERVICE) as TelecomManager
            tm.cancelMissedCallsNotification()
            Handler(Looper.getMainLooper()).postDelayed({
                tm.cancelMissedCallsNotification()
            }, 1200)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        getCallContact(context.applicationContext, call, contactDao) { callContact ->
            val missedCount = ++SharedPref.missedCount
            val channelId = "call_miss_high_priority"
            if (isOreoPlus()) {
                val importance = NotificationManager.IMPORTANCE_HIGH
                val name = "miss_call_channel_high_priority"

                NotificationChannel(channelId, name, importance).apply {
                    setSound(null, null)
                    notificationManager.createNotificationChannel(this)
                }
            }
            val lang = context.changeLanguage(SharedPref.language)
            val callerName =
                callContact.name.ifEmpty { callContact.number }

            val collapsedView =
                RemoteViews(context.packageName, R.layout.call_missed_notification).apply {
                    setText(R.id.notification_call_status, lang.getString(R.string.missed_call))
                    setText(
                        R.id.notification_caller_name,
                        if (missedCount == 1) callerName else "$missedCount ${lang.getString(R.string.missed_calls)}"
                    )
                }

            val openAppIntent = Intent(context, MainActivity::class.java)
            openAppIntent.flags =
                Intent.FLAG_ACTIVITY_BROUGHT_TO_FRONT or
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            openAppIntent.putExtra(FRAGMENT_POS, 0)
            val openAppPendingIntent =
                PendingIntent.getActivity(context, 0, openAppIntent, PendingIntent.FLAG_MUTABLE)
            val deleteCallIntent = Intent(context, CountNotificationReceiver::class.java)
            val deletePendingIntent =
                PendingIntent.getBroadcast(
                    context, 0, deleteCallIntent,
                    PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_MUTABLE
                )

            val builder = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.notification_missed_icon)
                .setContentIntent(openAppPendingIntent)
                .setPriority(NotificationManager.IMPORTANCE_HIGH)
                .setCustomContentView(collapsedView)
                .setCategory(Notification.CATEGORY_MISSED_CALL)
                .setChannelId(channelId)
                .setAutoCancel(true)
                .setStyle(NotificationCompat.DecoratedCustomViewStyle())

            val notification = builder.build()
            notification.deleteIntent = deletePendingIntent

            notificationManager.notify(10, notification)
        }
    }

    fun cancelNotification() {
        notificationManager.cancel(CALL_NOTIFICATION_ID)
    }

    fun cancelMissedNotification() {
        notificationManager.cancel(10)
    }
}