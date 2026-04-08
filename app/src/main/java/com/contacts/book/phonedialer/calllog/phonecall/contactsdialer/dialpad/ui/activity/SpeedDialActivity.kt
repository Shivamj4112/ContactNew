package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NewContactDetail
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.SpeedDialEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivitySpeedDialBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.PopupSpinnerBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.CustomSpinnerAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.SpeedDialAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.SpeedDialContactListAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.SpeedDialViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.FROM_TYPE
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertEnglishLabelToAnyLanguage
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getPopup3
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.hideKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalTypeEnum
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.visible
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager

@AndroidEntryPoint
class SpeedDialActivity : BaseBindActivity<ActivitySpeedDialBinding>() {
    private val contactViewModel: SpeedDialViewModel by viewModels()
    private lateinit var speedDialAdapter: SpeedDialAdapter
    private lateinit var adapter: SpeedDialContactListAdapter
    private lateinit var availableSlots: MutableList<Int>

    private lateinit var startForResult: ActivityResultLauncher<Intent>

    init {
        initializeSlots()
    }

    private fun initializeSlots() {
        availableSlots = (2..999).toMutableList()
    }

    override fun getViewBinding() = ActivitySpeedDialBinding.inflate(layoutInflater)

    override fun initData() {
        setupLauncher()
        setupRecyclerView()
        setupEditText()
        setupClick()
        setupScope()
    }

    private fun setupLauncher() {
        startForResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    result.data?.let { intent ->
                        val contact = intent.getStringExtra("contact")
                        contact?.let { gsonValue ->
                            val contactModel = Gson().fromJson(gsonValue, NewContactDetail::class.java)
                            insertData(contactModel)
                        }
                    }
                }
            }
    }

    private fun setupScope() {
        lifecycleScope.launch {
            contactViewModel.allSpeedDialList.collectLatest {
                for (i in it) {
                    availableSlots.remove(i.speedDialNo)
                }
                binding.speedDialNo.text = availableSlots[0].toString()
                speedDialAdapter.submitList(it)
                initializeSlots()
                for (i in it) {
                    availableSlots.remove(i.speedDialNo)
                }
            }
        }
        lifecycleScope.launch {
            contactViewModel.allSpeedContactList.collect {
                if (::adapter.isInitialized) {
                    adapter.submitList(
                        it, binding.contactNumber.text.trim().toString()
                    )
                    if (it.isEmpty()) {
                        binding.contactListLayout.gone()
                    } else {
                        binding.contactListLayout.visible()
                    }
                }
            }
        }
    }

    private fun setupEditText() {
        adapter = SpeedDialContactListAdapter(this, mutableListOf()) { contactModel ->
            binding.contactNumber.setText("")
            insertData(contactModel)
        }

        binding.contactNumber.addTextChangedListener { text ->
            text?.let {
                if (it.toString().trim().isNotEmpty()) {
                    setupContactPopup()
                    CoroutineScope(Dispatchers.IO).launch {
                        launch {
                            contactViewModel.getContactListForSpeedDial(it.toString().trim())
                        }
                    }
                } else {
                    binding.contactListLayout.gone()
                }
            }
        }

        binding.icAddContact.setOnClickListener {
            startForResult.launch(
                Intent(this, ContactSelectViewActivity::class.java)
                    .putExtra(FROM_TYPE, "SpeedDial")
            )
        }
    }

    private fun insertData(contactModel: NewContactDetail) {
        contactViewModel.insertSpeedDial(
            SpeedDialEntity(
                speedDialNo = binding.speedDialNo.text.toString().toInt(),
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
                    this,
                    getOriginalTypeEnum(contactModel.contact.labelType).phoneType
                ) else if (contactModel.numbers.any { it.isPrimary == 1 }) contactModel.numbers.first { it.isPrimary == 1 }.labelText else contactModel.numbers.first().labelText,
                colorType = contactModel.contact.colorType ?: "gradiant_1",
                photoUri = contactModel.contact.photoUri ?: "",
                starred = contactModel.contact.starred ?: 0,
                lookupKey = contactModel.contact.lookupKey
            )
        )
    }

    private fun setupClick() {
        binding.ivBack.setOnClickListener {
            onBackPressed()
        }
        binding.icDropDown.setOnClickListener {
            binding.contactNumber.clearFocus()
            binding.contactNumber.hideKeyboard()
            binding.contactListLayout.gone()
            openSpinnerPopup()
        }
        binding.root.setOnClickListener {
            binding.contactListLayout.gone()
        }
    }

    private fun openSpinnerPopup() {
        val popupBinding = PopupSpinnerBinding.inflate(layoutInflater)
        val popupWindow = getPopup3(popupBinding.root, binding.speedDialNo)

        popupBinding.spinnerList.layoutManager = LinearLayoutManager(this)
        val customAdapter = CustomSpinnerAdapter(this, availableSlots) {
            binding.speedDialNo.text = it.toString()
            popupWindow.dismiss()
        }
        popupBinding.spinnerList.adapter = customAdapter

        popupBinding.searchEdit.addTextChangedListener {
            it?.let {
                val searchString = it.toString()
                customAdapter.filter.filter(searchString)
            }
        }
    }

    private fun setupContactPopup() {
        binding.contactList.layoutManager = LinearLayoutManager(this)
        binding.contactList.adapter = adapter
    }

    private fun setupRecyclerView() {
        binding.apply {
            recyclerView.layoutManager = LinearLayoutManager(this@SpeedDialActivity)
            speedDialAdapter = SpeedDialAdapter(this@SpeedDialActivity, mutableListOf()) {
                contactViewModel.deleteSpeedDial(it.speedDialNo)
            }
            recyclerView.adapter = speedDialAdapter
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