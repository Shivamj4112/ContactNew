package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.app.Dialog
import android.app.role.RoleManager
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.telecom.TelecomManager
import android.view.ViewGroup
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivityCallEndOptionBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.DialogCallEndBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isDefaultDialer
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.showPermissionDialog
import dagger.hilt.android.AndroidEntryPoint
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager

@AndroidEntryPoint
class CallEndOptionActivity : BaseBindActivity<ActivityCallEndOptionBinding>() {
    private lateinit var contactLauncher: ActivityResultLauncher<Intent>
    private var buttonType = -1
    override fun getViewBinding(): ActivityCallEndOptionBinding =
        ActivityCallEndOptionBinding.inflate(layoutInflater)

    override fun initData() {
        contactLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                SharedPref.showCallEndView = true
                updateSelector()
            }
        setupClick()
    }

    private fun setupClick() {
        binding.ivBack.setOnClickListener {
            onBackPressed()
        }
        updateSelector()

        binding.ivCallEndToggle.setOnClickListener {
            if (!isDefaultDialer()) {
                showPermissionDialog(getString(R.string.default_per)) {
                    buttonType = 1
                    setPhoneDefault()
                }
            } else {
                if (binding.ivCallEndToggle.isSelected) {
                    showToggleDialog()
                } else {
                    SharedPref.showCallEndView = !SharedPref.showCallEndView
                    binding.ivCallEndToggle.isSelected = SharedPref.showCallEndView
                }
            }
        }
    }

    private fun setPhoneDefault() {
        if (getSystemService(TelecomManager::class.java).defaultDialerPackage != packageName) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val rm: RoleManager =
                        getSystemService(ROLE_SERVICE) as RoleManager
                    if (rm.isRoleAvailable(RoleManager.ROLE_DIALER) && !rm.isRoleHeld(RoleManager.ROLE_DIALER)) {
                        val intent = rm.createRequestRoleIntent(RoleManager.ROLE_DIALER)
                        contactLauncher.launch(intent)
                    }
                } else {
                    contactLauncher.launch(Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).apply {
                        putExtra(
                            TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME,
                            packageName
                        )
                    })
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun updateSelector() {
        if (!isDefaultDialer()) {
            binding.ivCallEndToggle.isSelected = false
        } else {
            binding.ivCallEndToggle.isSelected = SharedPref.showCallEndView
        }
    }

    override fun networkStateChanged(state: NetworkChangeReceiver.NetworkState?) {
        super.networkStateChanged(state)
        if (state == NetworkChangeReceiver.NetworkState.CONNECTED && !AdsUtility.config.stopAllAd) {
            bannerAd(AdsUtility.config.adMob.settingsBannerId){}
        } else {
            binding.adContainer.gone()
        }
    }

    override fun onResume() {
        super.onResume()
        updateSelector()
        AppOpenManager.submitSettingsActivityName(this)
    }

    override fun onBackPressed() {
        super.onBackPressed()
    }

    private fun showToggleDialog() {
        val dialog = Dialog(this)
        val dialogBinding = DialogCallEndBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.setCancelable(false)

        dialogBinding.keepBtn.setOnClickListener {
            dialog.dismiss()
        }
        dialogBinding.proceed.setOnClickListener {
            dialog.dismiss()
            SharedPref.showCallEndView = !SharedPref.showCallEndView
            binding.ivCallEndToggle.isSelected = SharedPref.showCallEndView
        }
        dialog.show()
    }
}