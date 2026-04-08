package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.obeserver

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent

class AppLifecycleObserver(private val callback: AppLifecycleCallback) : LifecycleObserver {

    interface AppLifecycleCallback {
        fun onAppForegrounded()
        fun onAppBackgrounded()
        fun onAppDestroy()
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_START)
    fun onEnterForeground() {
        callback.onAppForegrounded()
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_STOP)
    fun onEnterBackground() {
        callback.onAppBackgrounded()
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    fun onEnterDestroy() {
        callback.onAppDestroy()
    }
}