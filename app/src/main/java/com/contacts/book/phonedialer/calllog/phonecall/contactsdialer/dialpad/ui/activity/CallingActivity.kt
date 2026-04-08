package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.telecom.Call
import android.telecom.CallAudioState
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.activity.ActivityCallEnd
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.database.ContactDatabase
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.CallContact
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.QuickResponseModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed.PhoneState
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivityCallingBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.BottomsheetDialogCallAcceptBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.BottomsheetRejectMsgBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.BluetoothStateReceiver
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.CallService
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.AudioRoute
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.CallManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.CallManager.Companion.getConferenceCalls
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.CallManagerListener
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.CallNotificationManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.contactHelper
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.getCallContact
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.getCallDuration
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.getStateCompat
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.hasCapability
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.isConference
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.ConferenceCallsAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.QuickResponseAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.CallBgViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.QuickResponseViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.FRAGMENT_POS
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.audioManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.addCharacter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.beVisibleIf
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getFormattedDuration
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isNightMode
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isOreoMr1Plus
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.remindMeInMinutes
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.visible
import com.google.android.material.bottomsheet.BottomSheetDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import plugin.adsdk.service.AppOpenManager

@AndroidEntryPoint
class CallingActivity : BaseBindActivity<ActivityCallingBinding>() {

    private val callBgViewModel: CallBgViewModel by viewModels()
    private val quickMessageViewModel: QuickResponseViewModel by viewModels()
    private var messageList: List<QuickResponseModel> = mutableListOf()

    private var proximityWakeLock: PowerManager.WakeLock? = null
    private var screenOnWakeLock: PowerManager.WakeLock? = null
    private var callContact: CallContact? = null
    private var callDuration = 0
    private val callDurationHandler = Handler(Looper.getMainLooper())

    private var isCallEnded = false
    private var showHoldedNumber = false
    private lateinit var callDialog: BottomSheetDialog
    private lateinit var msgDialog: BottomSheetDialog

    private var incomingCall: Call? = null

    var adapter: ConferenceCallsAdapter? = null
    private lateinit var blueToothForResult: ActivityResultLauncher<Intent>
    private lateinit var bluetoothReceiver: BluetoothStateReceiver
    private var currentVideoFile = ""

    override fun getViewBinding() = ActivityCallingBinding.inflate(layoutInflater)

    override fun onCreate(savedInstanceState: Bundle?) {
        AppOpenManager.blockAppOpen(this)
        val decorView = window.decorView
        var newUiOptions = decorView.systemUiVisibility
        newUiOptions = newUiOptions or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        newUiOptions = newUiOptions or View.SYSTEM_UI_FLAG_IMMERSIVE
        newUiOptions = newUiOptions or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        decorView.systemUiVisibility = newUiOptions
        window.statusBarColor = Window.DECOR_CAPTION_SHADE_AUTO
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            window.navigationBarColor = getColor(R.color.mainBackground)
        }
        super.onCreate(savedInstanceState)
        instance = this
        CallNotificationManager(
            this, ContactDatabase.getDatabase(this).contactDao()
        ).setupNotification(true)
        try {
            ActivityCallEnd.instance?.finish()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        blueToothForResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                updateBluetooth()
            }

        bluetoothReceiver = BluetoothStateReceiver {
            if (!it) {
                setActionBlueToothButtonEnabled(
                    binding.bluetoothImg, binding.bluetoothTxt, false
                )
                binding.bluetoothView.isSelected = false
            } else {
                updateBluetooth()
            }
        }

