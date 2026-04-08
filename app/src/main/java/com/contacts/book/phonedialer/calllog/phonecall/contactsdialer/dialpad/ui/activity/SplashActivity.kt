package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivitySplashBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.localhelper.LocaleHelper
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.localhelper.LocaleHelperApplicationDelegate
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.IS_SPLASH
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.visible
import dagger.hilt.android.AndroidEntryPoint
import plugin.adsdk.extras.BaseLauncherActivity
import plugin.adsdk.service.AdsUtility

@AndroidEntryPoint
class SplashActivity : BaseLauncherActivity(R.layout.activity_splash) {
    private val binding: ActivitySplashBinding by lazy {
        ActivitySplashBinding.inflate(
            layoutInflater
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT != Build.VERSION_CODES.O) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
        }
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        hideNavBarOnly()
        if (AdsUtility.isNetworkConnected(this)) {
            binding.progressBar.visible()
        } else {
            binding.progressBar.gone()
        }
    }

    override fun destinationIntent(): Intent {
        return if (!SharedPref.languageShown) {
            Intent(this, LanguageActivity::class.java).putExtra(IS_SPLASH, true)
        } else {
            Intent(this, MainActivity::class.java)
        }
    }

    private val localeAppDelegate = LocaleHelperApplicationDelegate()

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(localeAppDelegate.attachBaseContext(base))
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        localeAppDelegate.onConfigurationChanged(this)
    }

    override fun getApplicationContext(): Context =
        LocaleHelper.onAttach(super.getApplicationContext())
}