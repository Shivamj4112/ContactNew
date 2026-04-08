package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import android.preference.PreferenceManager
import androidx.lifecycle.ProcessLifecycleOwner
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.AppLifecycleObserver
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.localhelper.LocaleHelper
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.localhelper.LocaleHelperApplicationDelegate
import dagger.hilt.android.HiltAndroidApp
import plugin.adsdk.service.BaseApp

@HiltAndroidApp
class ContactApp : BaseApp(), AppLifecycleObserver.AppLifecycleCallback {
    override fun onCreate() {
        super.onCreate()
        app = this

        val appLifecycleObserver = AppLifecycleObserver(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(appLifecycleObserver)

        val pref = PreferenceManager.getDefaultSharedPreferences(
            applicationContext
        )
    }

    companion object {
        var isAppBackgrounded = -1

        lateinit var app: ContactApp

        fun getAppClass(): ContactApp {
            return app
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

    override fun onAppForegrounded() {
        isAppBackgrounded = 1
    }

    override fun onAppBackgrounded() {
        isAppBackgrounded = 0
    }

    override fun onAppDestroy() {
        isAppBackgrounded = -1
    }
}