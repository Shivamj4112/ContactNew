package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.receiver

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
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity.MainActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.RAW_ID
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.REMINDER_CONTENT
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.changeLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val reminderContent = intent?.getStringExtra(REMINDER_CONTENT) ?: "Reminder!"
        val reminderId = intent?.getIntExtra(RAW_ID, -1) ?: -1

        if (reminderId == -1) return

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "reminder_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminder Notifications"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val lang = context.changeLanguage(SharedPref.language)

        val splashIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            splashIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.icon_remind)
            .setContentTitle(lang.getString(R.string.reminder_alert))
            .setContentText(reminderContent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)

        CoroutineScope(Dispatchers.IO).launch {
            ContactDatabase.getDatabase(context).contactDao().deleteReminder(reminderId)
        }
    }
}