package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.CallLog
import android.provider.ContactsContract
import android.view.ViewGroup
import androidx.activity.viewModels
import androidx.core.content.res.ResourcesCompat
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.database.ContactDatabase
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.obeserver.CallLogObserver
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.obeserver.ContactsObserver
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivityMainBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.CallNotificationManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.subscription.SubscriptionActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.MainViewPagerAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.ContactViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_SEARCH_OFF
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.FRAGMENT_POS
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.LOG_PERMISSION_GRANTED
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.RECENT_SEARCH_OFF
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager

@AndroidEntryPoint
class
MainActivity : BaseBindActivity<ActivityMainBinding>() {

    private val contactViewModel: ContactViewModel by viewModels()
    private val contactsObserver by lazy { ContactsObserver(contactViewModel) }
    private val callLogObserver by lazy { CallLogObserver(contactViewModel) }

    private val adapter: MainViewPagerAdapter by lazy {
        MainViewPagerAdapter(supportFragmentManager, lifecycle)
    }

    override fun getViewBinding() = ActivityMainBinding.inflate(layoutInflater)

    override fun initData() {

        setupViewPager()
        if (intent.action == Intent.ACTION_CALL || intent.action == Intent.ACTION_DIAL) {
            val uri: Uri? = intent.data
            val phoneNumber = uri?.schemeSpecificPart
            if (phoneNumber != null) {
                binding.viewPager.currentItem = 0
                updateView(0, 1)
            } else {
                val appFragPos =
                    if (contactViewModel.myPos == -1) if (SharedPref.showKeyboardView) 0 else SharedPref.showLastView else contactViewModel.myPos
                updateView(appFragPos, 2)
            }
        } else {
            val appFragPos =
                if (contactViewModel.myPos == -1) if (SharedPref.showKeyboardView) 0 else SharedPref.showLastView else contactViewModel.myPos
            val fragPos = intent.getIntExtra(FRAGMENT_POS, -1)
            updateView(if (fragPos == -1) appFragPos else fragPos, 3)
        }
        initClick()
    }

    private fun setupViewPager() {
        binding.viewPager.adapter = adapter
        binding.viewPager.isUserInputEnabled = false
        binding.viewPager.offscreenPageLimit = 1
    }

    private fun initClick() {

        binding.txtRecent.setOnClickListener {
            updateView(0, 4)
        }
        binding.txtContacts.setOnClickListener {
            updateView(1, 5)
        }

        binding.ivPremium.setOnClickListener {
            Intent(this, SubscriptionActivity::class.java).apply { startActivity(this) }
        }

        binding.ivSetting.setOnClickListener {
            Intent(this, SettingActivity::class.java).apply { startActivity(this) }
        }
    }

    private fun updateView(position: Int, from: Int) {
        EventBus.getDefault().post("HideKeyboard")
        contactViewModel.myPos = position
        SharedPref.showLastView = position
        binding.viewPager.setCurrentItem(position, false)
        binding.txtRecent.isSelected = false
        binding.txtContacts.isSelected = false

        when (position) {
            0 -> {
                binding.txtRecent.isSelected = true
                CallNotificationManager(
                    this,
                    ContactDatabase.getDatabase(this).contactDao()
                ).cancelMissedNotification()
            }

            1 -> {
                binding.txtContacts.isSelected = true
            }
        }
    }

    private fun registerObserver() {
        if (hasPermissions(*CONTACT_PERMISSION)) {
            contentResolver.registerContentObserver(
                ContactsContract.Contacts.CONTENT_URI, true, contactsObserver
            )
            CoroutineScope(Dispatchers.IO).launch {
                contactsObserver.onChange(true, null)
            }
        }
        if (hasPermissions(*LOG_PERMISSION_GRANTED)) {
            contentResolver.registerContentObserver(
                CallLog.Calls.CONTENT_URI, true, callLogObserver
            )
            CoroutineScope(Dispatchers.IO).launch {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    callLogObserver.onChange(true, null, ContentResolver.NOTIFY_UPDATE)
                } else {
                    callLogObserver.onChange(true)
                }
            }
        }
    }


    override fun onResume() {
        AppOpenManager.submitMainActivityName(this)
        registerObserver()
        if (binding.viewPager.currentItem == 0) {
            SharedPref.missedCount = 0
            CallNotificationManager(
                this,
                ContactDatabase.getDatabase(this).contactDao()
            ).cancelMissedNotification()
        }
        super.onResume()

        showNavBarOnly()
    }

    override fun onBackPressed() {
        if (contactViewModel.searchModeOn) {
            EventBus.getDefault().post(CONTACT_SEARCH_OFF)
            EventBus.getDefault().post(RECENT_SEARCH_OFF)
            return
        }

        super.onBackPressed()

        if (CallingActivity.instance != null) {
            startActivity(CallingActivity.getStartIntent(this))
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }

    override fun networkStateChanged(state: NetworkChangeReceiver.NetworkState?) {
        super.networkStateChanged(state)
        if (state == NetworkChangeReceiver.NetworkState.CONNECTED && !AdsUtility.config.stopAllAd) {
            mainAd(findViewById(R.id.ad_container)!!, AdsUtility.config.mainScreenShowBottomBanner, false, binding.root.findViewById(R.id.ad_container))
            if (!AdsUtility.config.mainScreenShowBottomBanner) {
                binding.divider.gone()
            }
        } else {
            binding.llAdContainer.gone()
        }
    }
}