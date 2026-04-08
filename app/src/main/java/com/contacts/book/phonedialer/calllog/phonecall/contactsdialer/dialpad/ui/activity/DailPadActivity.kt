package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.telecom.TelecomManager
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactDetailModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NewContactDetail
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ShowKeypadBottomBar
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.SpeedDialEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivityDailPadBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.BottomsheetDialogAssignSpeedDialBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.KeypadAdapterNew
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.ContactViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_ID
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_MODEL
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_TYPE
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.FROM_TYPE
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.LOG_PERMISSION_GRANTED
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.NUMBER
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SPEED_NO
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.checkRunTimePermission
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.addCharacter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.boundingBox
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertEnglishLabelToAnyLanguage
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertToT9Query
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.disableKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getKeyEvent
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.labelDateList
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.removeCountryCode
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.showDialPad
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.value
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalTypeEnum
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.hasPermissions
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.invisible
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isDefaultDialer
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.launchActivityIntent
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.showPermissionDialog
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.startCallIntent
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.vibrateOnDigitPress
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.visible
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import me.zhanghai.android.fastscroll.FastScroller
import me.zhanghai.android.fastscroll.FastScrollerBuilder
import me.zhanghai.android.fastscroll.ScrollingViewOnApplyWindowInsetsListener
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager
import kotlin.math.abs
import kotlin.math.roundToInt

@AndroidEntryPoint
class DailPadActivity : BaseBindActivity<ActivityDailPadBinding>() {

    private val contactViewModel: ContactViewModel by viewModels()
    private lateinit var adapter: KeypadAdapterNew
    private var t9Queries = convertToT9Query("")
    private lateinit var startForResult: ActivityResultLauncher<Intent>
    private lateinit var speedForResult: ActivityResultLauncher<Intent>
    private val longPressTimeout = ViewConfiguration.getLongPressTimeout().toLong()
    private val longPressHandler = Handler(Looper.getMainLooper())
    private lateinit var contactLauncher: ActivityResultLauncher<Intent>
    private lateinit var selectContactLauncher: ActivityResultLauncher<Intent>

    private var speedDialList: MutableList<SpeedDialEntity> = mutableListOf()

    override fun getViewBinding() = ActivityDailPadBinding.inflate(layoutInflater)

    override fun initData() {
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }
        setupLauncher()
        setupRecyclerView()
        setupClick()
        setupEditText()
        setupScope()

