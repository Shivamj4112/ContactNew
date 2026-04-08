package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.content.Intent
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.LinearLayoutManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.SettingsItem
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivitySettingBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.SettingsAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.RINGTONE_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SETTING_LIST
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.checkRunTimePermission
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.rateUs
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.shareApp
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.showPermissionDialog
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager

class SettingActivity : BaseBindActivity<ActivitySettingBinding>() {


    private var adapter: SettingsAdapter? = null
    private lateinit var ringtoneLauncher: ActivityResultLauncher<Intent>
    private var ringtone: String = ""

    override fun getViewBinding() = ActivitySettingBinding.inflate(layoutInflater)

    override fun initData() {
        binding.ivBack.setOnClickListener { onBackPressed() }
        setupLauncher()
        initAdapter()
    }

    private fun initAdapter() {
        binding.rvSetting.layoutManager = LinearLayoutManager(this)
        adapter = SettingsAdapter(updatedSettingList()) { item ->
            when (item.id) {
                1 -> {
                    Intent(this, LanguageActivity::class.java).apply { startActivity(this) }
                }
                2 -> {
                    Intent(this, ThemeActivity::class.java).apply { startActivity(this) }
                }
                3 -> {
                    Intent(this, CallEndOptionActivity::class.java).apply { startActivity(this) }
                }
                4 -> {
                    Intent(this, BlockingActivity::class.java).apply { startActivity(this) }
                }
                5 -> {
                    Intent(this, RecycleBinActivity::class.java).apply { startActivity(this) }
                }
                6 -> {
                    Intent(this, CallButtonsActivity::class.java).apply { startActivity(this) }
                }
                7 -> {
                    Intent(this, WallpaperActivity::class.java).apply { startActivity(this) }
                }
                8 -> {
                    if (Settings.System.canWrite(this)) {
                        ringtonePicker()
                    } else {

                        showPermissionDialog(getString(R.string.write_per)) {
                            checkRunTimePermission(*RINGTONE_PERMISSION) {
                                AppOpenManager.overrideAppOpenShow(false)
                            }
                        }
                    }
                }
                9 -> {
                    Intent(this, ImportExportActivity::class.java).apply { startActivity(this) }
                }
                11 -> {
                    Intent(this, DisplayOptionActivity::class.java).apply { startActivity(this) }
                }
                12 -> {
                    Intent(this, SpeedDialActivity::class.java).apply { startActivity(this) }
                }
                13 -> {
                    Intent(this, QuickResponseActivity::class.java).apply { startActivity(this) }
                }
                14 -> {
                    val intent = Intent(Settings.ACTION_SOUND_SETTINGS)
                    if (intent.resolveActivity(packageManager) != null) {
                        startActivity(intent)
                    }
                }
                15 -> {
                    SharedPref.playSound = !SharedPref.playSound
                    adapter?.updateList(updatedSettingList())
                }
                16 -> {
                    AdsUtility.privacyPolicy(this)
                }
                17 -> {
                    rateUs()
                }
                18 -> {
                    shareApp()
                }
            }
        }

        binding.rvSetting.adapter = adapter
    }

    private fun setupLauncher() {
        ringtoneLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == RESULT_OK) {
                    val pickedUri: Uri? =
                        result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
                    if (pickedUri != null) {
                        RingtoneManager.setActualDefaultRingtoneUri(
                            this, RingtoneManager.TYPE_RINGTONE, pickedUri
                        )
                        getRingtoneName()
                    }
                    AppOpenManager.overrideAppOpenShow(false)
                } else {
                    AppOpenManager.overrideAppOpenShow(false)
                }
            }
    }

    private fun ringtonePicker() {
        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_RINGTONE)
            putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Select Call Ringtone")
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)

            val currentUri =
                RingtoneManager.getActualDefaultRingtoneUri(this@SettingActivity, RingtoneManager.TYPE_RINGTONE)
            putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, currentUri)
        }
        ringtoneLauncher.launch(intent)
    }

    private fun getRingtoneName() {
        try {
            val defaultUri: Uri? =
                RingtoneManager.getActualDefaultRingtoneUri(this, RingtoneManager.TYPE_RINGTONE)

            if (defaultUri != null) {
                val ringtone: Ringtone? = RingtoneManager.getRingtone(this, defaultUri)
                val ringtoneTitle = ringtone?.getTitle(this) ?: getString(R.string.default_ringtone)
                this@SettingActivity.ringtone = ringtoneTitle
                adapter?.updateList(updatedSettingList())
            } else {
                ringtone = getString(R.string.default_ringtone)
                adapter?.updateList(updatedSettingList())
            }
        } catch (e: Exception) {
            ringtone = getString(R.string.default_ringtone)
            adapter?.updateList(updatedSettingList())
        }

    }

    private fun updatedSettingList(): List<SettingsItem> {
        val updatedList = SETTING_LIST.toMutableList()


        val switchItemIndex = updatedList.indexOfFirst {
            it is SettingsItem.Setting && it.hasSwitch
        }

        val ringtoneItemIndex = updatedList.indexOfFirst {
            it is SettingsItem.Setting && it.id == 8
        }

        if (ringtoneItemIndex != -1) {
            val oldItem = updatedList[ringtoneItemIndex] as SettingsItem.Setting
            val updatedItem = oldItem.copy(subName = ringtone)
            updatedList.apply {
                this[ringtoneItemIndex] = updatedItem
            }
        }

        if (switchItemIndex != -1) {
            val oldItem = updatedList[switchItemIndex] as SettingsItem.Setting
            val updatedItem = oldItem.copy(switchState = SharedPref.playSound)
            updatedList.apply {
                this[switchItemIndex] = updatedItem
            }
        }

        return updatedList
    }

    override fun networkStateChanged(state: NetworkChangeReceiver.NetworkState?) {
        super.networkStateChanged(state)
        if (state == NetworkChangeReceiver.NetworkState.CONNECTED && !AdsUtility.config.stopAllAd) {
            bannerAd(AdsUtility.config.adMob.settingsBannerId){}
            AdsUtility.loadAdMobInterstitialSettings(this)
        } else {
            binding.adContainer.gone()
        }
    }

    override fun onBackPressed() {
        if (AdsUtility.config.showSettingInter) {
            showInterstitialSettings { super.onBackPressed() }
        } else {
            super.onBackPressed()
        }
    }

    override fun onResume() {
        super.onResume()
        AppOpenManager.submitSettingsActivityName(this)
    }
}