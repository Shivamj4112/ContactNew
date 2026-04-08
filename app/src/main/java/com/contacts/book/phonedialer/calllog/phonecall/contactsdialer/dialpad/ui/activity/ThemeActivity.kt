package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.isVisible
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivityThemeBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager

class ThemeActivity : BaseBindActivity<ActivityThemeBinding>() {

    private var currentTheme: Int = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM

    override fun getViewBinding() = ActivityThemeBinding.inflate(layoutInflater)

    override fun initData() {
        binding.ivBack.setOnClickListener { finish() }

        currentTheme = SharedPref.themPref
        deSelectAll()
        when (currentTheme) {
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM -> binding.ivDefaultCheck.isVisible = true
            AppCompatDelegate.MODE_NIGHT_YES -> binding.ivDarkCheck.isVisible = true
            AppCompatDelegate.MODE_NIGHT_NO -> binding.ivLightCheck.isVisible = true
            else -> binding.ivDefaultCheck.isVisible = true
        }

        binding.clDark.setOnClickListener {
            deSelectAll()
            binding.ivDarkCheck.isVisible = true
            currentTheme = AppCompatDelegate.MODE_NIGHT_YES
        }

        binding.clLight.setOnClickListener {
            deSelectAll()
            binding.ivLightCheck.isVisible = true
            currentTheme = AppCompatDelegate.MODE_NIGHT_NO
        }

        binding.clDefault.setOnClickListener {
            deSelectAll()
            binding.ivDefaultCheck.isVisible = true
            currentTheme = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }

        binding.btnNext.setOnClickListener {
            SharedPref.themPref = currentTheme
            AppCompatDelegate.setDefaultNightMode(currentTheme)
            finish()
        }
    }

    private fun deSelectAll() {
        binding.ivDarkCheck.isVisible = false
        binding.ivLightCheck.isVisible = false
        binding.ivDefaultCheck.isVisible = false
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
        AppOpenManager.submitSettingsActivityName(this)
    }

}