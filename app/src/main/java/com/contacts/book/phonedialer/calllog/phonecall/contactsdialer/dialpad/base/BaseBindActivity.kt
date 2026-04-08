package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.Bundle
import androidx.viewbinding.ViewBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.localhelper.LocaleHelper
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.localhelper.LocaleHelperActivityDelegate
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.localhelper.LocaleHelperActivityDelegateImpl

import plugin.adsdk.service.BaseActivity
import java.util.Locale

abstract class BaseBindActivity<B : ViewBinding> : BaseActivity() {
    lateinit var binding: B

    abstract fun getViewBinding(): B

    private val localeDelegate: LocaleHelperActivityDelegate = LocaleHelperActivityDelegateImpl()

    abstract fun initData()

    override fun onCreate(savedInstanceState: Bundle?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            window.navigationBarColor = getColor(R.color.mainBackground)
        }
        super.onCreate(savedInstanceState)
        localeDelegate.onCreate(this)
        binding = getViewBinding()
        setContentView(binding.root)
        initData()
    }

    override fun getDelegate() = localeDelegate.getAppCompatDelegate(super.getDelegate())

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(localeDelegate.attachBaseContext(newBase))
    }

    override fun onResume() {
        super.onResume()
        if (localeDelegate != null) localeDelegate.onResumed(this)
    }

    override fun onPause() {
        super.onPause()
        localeDelegate.onPaused()
    }

    override fun createConfigurationContext(overrideConfiguration: Configuration): Context {
        val context = super.createConfigurationContext(overrideConfiguration)
        return LocaleHelper.onAttach(context)
    }

    override fun getApplicationContext(): Context =
        localeDelegate.getApplicationContext(super.getApplicationContext())

    open fun updateLocale(locale: Locale) {
        localeDelegate.setLocale(this, locale)
    }

    open fun getStatusBarHeight1(): Int {
        val height: Int
        val myResources: Resources = resources
        val idStatusBarHeight: Int =
            myResources.getIdentifier("status_bar_height", "dimen", "android")
        height = if (idStatusBarHeight > 0) {
            resources.getDimensionPixelSize(idStatusBarHeight)
        } else {
            25
        }
        return height
    }
}