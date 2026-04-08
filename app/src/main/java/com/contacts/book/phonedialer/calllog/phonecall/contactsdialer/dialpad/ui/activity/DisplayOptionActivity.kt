package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivityDisplayOptionBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.showNameFormatDialog
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.showSortByDialog
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager

class DisplayOptionActivity : BaseBindActivity<ActivityDisplayOptionBinding>() {

    override fun getViewBinding() = ActivityDisplayOptionBinding.inflate(layoutInflater)

    override fun initData() {
        updateView()
        binding.ivBack.setOnClickListener { finish() }
        binding.clSortBy.setOnClickListener {
            showSortByDialog {
                when (it) {
                    0 -> {
                        SharedPref.sortByContact = true
                        updateView()
                    }

                    1 -> {
                        SharedPref.sortByContact = false
                        updateView()
                    }
                }
            }
        }

        binding.clNameFormat.setOnClickListener {
            showNameFormatDialog {
                when (it) {
                    0 -> {
                        SharedPref.nameFormat = true
                        updateView()
                    }
                    1 -> {
                        SharedPref.nameFormat = false
                        updateView()
                    }
                }
            }
        }
    }

    private fun updateView() {
        binding.apply {
            txtSelectedSortBy.text =
                if (SharedPref.sortByContact) getString(R.string.firstName) else getString(R.string.lastName)
            txtSelectedNameFormat.text =
                if (SharedPref.nameFormat) getString(R.string.first_last) else getString(R.string.last_first)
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