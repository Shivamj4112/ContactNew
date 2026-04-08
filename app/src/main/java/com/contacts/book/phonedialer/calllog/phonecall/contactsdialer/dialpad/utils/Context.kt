package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlarmManager
import android.app.AppOpsManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.media.AudioManager
import android.net.Uri
import android.os.Binder
import android.os.Build
import android.os.LocaleList
import android.os.PowerManager
import android.os.Process
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.telecom.TelecomManager
import android.telephony.SubscriptionManager
import android.view.View
import android.widget.Toast
import androidx.annotation.ChecksSdkIntAtLeast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.bumptech.glide.util.Util.isOnMainThread
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.model.CallReminders
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.SIMAccount
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.ReminderReceiver
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.Config
import com.karumi.dexter.Dexter
import com.karumi.dexter.MultiplePermissionsReport
import com.karumi.dexter.PermissionToken
import com.karumi.dexter.listener.PermissionRequest
import com.karumi.dexter.listener.multi.CompositeMultiplePermissionsListener
import com.karumi.dexter.listener.multi.MultiplePermissionsListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

var isChangeMy = false
var isSyncContact = false
var isSyncRecent = false
var isCallEnd = false

val CONTACT_PERMISSION = arrayOf(
    "android.permission.READ_CONTACTS",
    "android.permission.WRITE_CONTACTS"
)

val CALL_LOG_PERMISSION = arrayOf(
    "android.permission.READ_CALL_LOG",
    "android.permission.WRITE_CALL_LOG"
)

val STORAGE_PERMISSION = arrayOf(
    "android.permission.WRITE_EXTERNAL_STORAGE",
    "android.permission.READ_EXTERNAL_STORAGE"
)

val LOG_PERMISSION_GRANTED = arrayOf(
    "android.permission.READ_CALL_LOG",
    "android.permission.WRITE_CALL_LOG"
)

val NOTIFICATION_PERMISSION = arrayOf(
    "android.permission.POST_NOTIFICATIONS"
)

val CALL_PERMISSION = arrayOf(
    "android.permission.CALL_PHONE"
)

val PHONE_STATE_PERMISSION = arrayOf(
    "android.permission.READ_PHONE_STATE"
)

val RINGTONE_PERMISSION = arrayOf(
    "android.permission.WRITE_SETTINGS"
)

val Context.telecomManager: TelecomManager get() = getSystemService(Context.TELECOM_SERVICE) as TelecomManager
val Context.powerManager: PowerManager get() = getSystemService(Context.POWER_SERVICE) as PowerManager
val Context.notificationManager: NotificationManager get() = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
val Context.audioManager: AudioManager get() = getSystemService(Context.AUDIO_SERVICE) as AudioManager
val Context.subscriptionManager: SubscriptionManager get() = getSystemService(AppCompatActivity.TELEPHONY_SUBSCRIPTION_SERVICE) as SubscriptionManager
const val DIALPAD_TONE_LENGTH_MS = 150L

val Context.vibratorManager: VibratorManager
    @RequiresApi(Build.VERSION_CODES.S)
    get() = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager

val Context.vibrator: Vibrator
    @RequiresApi(Build.VERSION_CODES.S)
    get() = vibratorManager.defaultVibrator
val Context.vibrator1: Vibrator get() = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

@ChecksSdkIntAtLeast(api = Build.VERSION_CODES.S)
fun isSPlus() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

@ChecksSdkIntAtLeast(api = Build.VERSION_CODES.Q)
fun isQPlus() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

@ChecksSdkIntAtLeast(api = Build.VERSION_CODES.O)
fun isOreoPlus() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O

@ChecksSdkIntAtLeast(api = Build.VERSION_CODES.O_MR1)
fun isOreoMr1Plus() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1

fun Context.getSharedPrefs(): SharedPreferences =
    getSharedPreferences(PREFS_KEY, Context.MODE_PRIVATE)

fun Context.changeLanguage(language: String?): Context {
    val locale = getSafeLocale(language ?: "en")
    Locale.setDefault(locale)
    val configuration = resources.configuration
    configuration.setLocales(LocaleList(locale))
    configuration.setLayoutDirection(locale)
    return createConfigurationContext(configuration)
}

