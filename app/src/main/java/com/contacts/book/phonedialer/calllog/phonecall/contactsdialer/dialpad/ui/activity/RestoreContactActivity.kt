package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.widget.Toast
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactDetailModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NumberModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NumberModelNew
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivityRestoreContactBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.BottomsheetDialogRecyclerDeleteBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.ContactDetailAddressListAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.ContactDetailNoteListAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.ContactDetailRelationListAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.ContactEmailListAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.ContactEventListAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.ContactNumberListAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.ContactWebsiteListAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.RecycleBinViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.checkRunTimePermission
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertEnglishLabelToAnyLanguage
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalTypeEnum
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.hasPermissions
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.showPermissionDialog
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.visible
import com.google.android.material.bottomsheet.BottomSheetDialog
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager

class RestoreContactActivity : BaseBindActivity<ActivityRestoreContactBinding>() {
    private val recycleBinViewModel: RecycleBinViewModel by viewModels()

    override fun getViewBinding() = ActivityRestoreContactBinding.inflate(layoutInflater)

    override fun initData() {
        val id = intent.getLongExtra("id", -1)

        lifecycleScope.launch {
            recycleBinViewModel.allDeleteContactFullList.collectLatest { contactList ->
                if (contactList.isNotEmpty()) {
                    val contact = contactList.firstOrNull { it.contact.rawId == id }
                    if (contact != null) {
                        setupData(contact)
                        setupClick(contact)
                    } else {
                        finish()
                    }
                }
            }
        }
    }

    private fun setupData(contactModel: ContactDetailModel) {
        binding.contactName.text = contactModel.contact.displayName
        if (contactModel.numbers.isNotEmpty()) {
            if (contactModel.numbers.any { it.isPrimary == 1 }) {
                val number = contactModel.numbers.first { it.isPrimary == 1 }
                binding.numberLabel.text = convertEnglishLabelToAnyLanguage(
                    this, getOriginalTypeEnum(number.labelType).phoneType
                )
                binding.contactNumber.text = String.format(getString(R.string.number_format), number.number)
            } else {
                binding.numberLabel.text = convertEnglishLabelToAnyLanguage(
                    this, getOriginalTypeEnum(contactModel.numbers.first().labelType).phoneType
                )
                binding.contactNumber.text = String.format(
                    getString(
                        R.string.number_format
                    ),
                    contactModel.numbers.first().number
                )
            }
        } else {
            binding.numberLabel.text = convertEnglishLabelToAnyLanguage(
                this, getOriginalTypeEnum(contactModel.contact.labelType).phoneType
            )
            binding.contactNumber.text = String.format(getString(R.string.number_format), contactModel.contact.number)
        }

        binding.deleteDateTxt.text = String.format(
            getString(R.string.restore_dec),
            contactModel.contact.getFullDeleteDate(), contactModel.contact.getDeletionText()
        )
        setupAllList(contactModel)
    }