        intent?.let {
            if (it.action == Intent.ACTION_DIAL || it.action == Intent.ACTION_CALL) {
                val uri: Uri? = it.data
                val phoneNumber = uri?.schemeSpecificPart
                if (phoneNumber != null) {
                    binding.numberEditText.setText(phoneNumber.removeCountryCode())
                    binding.numberEditText.requestFocus()
                    binding.numberEditText.setSelection(binding.numberEditText.text.length)
                    binding.numberEditText.disableKeyboard()
                }
            }
        }
    }

    private fun setupLauncher() {
        startForResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                if (it.resultCode == RESULT_OK) {
                    initCall(binding.numberEditText.value)
                }
            }
        speedForResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    result.data?.let { intent ->
                        val contact = intent.getStringExtra(CONTACT_MODEL)
                        val speedNo = intent.getStringExtra(SPEED_NO)
                        contact?.let { gsonValue ->
                            val contactModel =
                                Gson().fromJson(gsonValue, NewContactDetail::class.java)
                            insertData(contactModel, speedNo ?: "")
                        }
                    }
                }
            }

        contactLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                EventBus.getDefault().post("AddContact")
            }

        selectContactLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    result.data?.let { intent ->
                        val contact = intent.getStringExtra(CONTACT_MODEL)
                        contact?.let { gsonValue ->
                            val contactModel =
                                Gson().fromJson(gsonValue, ContactDetailModel::class.java)
                            val existingIntent = Intent(this, AddEditContactActivity::class.java)
                            existingIntent.putExtra(CONTACT_TYPE, "Edit")
                            existingIntent.putExtra(CONTACT_ID, contactModel.contact.rawId)
                            existingIntent.putExtra(NUMBER, contactViewModel.dialNumber)
                            contactLauncher.launch(existingIntent)
                        }
                    }
                }
            }
    }

    private fun setupEditText() {
        binding.apply {
            binding.numberEditText.setOnTouchListener { _, event ->
                binding.numberEditText.isCursorVisible = true
                false
            }

            numberEditText.addTextChangedListener { text ->
                text?.let {
                    if (it.isEmpty()) {
                        binding.numberEditText.isCursorVisible = false
                        contactViewModel.setShowKeypadBottomBar(
                            ShowKeypadBottomBar(
                                show = 1,
                                showAddBtn = false
                            )
                        )
                        bottomBar.gone()
                        clClear.invisible()
                    } else {
                        contactViewModel.setShowKeypadBottomBar(
                            ShowKeypadBottomBar(
                                show = 0,
                                showAddBtn = true
                            )
                        )
                        bottomBar.visible()
                        clClear.visible()
                    }
                    lifecycleScope.launch {
                        launch {
                            contactViewModel.getContactListByNumber(binding.numberEditText.text.toString())
                        }
                        launch {
                            contactViewModel.getContactDetailByNumber1(it.toString())
                                .collect { contactModel ->
                                    if (binding.numberEditText.text.trim().isNotEmpty()) {
                                        if (contactModel == null) {
                                            adapter.updateFooterVisibility(showNewContact = true, true)
                                        } else {
                                            adapter.updateFooterVisibility(showNewContact = false, false)
                                        }
                                    } else {
                                        adapter.updateFooterVisibility(showNewContact = false, false)
                                    }
                                }

                        }
                    }
                } ?: kotlin.run {
                    contactViewModel.setShowKeypadBottomBar(
                        ShowKeypadBottomBar(
                            show = -1,
                            showAddBtn = false
                        )
                    )
                    bottomBar.gone()
                    clClear.invisible()
                }
            }
        }
    }

    private fun setupScope() {
        lifecycleScope.launch {
            contactViewModel.isClearEdit.collect {
                if (it) {
                    binding.rvContactList.stopScroll()
                    binding.keypadBtn.gone()
                    if (!binding.keypadView.isVisible) {
                        binding.keypadView.showDialPad()
                    } else {
                        binding.numberEditText.setText("")
                    }
                }
            }
        }
        lifecycleScope.launch {
            contactViewModel.allMatchContactList.collectLatest {
                if (binding.numberEditText.text.trim().isNotEmpty()) {
                    if (it.isEmpty()) {
                        adapter.submitList(mutableListOf(), mutableListOf(), "")
                    } else {
                        adapter.submitList(
                            it,
                            t9Queries,
                            binding.numberEditText.text.trim().toString()
                        )
                    }
                } else {
                    adapter.submitList(mutableListOf(), mutableListOf(), "")
                }
            }
        }
    }


    private fun setupRecyclerView() {
        binding.rvContactList.layoutManager = LinearLayoutManager(this)

        adapter = KeypadAdapterNew(this, mutableListOf(), callback = { flag, contact ->
            when (flag) {
                0 -> {
                    binding.numberEditText.setText(if (contact.numbers.isEmpty()) contact.contact.number else if (contact.numbers.any { it.isPrimary == 1 }) contact.numbers.first { it.isPrimary == 1 }.number else contact.numbers.first().number)
                    binding.numberEditText.setSelection(binding.numberEditText.text.toString().length)
                    binding.keypadBtn.gone()
                    if (!binding.keypadView.isVisible) {
                        binding.keypadView.showDialPad()
                    }
                }

                1 -> {
                    sendTextMessage(if (contact.numbers.isEmpty()) contact.contact.number else if (contact.numbers.any { it.isPrimary == 1 }) contact.numbers.first { it.isPrimary == 1 }.number else contact.numbers.first().number)
                }

                2 -> {
                    initCall(if (contact.numbers.isEmpty()) contact.contact.number else if (contact.numbers.any { it.isPrimary == 1 }) contact.numbers.first { it.isPrimary == 1 }.number else contact.numbers.first().number)
                }
            }
        }, footerCallback = { flag ->
            when (flag) {
                10 -> {
                    if (hasPermissions(*CONTACT_PERMISSION)) {
                        val intent = Intent(this@DailPadActivity, AddEditContactActivity::class.java)
                        intent.putExtra(CONTACT_TYPE, "Add")
                        intent.putExtra(NUMBER, contactViewModel.dialNumber)
                        contactLauncher.launch(intent)
                    } else {
                        if (!hasPermissions(*CONTACT_PERMISSION)) {
                            showPermissionDialog(getString(R.string.contact_per)) {
                                checkRunTimePermission(*CONTACT_PERMISSION) {}
                            }
                        }
                    }
                }

                11 -> {
                    if (hasPermissions(*CONTACT_PERMISSION)) {
                        val intent = Intent(this@DailPadActivity, ContactSelectViewActivity::class.java)
                        intent.putExtra(FROM_TYPE, "Existing")
                        selectContactLauncher.launch(intent)
                    } else {
                        if (!hasPermissions(*CONTACT_PERMISSION)) {
                            showPermissionDialog(getString(R.string.contact_per)) {
                                checkRunTimePermission(*CONTACT_PERMISSION) {}
                            }
                        }
                    }
                }
            }
        })

        binding.rvContactList.adapter = adapter
        binding.rvContactList.isNestedScrollingEnabled = false

        binding.rvContactList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (dy > 0) {
                    if (binding.keypadView.isVisible) {
                        binding.keypadBtn.visible()
                        binding.keypadView.gone()
                    }
                }
            }
        })

