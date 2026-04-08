package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.activity

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ContentResolver
import android.content.Intent
import android.graphics.Rect
import android.os.Build
import android.provider.CallLog
import android.view.View
import android.view.ViewTreeObserver
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.adapter.ViewPagerAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.interfaces.EditEndCallTouchListener
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.CallContact
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.RecentEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.obeserver.CallLogObserver
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivityCallEndBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.CallManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity.MainActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.ContactViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CALL_CONTACT
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CALL_DURATION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.FRAGMENT_POS
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.LOG_PERMISSION_GRANTED
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getFormattedDuration
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.startCallIntent
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import plugin.adsdk.extras.BaseLauncherActivity
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager
import plugin.adsdk.service.BaseApp
import plugin.adsdk.service.api.ListModel

@AndroidEntryPoint
class ActivityCallEnd : BaseBindActivity<ActivityCallEndBinding>(), EditEndCallTouchListener {
    private val contactViewModel: ContactViewModel by viewModels()
    private val callLogObserver by lazy { CallLogObserver(contactViewModel) }
    private var callContact: CallContact? = null
    private var callDuration: Int = 0
    private lateinit var mActivity: Activity

    companion object {
        var instance: ActivityCallEnd? = null
    }

    override fun getViewBinding(): ActivityCallEndBinding =
        ActivityCallEndBinding.inflate(layoutInflater)

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        CallManager.firstCall = null
        instance = this
        callContact = null
        val number = intent.getStringExtra(CALL_CONTACT)
        callDuration = intent.getIntExtra(CALL_DURATION, 0)
        callContact = Gson().fromJson(number, CallContact::class.java)
        handleIntent()
    }

    override fun initData() {
        (application as BaseApp).initializeAds {
            BaseLauncherActivity.fetch(
                this, ListModel()
            ) {
                BaseLauncherActivity.fetchFromPref(
                    this,
                    ListModel()
                )
            }
        }
        if (AdsUtility.config.callEndAdsShow != 0) {
            if (AdsUtility.isNetworkConnected(this))
                callEndAd()
            else
                binding.llAdContainer.visibility = View.GONE
        } else {
            binding.llAdContainer.visibility = View.GONE
        }
        instance = this
        AppOpenManager.blockAppOpen(this)
        CallManager.firstCall = null
        callContact = null
        mActivity = this
        val number = intent.getStringExtra(CALL_CONTACT)
        callDuration = intent.getIntExtra(CALL_DURATION, 0)
        callContact = Gson().fromJson(number, CallContact::class.java)
        handleIntent()
    }


    override fun onResume() {
        if (AdsUtility.config.callEndHideBottomNavigation) {
            hideNavBarOnly()
        } else {
            showNavBarOnly()
        }
        AppOpenManager.blockAppOpen(this)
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
        super.onResume()
    }

    private fun handleIntent() {
        observeData()
        init()
    }

    fun init() {
        binding.vpCallEnds.adapter = ViewPagerAdapter(this, callContact?.number ?: "")
        binding.tvCallStatus.isSelected = true
        binding.tvDurationLbl.isSelected = true

        clickListeners()
    }

    private fun observeData() {
        callContact?.let {
            if (it.name == resources.getString(R.string.conference)) {
                binding.tvName.text = getString(R.string.conference)
            } else {
                binding.tvName.text =
                    it.name.ifEmpty { it.number.ifEmpty { getString(R.string.unknown_caller) } }
            }
            updateCallLogFlow()
        }
    }

    private fun updateCallLogFlow() {
        lifecycleScope.launch {
            contactViewModel.getCallEndHistory.collectLatest {
                if (it.isNotEmpty()) {
                    updateAdapterData(it[0])
                }

            }
        }
        lifecycleScope.launch {
            contactViewModel.getContactDetailByNumber1(callContact?.number ?: "")
                .collectLatest { contactModel ->
                    if (contactModel?.contact?.photoUri?.isNotEmpty() == true) {
                        Glide.with(this@ActivityCallEnd)
                            .load(contactModel.contact.photoUri)
                            .into(binding.imgProfile)
                    }
                }
        }
    }

    private fun updateAdapterData(recentItem: RecentEntity) {
        binding.tvDuration.text =
            if (recentItem.callDuration.toInt() > 0)
                String.format(
                    recentItem.callDuration.toInt().getFormattedDuration()
                ) else "00:00"
        binding.tvTime.text = recentItem.getTimeValue()
        binding.tvCallStatus.text = when (recentItem.callType) {
            CallLog.Calls.OUTGOING_TYPE -> getString(R.string.outgoing_calls)
            CallLog.Calls.MISSED_TYPE -> getString(R.string.missed_calls)
            else -> getString(R.string.incoming_calls)
        }
    }

    private fun clickListeners() {
        binding.imgRecentList.isSelected = true
        binding.vpCallEnds.registerOnPageChangeCallback(object :
            ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                when (position) {
                    0 -> {
                        changeDefaultTint()
                        binding.viewMessage.visibility = View.INVISIBLE
                        binding.viewMore.visibility = View.INVISIBLE
                        binding.viewRecentList.visibility = View.VISIBLE
                        binding.viewReminder.visibility = View.INVISIBLE
                        binding.imgRecentList.isSelected = true
                    }

                    1 -> {
                        changeDefaultTint()
                        binding.viewMessage.visibility = View.VISIBLE
                        binding.viewMore.visibility = View.INVISIBLE
                        binding.viewRecentList.visibility = View.INVISIBLE
                        binding.viewReminder.visibility = View.INVISIBLE
                        binding.imgMessagesCallEnd.isSelected = true
                    }

                    2 -> {
                        changeDefaultTint()
                        binding.viewMessage.visibility = View.INVISIBLE
                        binding.viewMore.visibility = View.INVISIBLE
                        binding.viewRecentList.visibility = View.INVISIBLE
                        binding.viewReminder.visibility = View.VISIBLE
                        binding.imgReminder.isSelected = true
                    }

                    3 -> {
                        changeDefaultTint()
                        binding.viewMessage.visibility = View.INVISIBLE
                        binding.viewMore.visibility = View.VISIBLE
                        binding.viewRecentList.visibility = View.INVISIBLE
                        binding.viewReminder.visibility = View.INVISIBLE
                        binding.imgMoreCallEnd.isSelected = true
                    }
                }
            }
        })

        binding.imgRecentList.setOnClickListener {
            binding.vpCallEnds.setCurrentItem(0, true)
            EventBus.getDefault().post("hideCallKeypad")
        }
        binding.imgMessages.setOnClickListener {
            binding.vpCallEnds.setCurrentItem(1, true)
            EventBus.getDefault().post("hideCallKeypad")
        }
        binding.imgReminder.setOnClickListener {
            binding.vpCallEnds.setCurrentItem(2, true)
            EventBus.getDefault().post("hideCallKeypad")
        }
        binding.imgMore.setOnClickListener {
            binding.vpCallEnds.setCurrentItem(3, true)
            EventBus.getDefault().post("hideCallKeypad")
        }

        binding.appIcon.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra(FRAGMENT_POS, 1)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }

        binding.imgCall.setOnClickListener {
            makePhoneCall(callContact?.number ?: "")
        }
    }

    private fun changeDefaultTint() {
        binding.imgRecentList.isSelected = false
        binding.imgMessagesCallEnd.isSelected = false
        binding.imgReminder.isSelected = false
        binding.imgMoreCallEnd.isSelected = false
    }

    private fun makePhoneCall(phoneNumber: String) {
        try {
            SharedPref.lastNumber = phoneNumber
            startCallIntent(phoneNumber)
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    @SuppressLint("MissingSuperCall")
    override fun onBackPressed() {
        finishAndRemoveTask()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            val rootView = window.decorView.rootView

            rootView.viewTreeObserver.addOnGlobalLayoutListener(object :
                ViewTreeObserver.OnGlobalLayoutListener {
                private var isKeyboardVisible = false

                override fun onGlobalLayout() {
                    val rect = Rect()
                    rootView.getWindowVisibleDisplayFrame(rect)

                    val screenHeight = rootView.height
                    val keyboardHeight = screenHeight - rect.bottom

                    val isNowVisible = keyboardHeight > screenHeight * 0.15

                    if (isNowVisible != isKeyboardVisible) {
                        isKeyboardVisible = isNowVisible

                        if (isKeyboardVisible) {
                            binding.adContainer.visibility = View.GONE
                        } else {
                            callEndAd()
                        }
                    }
                }
            })
        }
    }


    override fun callBackOnTouch(isShow: Boolean) {
        if (binding.adContainer.visibility == View.VISIBLE) {
            binding.adContainer.visibility = View.GONE
        }
    }
}