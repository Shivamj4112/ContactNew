package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.content.Intent
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivityImportExportBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager

class ImportExportActivity : BaseBindActivity<ActivityImportExportBinding>() {

    override fun getViewBinding() = ActivityImportExportBinding.inflate(layoutInflater)

    override fun initData() {
        binding.ivBack.setOnClickListener { finish() }
        binding.clImport.setOnClickListener {
            Intent(this, ContactImportActivity::class.java).apply { startActivity(this) }
        }

        binding.clExport.setOnClickListener {
            Intent(this, ContactImportActivity::class.java).apply { startActivity(this) }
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
        AppOpenManager.submitSettingsActivityName(this)
    }

}