//        binding.nestedScroll.setOnScrollChangeListener { _, _, scrollY, _, oldScrollY ->
//            if (scrollY > oldScrollY) {
//                if (binding.keypadView.isVisible) {
//                    binding.keypadBtn.visible()
//                    binding.keypadView.gone()
//                }
//            }
//        }

        binding.callBtn.setOnClickListener {
            initCall()
        }
    }

    private fun setupClick() {
        binding.apply {
            ivBack.setOnClickListener { finish() }


            setupCharClick(oneView, '1')
            setupCharClick(twoView, '2')
            setupCharClick(threeView, '3')
            setupCharClick(fourView, '4')
            setupCharClick(fiveView, '5')
            setupCharClick(sixView, '6')
            setupCharClick(sevenView, '7')
            setupCharClick(eightView, '8')
            setupCharClick(nineView, '9')
            setupCharClick(zeroView, '0')
            setupCharClick(starView, '*', longClickable = false)
            setupCharClick(hashView, '#', longClickable = false)
            clClear.setOnClickListener { clearChar() }
            clClear.setOnLongClickListener {
                numberEditText.setText("")
                true
            }

            keypadBtn.setOnClickListener {
                binding.rvContactList.stopScroll()
                keypadBtn.gone()
                keypadView.showDialPad()
            }
            numberEditText.requestFocus()
            numberEditText.disableKeyboard()

            numberEditText.apply {
                isFocusable = true
                isFocusableInTouchMode = true
                isCursorVisible = true
                setOnTouchListener { v, event ->
                    if (event.action == MotionEvent.ACTION_DOWN) {
                        v.performClick()
                    }
                    false
                }
            }

            clHideDialPad.setOnClickListener {
                if (binding.keypadView.isVisible) {
                    binding.keypadBtn.visible()
                    binding.keypadView.gone()
                    binding.bottomBar.visible()
                }
            }
        }
    }

    private fun setupCharClick(view: View, char: Char, longClickable: Boolean = true) {
        view.isClickable = true
        view.isLongClickable = true
        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    dialPadPressed(char)
                    if (longClickable) {
                        longPressHandler.removeCallbacksAndMessages(null)
                        longPressHandler.postDelayed({
                            performLongClick(char)
                        }, longPressTimeout)
                    }
                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (longClickable) {
                        longPressHandler.removeCallbacksAndMessages(null)
                    }
                }

                MotionEvent.ACTION_MOVE -> {
                    val viewContainsTouchEvent = if (event.rawX.isNaN() || event.rawY.isNaN()) {
                        false
                    } else {
                        view.boundingBox.contains(event.rawX.roundToInt(), event.rawY.roundToInt())
                    }

                    if (!viewContainsTouchEvent) {
                        if (longClickable) {
                            longPressHandler.removeCallbacksAndMessages(null)
                        }
                    }
                }
            }
            false
        }
    }

    private fun clearChar() {
        if (SharedPref.playVibration) {
            vibrateOnDigitPress()
        }
        binding.numberEditText.dispatchKeyEvent(getKeyEvent(KeyEvent.KEYCODE_DEL))
    }

    private fun performLongClick(char: Char) {
        val inputText = binding.numberEditText.text.trim().toString()
        if (inputText.isEmpty() || inputText in listOf(
                "0",
                "1"
            ) || inputText.contains(Regex("[+*#]"))
        ) {
            if (char == '0') {
                clearChar()
                dialPadPressed('+')
            }
        } else {
            val number = speedDialList.filter {
                it.speedDialNo == binding.numberEditText.text.toString().toInt()
            }
            if (number.isNotEmpty()) {
                initCall(number.first().number)
                binding.numberEditText.setText("")
            } else if (!(inputText.contains(Regex("[+*#]")))
                && binding.numberEditText.text.trim().toString().length <= 3
                && binding.numberEditText.text.trim().toString().first() != '0'
            ) {
                val finalNumbers = binding.numberEditText.text.trim().toString()
                binding.numberEditText.setText("")
                initSpeedDialAssignDialog(finalNumbers)
            } else if (char == '0') {
                clearChar()
                dialPadPressed('+')
            }
        }
    }


    private fun initSpeedDialAssignDialog(number: String) {
        val deleteDialog = BottomSheetDialog(this, R.style.BottomSheetDialog)
        val deleteBinding = BottomsheetDialogAssignSpeedDialBinding.inflate(layoutInflater)
        deleteDialog.setContentView(deleteBinding.root)
        deleteDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        deleteDialog.setCancelable(true)
        deleteBinding.okBtn.setOnClickListener {
            deleteDialog.dismiss()
            speedForResult.launch(
                Intent(this, ContactSelectViewActivity::class.java)
                    .putExtra(FROM_TYPE, "SpeedDial")
                    .putExtra(SPEED_NO, number)
            )
        }
        deleteBinding.cancelBtn.setOnClickListener {
            deleteDialog.dismiss()
        }
        deleteDialog.show()
    }

    private fun dialPadPressed(char: Char) {
        if (SharedPref.playVibration) {
            vibrateOnDigitPress()
        }
        binding.numberEditText.addCharacter(char)
    }

    private fun initCall(number: String = binding.numberEditText.value) {
        if (number.isNotEmpty()) {
            if (isDefaultDialer()) {
                SharedPref.lastNumber = number
                startCallIntent(number)
            } else {
                setPhoneDefault()
            }
        } else {
            if (hasPermissions(*LOG_PERMISSION_GRANTED)) {
                binding.numberEditText.setText(contactViewModel.getMostRecentCallNumber())
            } else {
                binding.numberEditText.setText(SharedPref.lastNumber)
            }
            binding.numberEditText.isCursorVisible = false
            binding.numberEditText.requestFocus()
            binding.numberEditText.setSelection(binding.numberEditText.text.length)
            binding.numberEditText.disableKeyboard()
        }
    }

    private fun insertData(contactModel: NewContactDetail, speedNo: String) {
        if (speedNo.isEmpty()) {
            Toast.makeText(this, getString(R.string.something_wrong), Toast.LENGTH_SHORT).show()
            return
        }

        contactViewModel.insertSpeedDial(
            SpeedDialEntity(
                speedDialNo = speedNo.toInt(),
                contactId = contactModel.contact.contactId,
                rawId = contactModel.contact.rawId ?: -1,
                accountType = contactModel.contact.accountType ?: "Local",
                accountName = contactModel.contact.accountName ?: "Phone Storage",
                number = if (contactModel.numbers.isEmpty()) contactModel.contact.number else if (contactModel.numbers.any { it.isPrimary == 1 }) contactModel.numbers.first { it.isPrimary == 1 }.number else contactModel.numbers.first().number,
                normalizedNumber = if (contactModel.numbers.isEmpty()) contactModel.contact.number else if (contactModel.numbers.any { it.isPrimary == 1 }) contactModel.numbers.first { it.isPrimary == 1 }.normalizedNumber else contactModel.numbers.first().normalizedNumber,
                displayName = contactModel.contact.displayName,
                displayAlternativeName = contactModel.contact.displayAlternativeName,
                labelType = if (contactModel.numbers.isEmpty()) contactModel.contact.labelType else if (contactModel.numbers.any { it.isPrimary == 1 }) contactModel.numbers.first { it.isPrimary == 1 }.labelType else contactModel.numbers.first().labelType,
                labelText = if (contactModel.numbers.isEmpty()) convertEnglishLabelToAnyLanguage(
                    this, getOriginalTypeEnum(contactModel.contact.labelType).phoneType
                ) else if (contactModel.numbers.any { it.isPrimary == 1 }) contactModel.numbers.first { it.isPrimary == 1 }.labelText else contactModel.numbers.first().labelText,
                colorType = contactModel.contact.colorType ?: "gradiant_1",
                photoUri = contactModel.contact.photoUri ?: "",
                starred = contactModel.contact.starred ?: 0,
                lookupKey = contactModel.contact.lookupKey
            )
        )
    }

    private fun setPhoneDefault() {
        if (getSystemService(TelecomManager::class.java).defaultDialerPackage != packageName) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val rm: RoleManager = getSystemService(ROLE_SERVICE) as RoleManager
                    if (rm.isRoleAvailable(RoleManager.ROLE_DIALER) && !rm.isRoleHeld(RoleManager.ROLE_DIALER)) {
                        val intent = rm.createRequestRoleIntent(RoleManager.ROLE_DIALER)
                        startForResult.launch(intent)
                    }
                } else {
                    startForResult.launch(Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).apply {
                        putExtra(
                            TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, packageName
                        )
                    })
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun sendTextMessage(phoneNumbers: String) {
        val intent = Intent(Intent.ACTION_SENDTO)
        intent.data = Uri.fromParts("smsto", phoneNumbers, null)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        launchActivityIntent(intent)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onSearchAgain(event: String) {
        if (event == "AddContact") {
            Handler(Looper.getMainLooper()).postDelayed({
                callDataFind()
            }, 1000)
        }
    }

    private fun callDataFind() {
        lifecycleScope.launch {
            launch {
                contactViewModel.getContactListByNumber(
                    binding.numberEditText.text.toString()
                )
            }
            launch {
                contactViewModel.getContactDetailByNumber1(binding.numberEditText.text.toString())
                    .collect { contactModel ->
                        if (binding.numberEditText.text.trim().isNotEmpty()) {
                            if (contactModel != null) {
                                adapter.updateFooterVisibility(showNewContact = false, false)
                            } else {
                                adapter.updateFooterVisibility(showNewContact = true, true)
                            }
                        } else {
                            adapter.updateFooterVisibility(showNewContact = false, false)
                        }
                    }
            }
        }
    }

    override fun networkStateChanged(state: NetworkChangeReceiver.NetworkState?) {
        super.networkStateChanged(state)
        if (state == NetworkChangeReceiver.NetworkState.CONNECTED && !AdsUtility.config.stopAllAd && AdsUtility.config.showDialPadBanner) {
            dialPadBannerAd(AdsUtility.config.adMob.settingsBannerId){}
        } else {
            binding.adContainer.gone()
        }
    }

    override fun onResume() {
        super.onResume()
        AppOpenManager.submitMainActivityName(this)
    }
}