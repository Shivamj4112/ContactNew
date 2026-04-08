package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.annotation.SuppressLint
import android.app.role.RoleManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.telecom.TelecomManager
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getHandleToUse
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.hideKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isDefaultDialer
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.telecomManager

class DialerActivity : AppCompatActivity() {
    private var callNumber: Uri? = null
    private lateinit var startForResult: ActivityResultLauncher<Intent>
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        startForResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                if (!isDefaultDialer()) {
                    try {
                        hideKeyboard()
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.parse("package:$packageName")
                            startActivity(this)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    finish()
                } else {
                    initOutgoingCall()
                }
            }


        if (intent.action == Intent.ACTION_CALL && intent.data != null) {
            callNumber = intent.data
            if (!isDefaultDialer()) {
                setPhoneDefault()
            } else {
                initOutgoingCall()
            }
        } else {
            Toast.makeText(this, getString(R.string.something_wrong), Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    @SuppressLint("MissingPermission")
    private fun initOutgoingCall() {
        try {
            getHandleToUse(intent, callNumber.toString()) { handle ->
                if (handle != null) {
                    Bundle().apply {
                        putParcelable(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, handle)
                        putBoolean(TelecomManager.EXTRA_START_CALL_WITH_VIDEO_STATE, false)
                        putBoolean(TelecomManager.EXTRA_START_CALL_WITH_SPEAKERPHONE, false)
                        telecomManager.placeCall(callNumber, this)
                    }
                }
                finish()
            }
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.something_wrong), Toast.LENGTH_SHORT).show()
            finish()
        }
    }


    private fun setPhoneDefault() {
        if (getSystemService(TelecomManager::class.java).defaultDialerPackage != packageName) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val rm: RoleManager = getSystemService(ROLE_SERVICE) as RoleManager
                    if (rm.isRoleAvailable(RoleManager.ROLE_DIALER) && !rm.isRoleHeld(RoleManager.ROLE_DIALER)) {
                        val intent = rm.createRequestRoleIntent(RoleManager.ROLE_DIALER)
                        startForResult.launch(intent)
                    }
                } else {
                    startForResult.launch(Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).apply {
                        putExtra(
                            TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, packageName
                        )
                    })
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}