        val filter = IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED)
        registerReceiver(bluetoothReceiver, filter)
    }

    companion object {
        var instance: CallingActivity? = null
        fun getStartIntent(context: Context): Intent {
            val openAppIntent = Intent(context, CallingActivity::class.java)
            openAppIntent.flags =
                Intent.FLAG_ACTIVITY_BROUGHT_TO_FRONT or
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            return openAppIntent
        }
    }


    override fun initData() {
        binding.mainView.setPadding(0, getStatusBarHeight1(), 0, 0)

        audioManager.mode = AudioManager.MODE_IN_CALL
        addLockScreenFlags()
        setupView()
        setupButton()
        CallManager.addListener(callCallback)
        updateCallContactInfo(CallManager.getPrimaryCall())
        updateCallBG(CallManager.getPrimaryCall())
    }

    private fun setupButton() {
        val buttonType = SharedPref.buttonType

        when (buttonType) {
            1 -> {
                binding.clButtonContainer.visibility = View.VISIBLE
                binding.doubleButtonConstraint.visibility = View.VISIBLE
                binding.singleButtonConstraint.visibility = View.GONE
                binding.txtAccept.visibility = View.GONE
                binding.txtDeclineThree.visibility = View.GONE
                if (SharedPref.reverseButtonType) {
                    binding.doubleButtonConstraint.scaleX = -1f
                    binding.incomingAcceptCall.scaleX = -1f
                }
            }

            2 -> {
                binding.clButtonContainer.visibility = View.VISIBLE
                binding.doubleButtonConstraint.visibility = View.GONE
                binding.singleButtonConstraint.visibility = View.VISIBLE
                binding.txtAccept.visibility = View.GONE
                binding.txtDeclineThree.visibility = View.GONE
            }

            3 -> {
                binding.clButtonContainer.visibility = View.VISIBLE
                binding.doubleButtonConstraint.visibility = View.VISIBLE
                binding.singleButtonConstraint.visibility = View.GONE
                binding.txtAccept.visibility = View.VISIBLE
                binding.txtDeclineThree.visibility = View.VISIBLE
                if (SharedPref.reverseButtonType) {
                    binding.doubleButtonConstraint.scaleX = -1f
                    binding.incomingAcceptCall.scaleX = -1f
                    binding.txtAccept.scaleX = -1f
                    binding.txtDeclineThree.scaleX = -1f
                }
            }
        }
    }

    private fun setupView() {
        setupClick()
        setupKeypadClick()
        setupScope()
    }

    private fun updateCallBG(call: Call?) {
        if (!call.isConference()) {
            getCallContact(
                applicationContext,
                call, ContactDatabase.getDatabase(this).contactDao()
            ) { contact ->
                lifecycleScope.launch {
                    callBgViewModel.getCallerBG(contact.rawId).collectLatest {
                        it?.let {
                            if (!isFinishing && !isDestroyed) {
                                if (it.callBgFromType == 0) {
                                    binding.callBg.visible()
                                    val drawableResId =
                                        resources.getIdentifier(
                                            it.callBgFromDrawable,
                                            "drawable",
                                            packageName
                                        )
                                    val drawable =
                                        ContextCompat.getDrawable(
                                            this@CallingActivity,
                                            drawableResId
                                        )
                                    if (!isFinishing && !isDestroyed) {
                                        Glide.with(this@CallingActivity).load(drawable)
                                            .placeholder(drawable).error(R.drawable.bg8)
                                            .into(binding.callBg)
                                    }
                                } else {
                                    binding.callBg.visible()
                                    if (!isFinishing && !isDestroyed) {
                                        Glide.with(this@CallingActivity).load(it.callBgFromGallery)
                                            .error(R.drawable.bg8)
                                            .override(480, 800).into(binding.callBg)
//                                        if (!isDarkBg()) {
//                                            updateTextColor()
//                                        }
                                    }
                                }
                            }
                        } ?: run {
                            setupBg()
                        }
                    }
                }
            }
        } else {
            setupBg()
        }
    }

    private fun setupScope() {
        lifecycleScope.launch {
            quickMessageViewModel.allQuickMessage.collectLatest {
                messageList = it
            }
        }
    }

    private fun setupBg() {
        if (CallManager.getPhoneState() == PhoneState.NoCall) {
            finishAndRemoveTask()
            return
        }
        try {
            if (isFinishing || isDestroyed) return
            if (SharedPref.callBgFromType == 0) {
                binding.outgoingBtnView.setBackgroundResource(R.drawable.call_keypad_bg)
                binding.callBg.visible()
                val drawableResId =
                    resources.getIdentifier(SharedPref.callBgFromDrawable, "drawable", packageName)
                val drawable = ContextCompat.getDrawable(this, drawableResId)
                if (!isFinishing && !isDestroyed) {
                    Glide.with(this).load(drawable).placeholder(drawable)
                        .error(R.drawable.bg8)
                        .into(binding.callBg)
                }
            } else if (SharedPref.callBgFromType == 1) {
                binding.outgoingBtnView.setBackgroundResource(R.drawable.call_keypad_bg)
                binding.callBg.visible()
                if (!isFinishing && !isDestroyed) {
                    Glide.with(this).load(SharedPref.callBgFromGallery).error(R.drawable.bg8)
                        .override(480, 800).into(binding.callBg)
//                    if (!isDarkBg()) {
//                        updateTextColor()
//                    }
                }
            } else {
                binding.callBg.visible()
                binding.callBg.setBackgroundColor(resources.getColor(R.color.default_call_color))
                if (!isNightMode()) {
                    binding.outgoingBtnView.setBackgroundResource(R.drawable.call_keypad_bg1)
                    binding.addCallImg.setBackgroundResource(R.drawable.call_btn_round_bg1)
                    binding.bluetoothImg.setBackgroundResource(R.drawable.call_btn_round_bg1)
                    binding.holdImg.setBackgroundResource(R.drawable.call_btn_round_bg1)
                    binding.speakerImg.setBackgroundResource(R.drawable.call_btn_round_bg1)
                    binding.muteImg.setBackgroundResource(R.drawable.call_btn_round_bg1)
                    binding.keypadImg.setBackgroundResource(R.drawable.call_btn_round_bg1)
                    binding.int1.setTextColor(resources.getColor(R.color.black))
                    binding.int2.setTextColor(resources.getColor(R.color.black))
                    binding.int3.setTextColor(resources.getColor(R.color.black))
                    binding.int4.setTextColor(resources.getColor(R.color.black))
                    binding.int5.setTextColor(resources.getColor(R.color.black))
                    binding.int6.setTextColor(resources.getColor(R.color.black))
                    binding.int7.setTextColor(resources.getColor(R.color.black))
                    binding.int8.setTextColor(resources.getColor(R.color.black))
                    binding.int9.setTextColor(resources.getColor(R.color.black))
                    binding.int10.setTextColor(resources.getColor(R.color.black))
                    binding.int11.setTextColor(resources.getColor(R.color.black))
                    binding.int12.setTextColor(resources.getColor(R.color.black))
                    updateTextColor()
                } else {
                    binding.outgoingBtnView.setBackgroundResource(R.drawable.call_keypad_bg)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun setupIncomingView(
        name: String,
        number: String,
        mostRecentTime: String,
        photoUri: String,
    ) {
        if (SharedPref.profilePicSize == 0 || photoUri.isEmpty()) {
            binding.incomingSmallView.gone()
            binding.incomingBigView.visible()
        } else {
            binding.incomingBigView.gone()
            binding.incomingSmallView.visible()
        }

        if (SharedPref.showContactNo) {
            if (name.isEmpty()) {
                binding.incomingSmallFontTitle.gone()
                binding.incomingSmallTitle.gone()
                binding.incomingBigTitle.text =
                    String.format(getString(R.string.number_format), number)
                binding.incomingSmallBigTitle.text =
                    String.format(getString(R.string.number_format), number)
            } else {
                binding.incomingSmallFontTitle.visible()
                binding.incomingSmallTitle.visible()
                binding.incomingBigTitle.text = name
                binding.incomingSmallBigTitle.text = name
                binding.incomingSmallFontTitle.text =
                    String.format(getString(R.string.number_format), number)
                binding.incomingSmallTitle.text =
                    String.format(getString(R.string.number_format), number)
            }
        } else {
            binding.incomingSmallFontTitle.gone()
            binding.incomingSmallTitle.gone()
            if (name.isEmpty()) {
                binding.incomingBigTitle.text =
                    String.format(getString(R.string.number_format), number)
                binding.incomingSmallBigTitle.text =
                    String.format(getString(R.string.number_format), number)
            } else {
                binding.incomingBigTitle.text = name
                binding.incomingSmallBigTitle.text = name
            }
        }

        if (SharedPref.showExtraDetail) {
            if (mostRecentTime.isEmpty()) {
                binding.incomingExtraView.gone()
            } else {
                binding.incomingExtraView.visible()
                binding.lastCallTime.text =
                    String.format(getString(R.string.lastCallTime), mostRecentTime)
            }
        } else {
            binding.incomingExtraView.gone()
        }
    }

    private fun updateOutGoingView() {
        val phoneState = CallManager.getPhoneState()
        if (phoneState is PhoneState.SingleCall) {
            if (!binding.controlsKeypad.isVisible) {
                var photoUri = ""
                callContact?.let {
                    photoUri = it.photoUri
                }
                if (SharedPref.profilePicSize == 0 || photoUri.isEmpty()) {
                    binding.outgoingSmallView.gone()
                    binding.outgoingBigView.visible()
                } else {
                    binding.outgoingBigView.gone()
                    binding.outgoingSmallView.visible()
                }
                updateConferenceView(phoneState.call)
            }
        } else if (phoneState is PhoneState.TwoCalls) {
            updateCallState(phoneState.active)
            updateCallOnHoldState(phoneState.onHold)
            updateTwoCallWithConference(phoneState.active)
        }
    }

    private fun updateTwoCallWithConference(active: Call) {
        if (active.hasCapability(Call.Details.CAPABILITY_MANAGE_CONFERENCE)) {
            binding.upArrowForTwoCall.visible()
            if (!isFinishing && !isDestroyed) {
                Glide.with(this).load(R.drawable.ic_call_conferencr_icon)
                    .into(binding.ivIncomingSmallCallProfile)
            }
            binding.runningCallBigTxt.text = getString(R.string.conference)
        } else {
            binding.upArrowForTwoCall.gone()
            binding.conferenceListWithTwoCall.gone()
            binding.holdCallView.visible()
        }
    }

    private fun setupOutgoingView(
        name: String, number: String, photoUri: String,
    ) {
        updateOutGoingView()
        if (SharedPref.showContactNo) {
            if (name.isEmpty()) {
                binding.outgoingSmallFontTitle.gone()
                binding.outgoingSmallTitle.gone()
                binding.outgoingBigTitle.text =
                    String.format(getString(R.string.number_format), number)
                binding.outgoingSmallBigTitle.text =
                    String.format(getString(R.string.number_format), number)
            } else {
                binding.outgoingSmallFontTitle.visible()
                binding.outgoingSmallTitle.visible()
                binding.outgoingBigTitle.text = name
                binding.outgoingSmallBigTitle.text = name
                binding.outgoingSmallFontTitle.text =
                    String.format(getString(R.string.number_format), number)
                binding.outgoingSmallTitle.text =
                    String.format(getString(R.string.number_format), number)
            }
        } else {
            binding.outgoingSmallFontTitle.gone()
            binding.outgoingSmallTitle.gone()
            if (name.isEmpty()) {
                binding.outgoingBigTitle.text =
                    String.format(getString(R.string.number_format), number)
                binding.outgoingSmallBigTitle.text =
                    String.format(getString(R.string.number_format), number)
            } else {
                binding.outgoingBigTitle.text = name
                binding.outgoingSmallBigTitle.text = name
            }
        }

        if (photoUri.isEmpty()) {
            binding.outgoingSmallCallProfile.gone()
            binding.outgoingCallProfile.gone()
        } else {
            binding.outgoingSmallCallProfile.visible()
            binding.outgoingCallProfile.visible()
            if (!isFinishing && !isDestroyed) {
                Glide.with(this).load(photoUri).into(binding.ivOutgoingSmallCallProfile)
                Glide.with(this).load(photoUri).into(binding.ivOutgoingCallProfile)
            }
        }
    }

    private fun setupClick() {
        binding.keypadView.setOnClickListener {
            binding.keypadView.isSelected = !binding.keypadView.isSelected
            binding.keypadImg.isSelected = binding.keypadView.isSelected
            if (binding.keypadView.isSelected) {
                binding.twoCallView.gone()
                binding.conferenceView.gone()
                binding.keypadEdit.visible()
                binding.keypadTxt.text = getString(R.string.hide)
                binding.controlsFirstBtns.gone()
                binding.outgoingSmallView.gone()
                binding.outgoingBigView.gone()
                binding.controlsKeypad.visible()
            } else {
                binding.keypadTxt.text = getString(R.string.keypad)
                binding.keypadEdit.gone()
                binding.controlsFirstBtns.visible()
                binding.controlsKeypad.gone()
                updateOutGoingView()
            }
        }
        binding.outgoingCallEnd.setOnClickListener {
            CallService.isCallCutByMe = true
            val phoneState = CallManager.getPhoneState()
            if (phoneState is PhoneState.SingleCall) {
                endCall()
            } else if (phoneState is PhoneState.TwoCalls) {
                if (showHoldedNumber) {
                    phoneState.onHold.disconnect()
                } else {
                    endCall()
                }
            }
        }

        binding.swipeCall.setOnActiveListener {
            acceptCallButton()
        }
        binding.endCall.setOnClickListener {
            declineCallButton()
        }
        binding.speakerView.setOnClickListener {
            changeCallAudioRoute()
        }
        binding.holdView.setOnClickListener {
            toggleHold()
        }
        binding.muteView.setOnClickListener {
            toggleMicrophone()
        }
        binding.bluetoothView.setOnClickListener {
            if (CallManager.getSupportedAudioRoutes().contains(AudioRoute.BLUETOOTH)) {
                CallManager.getCallAudioRoute()?.let {
                    if (it.route == CallAudioState.ROUTE_BLUETOOTH) {
                        CallManager.setAudioRoute(CallAudioState.ROUTE_WIRED_OR_EARPIECE)
                        binding.bluetoothView.isSelected = false
                    } else {
                        CallManager.setAudioRoute(CallAudioState.ROUTE_BLUETOOTH)
                        binding.bluetoothView.isSelected = true
                        binding.speakerImg.isSelected = false
                    }
                }
            } else {
                try {
                    val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
                    blueToothForResult.launch(intent)
                } catch (e: SecurityException) {
                    val fallbackIntent = Intent(Settings.ACTION_WIRELESS_SETTINGS)
                    blueToothForResult.launch(fallbackIntent)
                } catch (e2: Exception) {
                    val settingsIntent = Intent(Settings.ACTION_SETTINGS)
                    blueToothForResult.launch(settingsIntent)
                }
            }
        }
        binding.sendMsgView.setOnClickListener {
            openMessageBottomSheet()
        }
        binding.swapView.setOnClickListener {
            CallManager.swap()
        }
        binding.mergeView.setOnClickListener {
            CallManager.merge()
        }
        binding.upArrow.setOnClickListener {
            binding.upArrow.isSelected = !binding.upArrow.isSelected
            if (binding.conferenceList.isVisible) {
                binding.conferenceList.gone()
            } else {
                binding.conferenceList.visible()
            }
        }
        binding.upArrowForTwoCall.setOnClickListener {
            binding.upArrowForTwoCall.isSelected = !binding.upArrowForTwoCall.isSelected
            if (binding.conferenceListWithTwoCall.isVisible) {
                binding.conferenceListWithTwoCall.gone()
                binding.holdCallView.visible()
            } else {
                binding.conferenceListWithTwoCall.visible()
                binding.holdCallView.gone()
            }
        }

        binding.incomingAcceptCall.setOnClickListener {
            acceptCallButton()
        }

        binding.incomingEndCall.setOnClickListener {
            declineCallButton()
        }


        updateBluetooth()
    }

    private fun acceptCallButton() {
        val calls = CallManager.calls

        val isCallRinging = calls.any { it.getStateCompat() == Call.STATE_RINGING }
        val isCallOnHold = calls.any { it.getStateCompat() == Call.STATE_HOLDING }
        val isCallRunning = calls.any { it.getStateCompat() == Call.STATE_ACTIVE }

        if (isCallRinging && isCallOnHold && isCallRunning && (calls.size - getConferenceCalls().size) > 2) {
            initCallDialog()
        } else {
            acceptCall()
        }
    }

    private fun declineCallButton() {
        CallService.isCallCutByMe = true
        endCall()
    }

    private fun initCallDialog() {
        callDialog = BottomSheetDialog(this, R.style.BottomSheetDialog)
        val callBinding = BottomsheetDialogCallAcceptBinding.inflate(layoutInflater)
        callDialog.setContentView(callBinding.root)
        callDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        callDialog.setCancelable(true)

        val calls = CallManager.calls
        val finalCalls = calls.filter { it.getStateCompat() != Call.STATE_RINGING }
        val conferenceCalls =
            finalCalls.filter { it.hasCapability(Call.Details.CAPABILITY_MANAGE_CONFERENCE) }

        if (conferenceCalls.isEmpty()) {
            val activeCalls = finalCalls.filter { it.getStateCompat() == Call.STATE_ACTIVE }
            val onHoldCalls = finalCalls.filter { it.getStateCompat() == Call.STATE_HOLDING }
            if (activeCalls.isNotEmpty()) {
                getCallContact(
                    this, activeCalls.first(), ContactDatabase.getDatabase(this).contactDao()
                ) { callContact ->
                    CoroutineScope(Dispatchers.Main).launch {
                        callBinding.call1.text = String.format(
                            getString(R.string.end_call_with),
                            " ${callContact.name.ifEmpty { "\u202A${callContact.number}" }} "
                        )
                    }
                }
            }

            if (onHoldCalls.isNotEmpty()) {
                getCallContact(
                    this, onHoldCalls.first(),
                    ContactDatabase.getDatabase(this).contactDao()
                ) { callContact ->
                    CoroutineScope(Dispatchers.Main).launch {
                        callBinding.call2.text = String.format(
                            getString(R.string.end_call_with),
                            " ${callContact.name.ifEmpty { "\u202A${callContact.number}" }} "
                        )
                    }
                }
            }
            callBinding.call1.setOnClickListener {
                for (i in activeCalls) {
                    i.disconnect()
                    CallManager.onCallRemoved(i)
                }
                Handler(Looper.getMainLooper()).postDelayed({
                    acceptCall()
                }, 700)
                callDialog.dismiss()
            }

            callBinding.call2.setOnClickListener {
                for (i in onHoldCalls) {
                    i.disconnect()
                    CallManager.onCallRemoved(i)
                }
                Handler(Looper.getMainLooper()).postDelayed({
                    acceptCall()
                }, 700)
                callDialog.dismiss()
            }
        } else {
            val activeCalls = finalCalls.filter { !isConferenceCall(it) }
            val remainingCalls = finalCalls.filterNot { activeCalls.contains(it) }

            if (activeCalls.isNotEmpty()) {
                getCallContact(
                    this, activeCalls.first(), ContactDatabase.getDatabase(this).contactDao()
                ) { callContact ->
                    CoroutineScope(Dispatchers.Main).launch {
                        callBinding.call1.text = String.format(
                            getString(R.string.end_call_with),
                            " ${callContact.name.ifEmpty { "\u202A${callContact.number}" }} "
                        )
                    }
                }
            }
            if (remainingCalls.isNotEmpty()) {
                callBinding.call2.text =
                    String.format(
                        getString(R.string.end_call_with),
                        " ${getString(R.string.conference)}"
                    )
            }

            callBinding.call1.setOnClickListener {
                for (i in activeCalls) {
                    i.disconnect()
                    CallManager.onCallRemoved(i)
                }
                Handler(Looper.getMainLooper()).postDelayed({
                    acceptCall()
                }, 1000)

                callDialog.dismiss()
            }

            callBinding.call2.setOnClickListener {
                for (i in getConferenceCalls()) {
                    i.disconnect()
                    CallManager.onCallRemoved(i)
                }
                Handler(Looper.getMainLooper()).postDelayed({
                    acceptCall()
                }, 1000)
                callDialog.dismiss()
            }
        }
        callDialog.show()
    }

    private fun isConferenceCall(call: Call): Boolean {
        if (call.children.isNotEmpty()) {
            return true
        }

        if (call.parent != null) {
            return true
        }
        return false
    }

    private fun updateBottomDialog() {
        if (::callDialog.isInitialized) {
            if (callDialog.isShowing) {
                callDialog.dismiss()
            }
        }
    }

    private fun openMessageBottomSheet() {
        msgDialog = BottomSheetDialog(this, R.style.BottomSheetDialog)
        val msgBinding = BottomsheetRejectMsgBinding.inflate(layoutInflater)
        msgDialog.setContentView(msgBinding.root)
        msgDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        msgDialog.setCancelable(true)

        msgBinding.remindCheck.isSelected = false

        if (messageList.isEmpty()) {
            msgBinding.dividerView.gone()
        } else {
            msgBinding.dividerView.visible()
        }
        msgBinding.msgList.layoutManager = LinearLayoutManager(this)
        msgBinding.msgList.adapter = QuickResponseAdapter(
            context = this,
            type = 1,
            list = messageList,
            callBack = {
                msgDialog.dismiss()
                try {
                    CallService.isCallCutByMe = true
                    if (msgBinding.remindCheck.isSelected) {
                        remindMeIn()
                    }
                    CallManager.reject(it.message)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            removeCallback = {
            }
        )

        msgBinding.reminderView.setOnClickListener {
            msgBinding.remindCheck.isSelected = !msgBinding.remindCheck.isSelected
        }
        msgBinding.openMsgApp.setOnClickListener {
            CallService.isCallCutByMe = true
            msgDialog.dismiss()
            if (msgBinding.remindCheck.isSelected) {
                remindMeIn()
            }
            openMessageApp()
            endCall()
        }
        msgDialog.show()
    }

    private fun openMessageApp() {
        val uri =
            Uri.parse("smsto:${callContact?.number}")
        val intent = Intent(Intent.ACTION_SENDTO, uri)
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.no_app_found), Toast.LENGTH_SHORT).show()
        }
    }

    private fun remindMeIn() {
        try {
            remindMeInMinutes(60, callContact?.number)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun updateBluetooth() {
        val supportAudioRoutes = CallManager.getSupportedAudioRoutes()

        CallManager.getCallAudioRoute()?.let {
            binding.speakerImg.isSelected = it.route == CallAudioState.ROUTE_SPEAKER
        }
        binding.muteImg.isSelected = audioManager.isMicrophoneMute

        if (supportAudioRoutes.contains(AudioRoute.BLUETOOTH)) {
            CallManager.getCallAudioRoute()?.let {
                setActionBlueToothButtonEnabled(
                    binding.bluetoothImg, binding.bluetoothTxt, true
                )
                binding.bluetoothView.isSelected = it.route == CallAudioState.ROUTE_BLUETOOTH
                binding.speakerImg.isSelected = !binding.bluetoothView.isSelected
            }
        } else {
            binding.bluetoothView.isSelected = false
            setActionBlueToothButtonEnabled(
                binding.bluetoothImg, binding.bluetoothTxt, false
            )
        }
    }

    private fun toggleMicrophone() {
        binding.muteImg.isSelected = !binding.muteImg.isSelected
        audioManager.isMicrophoneMute = binding.muteImg.isSelected
        CallManager.inCallService?.setMuted(binding.muteImg.isSelected)
    }

    private fun updateMicroPhone() {
        binding.muteImg.isSelected = audioManager.isMicrophoneMute
    }

    private fun toggleHold() {
        val isOnHold = CallManager.toggleHold()
        binding.holdImg.isSelected = isOnHold
    }

    private fun changeCallAudioRoute() {
        val newRoute = if (binding.speakerImg.isSelected) {
            CallAudioState.ROUTE_WIRED_OR_EARPIECE
        } else {
            CallAudioState.ROUTE_SPEAKER
        }
        CallManager.setAudioRoute(newRoute)
        binding.bluetoothView.isSelected = false
        binding.speakerImg.isSelected = !binding.speakerImg.isSelected
    }

    private fun setupKeypadClick() {
        binding.apply {
            oneView.setOnClickListener { dialPressed('1') }
            twoView.setOnClickListener { dialPressed('2') }
            threeView.setOnClickListener { dialPressed('3') }
            fourView.setOnClickListener { dialPressed('4') }
            fiveView.setOnClickListener { dialPressed('5') }
            sixView.setOnClickListener { dialPressed('6') }
            sevenView.setOnClickListener { dialPressed('7') }
            eightView.setOnClickListener { dialPressed('8') }
            nineView.setOnClickListener { dialPressed('9') }
            zeroView.setOnClickListener { dialPressed('0') }
            starView.setOnClickListener { dialPressed('*') }
            hashView.setOnClickListener { dialPressed('#') }
        }
        binding.addCallView.setOnClickListener {
            Intent(this, MainActivity::class.java).apply {
                putExtra(FRAGMENT_POS, 1)
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(this)
            }
        }
    }

    private fun dialPressed(char: Char) {
        CallManager.keypad(char)
        binding.keypadEdit.addCharacter(char, 1)
    }

    private val callCallback = object : CallManagerListener {
        override fun onStateChanged() {
            updateState()
            updateConferenceListIf()
        }

        override fun onAudioStateChanged(audioState: AudioRoute) {
            updateCallAudioState(audioState)
        }

        override fun onPrimaryCallChanged(call: Call) {
            callDurationHandler.removeCallbacks(updateCallDurationTask)
            updateCallContactInfo(call)
            updateState()
        }
    }

    private fun updateCallAudioState(route: AudioRoute?) {
        if (route != null) {
            updateMicroPhone()
            updateBluetooth()
            if (route == AudioRoute.SPEAKER) {
                binding.speakerImg.isSelected = true
                disableProximitySensor()
            } else {
                binding.speakerImg.isSelected = false
                enableProximitySensor()
            }
        }
    }

    private fun updateState() {
        updateConferenceListIf()
        val phoneState = CallManager.getPhoneState()
        if (phoneState is PhoneState.SingleCall) {
            binding.twoCallView.gone()
            updateOutGoingView()
            updateCallState(phoneState.call)

            val state = phoneState.call.getStateCompat()

            binding.holdImg.isSelected = phoneState.call.state == Call.STATE_HOLDING
            val isSingleCallActionsEnabled =
                (state == Call.STATE_ACTIVE || state == Call.STATE_DISCONNECTED
                        || state == Call.STATE_DISCONNECTING || state == Call.STATE_HOLDING)

            setActionButtonEnabled(
                binding.holdImg, binding.holdView, binding.holdTxt, isSingleCallActionsEnabled
            )
            setActionButtonEnabled(
                binding.muteImg, binding.muteView, binding.muteTxt, isSingleCallActionsEnabled
            )
            setActionButtonEnabled(
                binding.addCallImg, binding.addCallView,
                binding.addCallTxt, isSingleCallActionsEnabled
            )

            isCallEnded = (state == Call.STATE_DISCONNECTED || state == Call.STATE_DISCONNECTING)
        } else if (phoneState is PhoneState.TwoCalls) {
            updateCallState(phoneState.active)
            updateCallOnHoldState(phoneState.onHold)
            binding.holdImg.isSelected = false
            setActionButtonEnabled(
                binding.holdImg, binding.holdView, binding.holdTxt, false
            )

            setActionButtonEnabled(
                binding.addCallImg, binding.addCallView, binding.addCallTxt, false
            )
        }
        updateBottomDialog()
    }

    private fun updateConferenceView(call: Call) {
        val state = call.getStateCompat()
        val phoneState = CallManager.getPhoneState()
        if (phoneState is PhoneState.SingleCall) {
            if (call.hasCapability(Call.Details.CAPABILITY_MANAGE_CONFERENCE)) {
                binding.twoCallView.gone()
                binding.outgoingSmallView.gone()
                binding.outgoingBigView.gone()
                if (!binding.controlsKeypad.isVisible) {
                    binding.conferenceView.visible()
                }
            } else {
                binding.conferenceView.gone()
            }
        } else if (phoneState is PhoneState.TwoCalls) {
            binding.conferenceView.gone()
            if (!binding.controlsKeypad.isVisible) {
                binding.twoCallView.visible()
            }
        }
        setActionButtonEnabled(
            binding.swapIcon, binding.swapView,
            binding.swapCallTxt, state == Call.STATE_ACTIVE
        )
        setActionButtonEnabled(
            binding.mergeIcon, binding.mergeView,
            binding.mergeCallTxt, state == Call.STATE_ACTIVE
        )
    }

    private fun updateCallState(call: Call) {
        when (call.getStateCompat()) {
            Call.STATE_HOLDING -> callStarted()
            Call.STATE_RINGING -> {
                incomingCall = call
                initIncomingCallUI()
            }

            Call.STATE_ACTIVE -> {
                if (::msgDialog.isInitialized) {
                    if (msgDialog.isShowing) {
                        msgDialog.dismiss()
                    }
                }
                callStarted()
            }

            Call.STATE_DISCONNECTED -> {
                if (incomingCall == call) {
                    incomingCall = null
                    if (::msgDialog.isInitialized) {
                        if (msgDialog.isShowing) {
                            msgDialog.dismiss()
                        }
                    }
                }
                endCall()
            }

            Call.STATE_CONNECTING, Call.STATE_DIALING -> initOutgoingCallUI()
        }
        updateConferenceView(call)
    }

    private fun updateConferenceListIf() {
        val phoneState = CallManager.getPhoneState()
        if (phoneState is PhoneState.SingleCall) {
            if (getConferenceCalls().isNotEmpty()) {
                binding.twoCallView.gone()
            } else {
                binding.conferenceView.gone()
            }
        }

        if (getConferenceCalls().isNotEmpty()) {
            if (adapter != null) {
                adapter?.data = ArrayList(getConferenceCalls())
                adapter?.notifyDataSetChanged()
            } else {
                binding.conferenceList.layoutManager = LinearLayoutManager(this)
                binding.conferenceListWithTwoCall.layoutManager = LinearLayoutManager(this)
                adapter = ConferenceCallsAdapter(
                    this@CallingActivity, ArrayList(getConferenceCalls()), false
                )
                binding.conferenceList.adapter = adapter
                binding.conferenceListWithTwoCall.adapter = adapter
            }
            binding.conferenceCallSmallTxt.text =
                String.format(
                    getString(R.string.conference_call_with),
                    getConferenceCalls().size.toString()
                )
        }
    }

    private fun initIncomingCallUI() {
        binding.incomingView.visible()
        binding.outgoingView.gone()
    }

    private fun initOutgoingCallUI() {
        enableProximitySensor()
        binding.incomingView.gone()
        binding.outgoingView.visible()
        if (::msgDialog.isInitialized) {
            if (msgDialog.isShowing) {
                msgDialog.dismiss()
            }
        }
    }

    private fun callStarted() {
        enableProximitySensor()
        binding.incomingView.gone()
        binding.outgoingView.visible()
        callDurationHandler.removeCallbacks(updateCallDurationTask)
        callDurationHandler.post(updateCallDurationTask)
    }

    private fun updateCallContactInfo(call: Call?) {
        if (call.isConference()) {
            if ((call?.children?.size ?: 0) <= 1) {
                val handle = try {
                    call?.details?.handle?.toString()
                } catch (e: NullPointerException) {
                    null
                }
                if (handle == null) {
                    updatePersonInfo(call)
                } else {
                    val uri = Uri.decode(handle)
                    val number = uri.substringAfter("tel:")
                    contactHelper(
                        applicationContext, number, ContactDatabase.getDatabase(this).contactDao()
                    ) { contact ->
                        callContact = contact
                        runOnUiThread { updateOtherPersonsInfo() }
                    }
                }
            } else {
                updatePersonInfo(call)
            }
        } else {
            updatePersonInfo(call)
        }
    }

    private fun updatePersonInfo(call: Call?) {
        getCallContact(
            applicationContext,
            call,
            ContactDatabase.getDatabase(this).contactDao()
        ) { contact ->
            if (call != CallManager.getPrimaryCall()) {
                initData()
                return@getCallContact
            }
            callContact = contact
            runOnUiThread { updateOtherPersonsInfo() }
        }
    }

    private fun updateOtherPersonsInfo() {
        if (callContact == null) {
            return
        }
        binding.apply {
            callContact?.apply {
                setupOutgoingView(name, number, photoUri)
                setupIncomingView(name, number, mostRecent, photoUri)
                if (isConference) {
                    if (!isFinishing && !isDestroyed) {
                        Glide.with(this@CallingActivity).load(R.drawable.ic_call_conferencr_icon)
                            .into(binding.ivRunningCallProfile)
                    }
                } else {
                    if (!isFinishing && !isDestroyed) {
                        Glide.with(this@CallingActivity).load(photoUri)
                            .placeholder(R.drawable.ic_profile_with_back)
                            .error(R.drawable.ic_profile_with_back)
                            .into(binding.ivRunningCallProfile)
                    }
                }
                if (isConference) {
                    binding.runningCallSmallTxt.visible()
                    binding.runningCallSmallTxt.text = String.format(
                        getString(R.string.conference_call_with),
                        getConferenceCalls().size.toString()
                    )
                } else {
                    binding.runningCallBigTxt.text =
                        if (name.isNotEmpty()) name else if (number.isNotEmpty()) "\u202A${number}" else getString(
                            R.string.unknown_caller
                        )
                    if (name.isNotEmpty()) {
                        binding.runningCallSmallTxt.visible()
                        binding.runningCallSmallTxt.text =
                            String.format(getString(R.string.number_format), number)
                    } else {
                        binding.runningCallSmallTxt.gone()
                    }
                }
            }
        }
    }

    private fun acceptCall() {
        CallManager.accept()
    }

    private fun endCall() {
        CallManager.reject()
        disableProximitySensor()
        try {
            audioManager.mode = AudioManager.MODE_NORMAL
        } catch (e: Exception) {
            e.printStackTrace()
        }
        isCallEnded = true
        runOnUiThread {
            if (callDuration > 0) {
                binding.outgoingHeader.text =
                    "${callDuration.getFormattedDuration()} (${getString(R.string.call_ended)})"
            } else {
                binding.outgoingHeader.text = getString(R.string.call_ended)
            }

            Handler(Looper.getMainLooper()).postDelayed({
                if (CallManager.getPhoneState() == PhoneState.NoCall) {
                    finishAndRemoveTask()
                } else {
                    updateState()
                    updateCallContactInfo(CallManager.getPrimaryCall())
                    initData()
                    if (CallManager.getPrimaryCall().getStateCompat() == Call.STATE_HOLDING) {
                        showHoldedNumber = true
                        updateCallOnHoldState(CallManager.getPrimaryCall())
                        toggleHold()
                    }
                }
            }, 2000)
        }
    }

    private fun updateCallOnHoldState(call: Call?) {
        val hasCallOnHold = call != null
        val phoneState = CallManager.getPhoneState()
        if (phoneState is PhoneState.SingleCall) {
            binding.twoCallView.gone()
        } else if (phoneState is PhoneState.TwoCalls) {
            if (!binding.controlsKeypad.isVisible) {
                binding.twoCallView.beVisibleIf(hasCallOnHold)
            }
            binding.outgoingBigView.gone()
            binding.outgoingSmallView.gone()
        }
        if (hasCallOnHold) {
            getCallContact(
                applicationContext,
                call,
                ContactDatabase.getDatabase(this).contactDao()
            ) { contact ->
                runOnUiThread {
                    if (contact.isConference) {
                        if (!isFinishing && !isDestroyed) {
                            Glide.with(this).load(R.drawable.ic_call_conferencr_icon)
                                .into(binding.ivHoldCallProfile)
                        }
                        binding.holdCallBigTxt.text = getString(R.string.conference)
                    } else {
                        binding.holdCallBigTxt.text = getContactNameOrNumber(contact)
                        if (!isFinishing && !isDestroyed) {
                            Glide.with(this).load(contact.photoUri)
                                .placeholder(R.drawable.ic_profile_with_back)
                                .error(R.drawable.ic_profile_with_back)
                                .into(binding.ivHoldCallProfile)
                        }
                    }
                }
            }
        } else {
            binding.twoCallView.gone()
        }
    }

    private fun getContactNameOrNumber(contact: CallContact): String {
        return if (contact.name.isNotEmpty()) {
            contact.name
        } else if (contact.number.isNotEmpty()) {
            String.format(getString(R.string.number_format), contact.number)
        } else {
            getString(R.string.unknown_caller)
        }
    }


    private val updateCallDurationTask = object : Runnable {
        override fun run() {
            callDuration = CallManager.getPrimaryCall().getCallDuration()
            if (!isCallEnded) {
                binding.outgoingHeader.text = callDuration.getFormattedDuration()
                callDurationHandler.postDelayed(this, 1000)
                val list =
                    getConferenceCalls().filter { it.getStateCompat() == Call.STATE_DISCONNECTED }
                list.forEach { CallManager.onCallRemoved(it) }
            }
        }
    }

    @SuppressLint("NewApi")
    private fun addLockScreenFlags() {
        runOnUiThread {
            if (isOreoMr1Plus()) {
                setShowWhenLocked(true)
                setTurnScreenOn(true)
            } else {
                window.addFlags(
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                            or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                            or WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
                            or WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                )
            }

            try {
                val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
                screenOnWakeLock = powerManager.newWakeLock(
                    PowerManager.FULL_WAKE_LOCK
                            or PowerManager.ACQUIRE_CAUSES_WAKEUP
                            or PowerManager.ON_AFTER_RELEASE,
                    "$packageName:full_wake_lock"
                )
                screenOnWakeLock!!.acquire(5 * 1000L)
                screenOnWakeLock?.release()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun enableProximitySensor() {
        if (proximityWakeLock == null || proximityWakeLock?.isHeld == false) {
            val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
            proximityWakeLock = powerManager.newWakeLock(
                PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK, "$packageName:wake_lock"
            )
            proximityWakeLock!!.acquire(60 * 60 * 1000L)
        }
    }

    private fun disableProximitySensor() {
        if (proximityWakeLock?.isHeld == true) {
            proximityWakeLock!!.release()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        updateState()
        updateCallContactInfo(CallManager.getPrimaryCall())
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
        CallManager.removeListener(callCallback)
        disableProximitySensor()
        if (screenOnWakeLock?.isHeld == true) {
            screenOnWakeLock!!.release()
        }
    }

    private fun setActionButtonEnabled(
        view: ImageView,
        mainView: ConstraintLayout,
        txt: TextView,
        enabled: Boolean,
    ) {
        mainView.isEnabled = enabled
        view.alpha = if (enabled) 1.0f else 0.5f
        txt.alpha = if (enabled) 1.0f else 0.5f
    }

    private fun setActionBlueToothButtonEnabled(view: ImageView, txt: TextView, enabled: Boolean) {
        view.alpha = if (enabled) 1.0f else 0.5f
        txt.alpha = if (enabled) 1.0f else 0.5f
    }

    override fun onResume() {
        super.onResume()
        initData()
        updateState()
    }

    private fun updateTextColor() {
        binding.outgoingHeader.setTextColor(getColor(R.color.black))
        binding.endCall.setTextColor(getColor(R.color.black))
        binding.incomingHeader.setTextColor(getColor(R.color.black))
        binding.outgoingBigTitle.setTextColor(getColor(R.color.black))
        binding.outgoingSmallFontTitle.setTextColor(getColor(R.color.black))
        binding.outgoingSmallBigTitle.setTextColor(getColor(R.color.black))
        binding.outgoingSmallTitle.setTextColor(getColor(R.color.black))
        binding.runningCallBigTxt.setTextColor(getColor(R.color.black))
        binding.runningCallSmallTxt.setTextColor(getColor(R.color.black))
        binding.holdCallBigTxt.setTextColor(getColor(R.color.black))
        binding.holdCallSmallTxt.setTextColor(getColor(R.color.black))
        binding.mergeCallTxt.setTextColor(getColor(R.color.black))
        binding.swapCallTxt.setTextColor(getColor(R.color.black))
        binding.conferenceCallBigTxt.setTextColor(getColor(R.color.black))
        binding.conferenceCallSmallTxt.setTextColor(getColor(R.color.black))
        binding.keypadEdit.setTextColor(getColor(R.color.black))
        binding.addCallTxt.setTextColor(getColor(R.color.black))
        binding.bluetoothTxt.setTextColor(getColor(R.color.black))
        binding.holdTxt.setTextColor(getColor(R.color.black))
        binding.speakerTxt.setTextColor(getColor(R.color.black))
        binding.muteTxt.setTextColor(getColor(R.color.black))
        binding.keypadTxt.setTextColor(getColor(R.color.black))
        binding.incomingBigTitle.setTextColor(getColor(R.color.black))
        binding.incomingSmallFontTitle.setTextColor(getColor(R.color.black))
        binding.incomingSmallBigTitle.setTextColor(getColor(R.color.black))
        binding.incomingSmallTitle.setTextColor(getColor(R.color.black))
        binding.lastCallTime.setTextColor(getColor(R.color.black))
        binding.sendMsgView.setTextColor(getColor(R.color.black))
//        binding.incomingCallIcon.applyColorFilter(getColor(R.color.black))
//        binding.mergeIcon.applyColorFilter(getColor(R.color.black))
//        binding.swapIcon.applyColorFilter(getColor(R.color.black))
//        binding.upArrow.applyColorFilter(getColor(R.color.black))
//        binding.upArrowForTwoCall.applyColorFilter(getColor(R.color.black))
        binding.viewSendMessage.setBackgroundColor(getColor(R.color.black))
    }


}