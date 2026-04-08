package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivityLanguageBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.LanguageAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.SelectionViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.IS_SPLASH
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.LANG_LIST
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import dagger.hilt.android.AndroidEntryPoint
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager
import java.util.Locale

@AndroidEntryPoint
class LanguageActivity : BaseBindActivity<ActivityLanguageBinding>() {

    private val languageViewModel: SelectionViewModel by viewModels()
    private lateinit var languageAdapter: LanguageAdapter
    private var isFromSplash = false

    override fun getViewBinding() = ActivityLanguageBinding.inflate(layoutInflater)

    override fun initData() {
        isFromSplash = intent.getBooleanExtra(IS_SPLASH, false)

        if (isFromSplash) {
            binding.ivBack.visibility = View.GONE
        } else {
            binding.ivBack.visibility = View.VISIBLE
        }

        if (languageViewModel.langPos == -1) {
            languageViewModel.langPos = LANG_LIST.indexOfFirst { it.code == SharedPref.language }
        }
        binding.rvLanguage.layoutManager = LinearLayoutManager(this)
        languageAdapter = LanguageAdapter(LANG_LIST, languageViewModel.langPos) {
            languageViewModel.langPos = it
        }
        binding.ivBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        binding.rvLanguage.adapter = languageAdapter

        binding.btnNext.setOnClickListener {
            val selectedLanguage = languageAdapter.getSelectedLanguage()
            SharedPref.language = selectedLanguage
            SharedPref.languageShown = true

            val locale = Locale(selectedLanguage)
            if (isFromSplash) {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
                updateLocale(locale)
            } else {
                finish()
                updateLocale(locale)
            }
        }

        onBackPressedDispatcher.addCallback(object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (isFromSplash) {
                    startActivity(Intent(this@LanguageActivity, MainActivity::class.java))
                    finish()
                } else {
                    showInterstitialSettings {
                        finish()
                    }
                }
            }
        })
    }

    override fun networkStateChanged(state: NetworkChangeReceiver.NetworkState?) {
        super.networkStateChanged(state)
        if (state == NetworkChangeReceiver.NetworkState.CONNECTED && !AdsUtility.config.stopAllAd) {
            languageAd()
            if (intent != null && isFromSplash) {
                if (AdsUtility.config.languageScreenShowFirstDoneInterstitial)
                    AdsUtility.loadAdMobInterstitialLanguage(this);
            } else {
                AdsUtility.loadAdMobInterstitialSettings(this);
            }
        } else {
            binding.llAdContainer.visibility = View.GONE;
        }
    }

    override fun onResume() {
        super.onResume()
        AppOpenManager.submitSettingsActivityName(this)
    }


}