    private fun setupClick(contactModel: ContactDetailModel) {
        binding.ivBack.setOnClickListener {
            onBackPressed()
        }
        binding.deleteClick.setOnClickListener {
            initContactDeleteDialog(contactModel)
        }
        binding.restoreClick.setOnClickListener {
            if (!hasPermissions(*CONTACT_PERMISSION)) {
                showPermissionDialog(getString(R.string.contact_per)) {
                    checkRunTimePermission(*CONTACT_PERMISSION) {}
                }
            } else {
                val isSuccess = recycleBinViewModel.restoreContact(contactModel)
                if (isSuccess) {
                    recycleBinViewModel.deleteContactForRecyclerBin(listOf(contactModel.contact.contactId))
                    finish()
                } else {
                    Toast.makeText(this, getString(R.string.something_wrong), Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setupAllList(contactModel: ContactDetailModel) {
        binding.emailList.layoutManager = LinearLayoutManager(this)
        binding.emailList.adapter = ContactEmailListAdapter(this, contactModel.emails) {}

        binding.websiteList.layoutManager = LinearLayoutManager(this)
        binding.websiteList.adapter = ContactWebsiteListAdapter(this, contactModel.websites) {}

        binding.eventList.layoutManager = LinearLayoutManager(this)
        binding.eventList.adapter = ContactEventListAdapter(this, contactModel.events)

        binding.noteList.layoutManager = LinearLayoutManager(this)
        binding.noteList.adapter = ContactDetailNoteListAdapter(this, contactModel.notes)

        binding.relationList.layoutManager = LinearLayoutManager(this)
        binding.relationList.adapter = ContactDetailRelationListAdapter(this, contactModel.relations)

        binding.addressList.layoutManager = LinearLayoutManager(this)
        binding.addressList.adapter = ContactDetailAddressListAdapter(this, contactModel.address)

        binding.numberList.layoutManager = LinearLayoutManager(this)
        val numberList = extractNumberModels(contactModel)

        if (numberList.size <= 1) {
            binding.numberList.gone()
        } else {
            binding.numberList.visible()
        }

        if (contactModel.emails.isEmpty()) {
            binding.emailList.gone()
        } else {
            binding.emailList.visible()
        }

        if (contactModel.address.isEmpty()) {
            binding.addressList.gone()
        } else {
            binding.addressList.visible()
        }

        if (contactModel.websites.isEmpty()) {
            binding.websiteList.gone()
        } else {
            binding.websiteList.visible()
        }

        if (contactModel.events.isEmpty()) {
            binding.eventList.gone()
        } else {
            binding.eventList.visible()
        }

        if (contactModel.notes.isEmpty()) {
            binding.noteList.gone()
        } else {
            binding.noteList.visible()
        }

        if (contactModel.relations.isEmpty()) {
            binding.relationList.gone()
        } else {
            binding.relationList.visible()
        }
        contactModel.workInfo?.let {
            val workInfoParts = listOfNotNull(
                it.title.takeIf { title -> title.isNotEmpty() },
                it.department.takeIf { department -> department.isNotEmpty() },
                it.company.takeIf { company -> company.isNotEmpty() }
            )
            if (workInfoParts.isNotEmpty()) {
                binding.workInfo.visible()
                binding.workInfoName.text = workInfoParts.joinToString(", ")
            } else {
                binding.workInfo.gone()
            }
        } ?: run {
            binding.workInfo.gone()
        }

        if (numberList.size > 1) {
            val filteredNumberList = numberList.filterNot { it.isPrimary == 1 }
            binding.numberList.adapter =
                ContactNumberListAdapter(this, filteredNumberList, { _, _ -> }, { _, _, _ -> })
        }
    }

    private fun extractNumberModels(contactModel: ContactDetailModel): List<NumberModelNew> {
        return contactModel.numbers
            .groupBy { it.normalizedNumber }
            .map { (number, details) ->
                val primaryDetail =
                    details.firstOrNull { it.accountType != "com.whatsapp" } ?: details.first()

                NumberModelNew(
                    id = primaryDetail.id,
                    number = number,
                    normalizerNumber = primaryDetail.normalizedNumber,
                    labelType = primaryDetail.labelType,
                    labelText = primaryDetail.labelText,
                    isWhatsApp = details.any { it.isWhatsapp },
                    isTelegram = details.any { it.accountType == "com.telegram" },
                    accountName = primaryDetail.accountName,
                    isPrimary = primaryDetail.isPrimary
                )
            }
    }

    private fun initContactDeleteDialog(contactModel: ContactDetailModel) {
        val deleteDialog = BottomSheetDialog(this)
        val deleteBinding = BottomsheetDialogRecyclerDeleteBinding.inflate(layoutInflater)
        deleteDialog.setContentView(deleteBinding.root)
        deleteDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        deleteDialog.setCancelable(true)
        deleteBinding.dec.visible()
        deleteBinding.title.text = getString(R.string.delete_permanently)
        deleteBinding.okBtn.setOnClickListener {
            deleteDialog.dismiss()
            recycleBinViewModel.deleteContact(listOf(contactModel.contact.contactId))
            finish()
        }
        deleteBinding.cancelBtn.setOnClickListener {
            deleteDialog.dismiss()
        }
        deleteDialog.show()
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

    override fun onBackPressed() {
        super.onBackPressed()
    }

}