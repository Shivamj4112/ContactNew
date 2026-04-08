package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.telecom.PhoneAccount
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import com.bumptech.glide.util.Util.isOnMainThread
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity.DialerActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.dialog.SelectSIMDialog
import com.hjq.permissions.OnPermissionCallback
import com.hjq.permissions.XXPermissions

fun Activity.hideKeyboard() {
    if (isOnMainThread()) {
        hideKeyboardSync()
    } else {
        Handler(Looper.getMainLooper()).post {
            hideKeyboardSync()
        }
    }
}

fun Activity.hideKeyboardSync() {
    val inputMethodManager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    inputMethodManager.hideSoftInputFromWindow((currentFocus ?: View(this)).windowToken, 0)
    window!!.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
    currentFocus?.clearFocus()
}

fun Activity.startCallIntent(recipient: String) {
    if (isDefaultDialer()) {
        getHandleToUse(null, recipient) { handle ->
            if (hasPermissions(*CALL_PERMISSION)) {
                launchCallIntent(recipient, handle)
            } else {
                checkRunTimePermissionSingle(CALL_PERMISSION[0]) {
                    launchCallIntent(recipient, handle)
                }
            }
        }
    } else {
        launchCallIntent(recipient, null)
    }
}

@SuppressLint("MissingPermission")
fun Activity.getHandleToUse(
    intent: Intent?,
    phoneNumber: String,
    callback: (handle: PhoneAccountHandle?) -> Unit,
) {
    val defaultHandle = telecomManager.getDefaultOutgoingPhoneAccount(PhoneAccount.SCHEME_TEL)
    when {
        intent?.hasExtra(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE) == true -> callback(
            intent.getParcelableExtra(
                TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE
            )!!
        )

        config.getCustomSIM(phoneNumber) != null -> {
            callback(config.getCustomSIM(phoneNumber))
        }
        defaultHandle != null -> callback(defaultHandle)
        else -> {
            val dialogSim = SelectSIMDialog(this, phoneNumber, onDismiss = {
                if (this is DialerActivity) {
                    finish()
                }
            }) { handle ->
                callback(handle)
            }
            dialogSim.show()
        }
    }
}

@SuppressLint("MissingPermission")
fun Context.getHandleToUse(
    intent: Intent?,
    phoneNumber: String,
    callback: (handle: PhoneAccountHandle?) -> Unit,
) {
    val defaultHandle = telecomManager.getDefaultOutgoingPhoneAccount(PhoneAccount.SCHEME_TEL)
    when {
        intent?.hasExtra(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE) == true -> callback(
            intent.getParcelableExtra(
                TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE
            )!!
        )

        config.getCustomSIM(phoneNumber) != null -> {
            callback(config.getCustomSIM(phoneNumber))
        }

        defaultHandle != null -> callback(defaultHandle)

        else -> {
            val availableAccounts = telecomManager.callCapablePhoneAccounts
            if (availableAccounts.isNotEmpty()) {
                callback(availableAccounts[0])
            } else {
                callback(null)
            }
        }
    }
}

fun Activity.launchCallIntent(recipient: String, handle: PhoneAccountHandle? = null) {
    if (!hasPermissions(*CALL_PERMISSION)) {
        val action = Intent.ACTION_DIAL
        Intent(action).apply {
            data = Uri.fromParts("tel", recipient, null)
            launchActivityIntent(this)
        }
    } else {
        val action = Intent.ACTION_CALL
        Intent(action).apply {
            data = Uri.fromParts("tel", recipient, null)

            if (handle != null) {
                putExtra(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, handle)
            }

            if (isDefaultDialer()) {
                val className =
                    "com.example.contact.ui.activity.DialerActivity"
                setClassName(packageName, className)
            }
            launchActivityIntent(this)
        }
    }
}

fun Context.launchActivityIntent(intent: Intent?) {
    try {
        startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, R.string.no_app_found, Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        try {
            val chooser = Intent.createChooser(intent, "Choose App")
            startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        e.printStackTrace()
    }
}

fun Context.checkRunTimePermissionSingle(permArray: String, callback: () -> Unit) {
    XXPermissions.with(this)
        .permission(permArray)
        .request(object : OnPermissionCallback {

            override fun onGranted(permissions: MutableList<String>, allGranted: Boolean) {
                if (allGranted) {
                    callback.invoke()
                }
            }

            override fun onDenied(permissions: MutableList<String>, doNotAskAgain: Boolean) {
                if (doNotAskAgain) {
                    val intent =
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    val uri = Uri.fromParts("package", packageName, null)
                    intent.data = uri
                    startActivity(intent)
                }
            }
        })
}

fun Context.checkRunTimePermission(vararg permArray: String, callback: (Boolean) -> Unit) {
    XXPermissions.with(this)
        .permission(permArray)
        .request(object : OnPermissionCallback {

            override fun onGranted(permissions: MutableList<String>, allGranted: Boolean) {
                if (allGranted) {
                    callback.invoke(true)
                }
            }

            override fun onDenied(permissions: MutableList<String>, doNotAskAgain: Boolean) {
                if (doNotAskAgain) {
                    val intent =
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    val uri = Uri.fromParts("package", packageName, null)
                    intent.data = uri
                    startActivity(intent)
                }
            }
        })
}