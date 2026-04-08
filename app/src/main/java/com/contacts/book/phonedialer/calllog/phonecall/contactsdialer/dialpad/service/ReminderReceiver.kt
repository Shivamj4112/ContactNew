package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.database.ContactDatabase
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.contactHelper
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.changeLanguage

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val phoneNumber = intent.getStringExtra("phoneNumber") ?: return
        val lang = context.changeLanguage(SharedPref.language)
        contactHelper(context, phoneNumber, ContactDatabase.getDatabase(context).contactDao()) {
            val remindText = "${lang.getString(R.string.call)} ${it.name.ifEmpty { it.number }}"
            createNotificationChannel(context)
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val notificationId = 625

            val callIntent = Intent(context, NotificationActionReceiver::class.java).apply {
                action = "ACTION_CALL_FUNCTION"
                putExtra("phoneNumber", phoneNumber)
            }
            val callPendingIntent = PendingIntent.getBroadcast(
                context, 0, callIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, "reminder_channel_id")
                .setSmallIcon(R.drawable.icon_remind)
                .setContentTitle(lang.getString(R.string.remind_to_call))
                .setContentText(remindText)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .addAction(R.drawable.ic_call, lang.getString(R.string.call), callPendingIntent)
                .build()

            notificationManager.notify(notificationId, notification)
        }
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Reminder Channel"
            val descriptionText = "Channel for call reminders"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel("reminder_channel_id", name, importance).apply {
                description = descriptionText
            }
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}