fun getSafeLocale(languageCode: String): Locale {
    val correctedCode = when (languageCode.lowercase()) {
        "in" -> "id"
        else -> languageCode
    }
    return Locale(correctedCode)
}

fun Context.isNightMode(): Boolean {
    return (resources.configuration.uiMode and
            Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
}

fun ensureBackgroundThread(callback: () -> Unit) {
    if (isOnMainThread()) {
        Thread { callback() }.start()
    } else {
        callback()
    }
}

fun Context.remindMeInMinutes(minute: Int, phoneNumber: String?) {
    val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(this, ReminderReceiver::class.java).apply {
        putExtra("phoneNumber", phoneNumber)
    }
    val pendingIntent = PendingIntent.getBroadcast(
        this, 0, intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val triggerTime = System.currentTimeMillis() + minute * 60 * 1000 // 5 minutes
    try {
        alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun Context.hasPermissions(vararg permissions: String?): Boolean {
    for (permission in permissions) {
        if (ActivityCompat.checkSelfPermission(
                this, permission!!
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
    }
    return true
}

fun Context.isDefaultDialer(): Boolean {
    return if (isQPlus()) {
        val roleManager = getSystemService(RoleManager::class.java)
        roleManager!!.isRoleAvailable(RoleManager.ROLE_DIALER) && roleManager.isRoleHeld(RoleManager.ROLE_DIALER)
    } else {
        telecomManager.defaultDialerPackage == packageName
    }
}

fun Context.checkRunTimePermission1(vararg permArray: String, callback: (Boolean) -> Unit) {
    Dexter.withContext(this).withPermissions(*permArray)
        .withListener(CompositeMultiplePermissionsListener(object :
            MultiplePermissionsListener {
            override fun onPermissionsChecked(multiplePermissionsReport: MultiplePermissionsReport) {
                if (multiplePermissionsReport.areAllPermissionsGranted()) {
                    callback.invoke(true)
                }
            }

            override fun onPermissionRationaleShouldBeShown(
                list: MutableList<PermissionRequest>?,
                permissionToken: PermissionToken?,
            ) {
                permissionToken?.continuePermissionRequest()
            }

        })).onSameThread().check()
}

fun formatEventDate(inputDate: String): String {
    val inputFormatWithYear = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val inputFormatWithoutYear = SimpleDateFormat("--MM-dd", Locale.getDefault())
    val outputFormatWithYear = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val outputFormatWithoutYear = SimpleDateFormat("dd MMM", Locale.getDefault())

    return try {
        if (inputDate.startsWith("--")) {
            val date = inputFormatWithoutYear.parse(inputDate)
            outputFormatWithoutYear.format(date!!)
        } else {
            val date = inputFormatWithYear.parse(inputDate)
            outputFormatWithYear.format(date!!)
        }
    } catch (e: Exception) {
        ""
    }
}

fun Context.getQuickResponse(msg: String): String {
    return when (msg) {
        "Please text me." -> getString(R.string.msg1)
        "Can you call back later?" -> getString(R.string.msg2)
        "I'll call you back." -> getString(R.string.msg3)
        else -> msg
    }
}

fun wallpaperList(): ArrayList<String> {
    return arrayListOf(
        "bg1",
       "bg2",
       "bg3",
       "bg4",
       "bg5",
       "bg6",
       "bg7",
       "bg8",
       "bg9",
       "bg10",
       "bg11",
       "bg12"
    )
}

fun View.visible() = apply { visibility = View.VISIBLE }
fun View.invisible() = apply { visibility = View.INVISIBLE }

val Context.config: Config get() = Config.newInstance(applicationContext)

@SuppressLint("MissingPermission")
fun Context.getAvailableSIMCardLabels(): List<SIMAccount> {
    val simAccounts = mutableListOf<SIMAccount>()
    try {
        telecomManager.callCapablePhoneAccounts.forEachIndexed { index, account ->
            val phoneAccount = telecomManager.getPhoneAccount(account)
            var label = phoneAccount.label.toString()
            var address = phoneAccount.address.toString()
            if (address.startsWith("tel:") && address.substringAfter("tel:").isNotEmpty()) {
                address = Uri.decode(address.substringAfter("tel:"))
                label += " ($address)"
            }

            val sim = SIMAccount(
                index + 1, phoneAccount.accountHandle,
                label, address.substringAfter("tel:")
            )
            simAccounts.add(sim)
        }
    } catch (ignored: Exception) {
    }
    return simAccounts
}

fun isXiomi(): Boolean {
    return "xiaomi" == Build.MANUFACTURER.lowercase()
}

fun isVivo(): Boolean {
    return "vivo" == Build.MANUFACTURER.lowercase()
}

fun Context.xiomiShowOnLockScreenAllowed(): Boolean {
    try {
        val manager = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager?
        @SuppressLint("DiscouragedPrivateApi") val method =
            AppOpsManager::class.java.getDeclaredMethod(
                "checkOpNoThrow",
                Int::class.javaPrimitiveType,
                Int::class.javaPrimitiveType,
                String::class.java
            )
        val result = method.invoke(manager, 10020, Binder.getCallingUid(), packageName) as Int
        return AppOpsManager.MODE_ALLOWED == result
    } catch (e: java.lang.Exception) {
        e.printStackTrace()
    }
    return true
}

fun Context.xiomiBackgroundStartAllowed(): Boolean {
    try {
        val mgr = getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager?
        val method = AppOpsManager::class.java.getMethod(
            "checkOpNoThrow",
            Int::class.javaPrimitiveType,
            Int::class.javaPrimitiveType,
            String::class.java
        )
        val result = method.invoke(mgr, 10021, Process.myUid(), packageName) as Int
        return AppOpsManager.MODE_ALLOWED == result
    } catch (e: java.lang.Exception) {
        e.printStackTrace()
    }
    return true
}

fun Context.vibrateOnDigitPress() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (vibrator.hasVibrator()) {
            vibrator.vibrate(
                VibrationEffect.createOneShot(70, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        }
    } else {
        if (vibrator1.hasVibrator()) {
            vibrator1.vibrate(70)
        }
    }
}

fun Context.copyToClipboard(text: String) {
    val lang = changeLanguage(SharedPref.language)
    val clip = ClipData.newPlainText(getString(R.string.copied_label), text)
    (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(clip)
    val toastText = lang.getString(R.string.number_copied_to_clipboard_show)
    showToast(toastText)
}

fun Context.showToast(message: String) {
    CoroutineScope(Dispatchers.Main).launch {
        Toast.makeText(this@showToast, message, Toast.LENGTH_SHORT).show()
    }
}

fun Activity.rateUs() {
    val uri = Uri.parse("market://details?id=" + getPackageName())
    val goToMarket = Intent(Intent.ACTION_VIEW, uri)
    goToMarket.addFlags(
        Intent.FLAG_ACTIVITY_NO_HISTORY or
                Intent.FLAG_ACTIVITY_NEW_DOCUMENT or
                Intent.FLAG_ACTIVITY_MULTIPLE_TASK
    )

    try {
        startActivity(goToMarket)
    } catch (e: ActivityNotFoundException) {
        startActivity(Intent(
            Intent.ACTION_VIEW,
            Uri.parse("http://play.google.com/store/apps/details?id=" + getPackageName())
        ))
    }
}

fun Activity.shareApp() {
    try {
        val shareIntent = Intent(Intent.ACTION_SEND)
        shareIntent.setType("text/plain")
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name))
        val shareMessage = ("""
     
     Please try this application
     
     https://play.google.com/store/apps/details?id=${getPackageName()}
     
     """.trimIndent())
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage)
        startActivity(Intent.createChooser(shareIntent, "choose one"))
    } catch (ignored: java.lang.Exception) {
    }
}

fun Context.deleteReminder2(callReminders: CallReminders) {
    val alarmManager = this.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(
        this,
        ReminderReceiver::class.java
    )
    val pendingIntent = PendingIntent.getBroadcast(
        this, callReminders.id, intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    alarmManager.cancel(pendingIntent)
}