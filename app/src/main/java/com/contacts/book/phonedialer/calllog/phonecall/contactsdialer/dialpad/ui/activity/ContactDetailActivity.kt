package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.annotation.SuppressLint
import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Intent
import android.database.Cursor
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.ContactsContract
import android.telecom.TelecomManager
import android.view.View
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.database.getStringOrNull
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.AddressEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactDetailModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.EmailEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.EventEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NoteEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NumberModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NumberModelNew
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.PhoneNumberEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.RelationsEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.WebsiteEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.WorkEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivityContactDetailBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.BottomsheetDialogRecyclerDeleteBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.PopupContactDefaultNumberBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.PopupContactDetailNumberBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.PopupContactMoreBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.PopupShareContactBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.PopupWhatsappNumberBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.ContactDetailAddressListAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.ContactDetailNoteListAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.ContactDetailRelationListAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.ContactEmailListAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.ContactEventListAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.ContactNumberListAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.ContactWebsiteListAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.DefaultNumberListAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.HistoryAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.WhatsAppListAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.ContactDetailViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_ID
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_TYPE
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.FULL_NUMBER
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.NORMAL_NUMBER
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.RAW_ID
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.checkRunTimePermission
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.copyToClipboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertEnglishLabelToAnyLanguage
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getCountryCode
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getPopup
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.removeCountryCode
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.formatEventDate
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalTypeAddressEnum
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalTypeEmailEnum
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalTypeEnum
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalTypeEvent
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalTypeRelationEnum
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.hasPermissions
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isChangeMy
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isDefaultDialer
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.showPermissionDialog
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.startCallIntent
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.visible
import com.example.contact.utils.blockContact
import com.example.contact.utils.blockContactNumber
import com.example.contact.utils.extractNumberModels
import com.example.contact.utils.isBlockContactDetail
import com.example.contact.utils.isBlockContactNumber
import com.example.contact.utils.unblockContact
import com.example.contact.utils.unblockContactNumber
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson

import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager
import java.io.File
import java.io.FileOutputStream


@AndroidEntryPoint
class ContactDetailActivity : BaseBindActivity<ActivityContactDetailBinding>() {

    private val contactViewModel: ContactDetailViewModel by viewModels()
    private lateinit var contactLauncher: ActivityResultLauncher<Intent>
    private lateinit var bgLauncher: ActivityResultLauncher<Intent>
    private lateinit var ringLauncher: ActivityResultLauncher<Intent>
    private var contactId = -1L
    private var contactRawId = -1L

    override fun getViewBinding() = ActivityContactDetailBinding.inflate(layoutInflater)

    override fun initData() {
        window.statusBarColor = ContextCompat.getColor(this, R.color.simple_back)
        val id = intent.getLongExtra(RAW_ID, -1)
        setupLauncher()
        contactViewModel.getContactDetail(id)
        lifecycleScope.launch {
            contactViewModel.contactDetailById.collectLatest {
                if (!it.isLoading) {
                    if (it.items != null) {
                        contactId = it.items.contact.contactId
                        contactRawId = it.items.contact.rawId ?: -1
                        setAllData(it.items)
                        setupScope(ArrayList(it.items.numbers.map { it.normalizedNumber }))
                    } else {
                        finish()
                    }
                }
            }
        }
    }

    private fun setupScope(normNumber: ArrayList<String>) {
        lifecycleScope.launch {
            launch {
                contactViewModel.getRecentListByNumbers(normNumber.toList())
            }
        }

        lifecycleScope.launch {
            contactViewModel.allRecentListByNumber.flowWithLifecycle(
                lifecycle, Lifecycle.State.STARTED
            ).collectLatest {
                if (!it.isLoading) {
                    if (it.items.isEmpty()) {
                        binding.txtCallHistory.gone()
                        binding.rvHistory.gone()
                        binding.txtShowMore.gone()
                    } else {
                        binding.txtCallHistory.visible()
                        binding.rvHistory.visible()
                        binding.txtShowMore.isVisible = it.items.size > 3
                    }
                    binding.rvHistory.layoutManager = LinearLayoutManager(this@ContactDetailActivity)
                    val historyAdapter = HistoryAdapter(this@ContactDetailActivity, mutableListOf(),
                        longPress = {
                        }, selectedListCallback = { _ ->
                        })
                    binding.rvHistory.adapter = historyAdapter
                    historyAdapter.updateList(it.items.take(5))
                }
            }
        }
    }

    private suspend fun setAllData(contactModel: ContactDetailModel) {
        if (hasPermissions(*CONTACT_PERMISSION)) {
            val contact = getContactDataFromCursor(contactRawId, contactId)
            if (contact == null) {
                CoroutineScope(Dispatchers.Main).launch {
                    setupData(contactModel)
                    setupClick(contactModel)
                }
            }
        } else {
            CoroutineScope(Dispatchers.Main).launch {
                setupData(contactModel)
                setupClick(contactModel)
            }
        }
    }

    private fun setupClick(contact: ContactDetailModel) {
        binding.ivBack.setOnClickListener {
            onBackPressed()
        }

        updateFav(contact)

        binding.ivStar.setOnClickListener {
            if (hasPermissions(*CONTACT_PERMISSION)) {
                contactViewModel.addRemoveFavorite(
                    contact.contact.contactId,
                    !binding.ivStar.isSelected
                )
                updateFav(contact)
            } else {
                showPermissionDialog(getString(R.string.contact_per)) {
                    checkRunTimePermission(*CONTACT_PERMISSION) {}
                }
            }
        }

//        binding.shareView.setOnClickListener {
//            openSharePopup(contact)
//        }

        binding.txtShowMore.setOnClickListener {
            startActivity(
                Intent(this, HistoryActivity::class.java)
                    .putExtra(FULL_NUMBER, ArrayList(contact.numbers.map { it.number }))
                    .putExtra(NORMAL_NUMBER, ArrayList(contact.numbers.map { it.normalizedNumber }))
            )
        }

        binding.ivEdit.setOnClickListener {
            if (hasPermissions(*CONTACT_PERMISSION)) {
                contactLauncher.launch(
                    Intent(this, AddEditContactActivity::class.java)
                        .putExtra(CONTACT_TYPE, "Edit")
                        .putExtra(CONTACT_ID, contact.contact.rawId)
                )
            } else {
                showPermissionDialog(getString(R.string.contact_per)) {
                    checkRunTimePermission(*CONTACT_PERMISSION) {}
                }
            }
        }
        binding.ivCall.setOnClickListener {
            initCall(if (contact.numbers.isEmpty()) contact.contact.number else if (contact.numbers.any { it.isPrimary == 1 }) contact.numbers.first { it.isPrimary == 1 }.number else contact.numbers.first().number)
        }
        binding.ivMessage.setOnClickListener {
            sendTextMessage(if (contact.numbers.isEmpty()) contact.contact.number else if (contact.numbers.any { it.isPrimary == 1 }) contact.numbers.first { it.isPrimary == 1 }.number else contact.numbers.first().number)
        }
        binding.ivVideoCall.setOnClickListener {
            makeAVideoCall(if (contact.numbers.isEmpty()) contact.contact.number else if (contact.numbers.any { it.isPrimary == 1 }) contact.numbers.first { it.isPrimary == 1 }.number else contact.numbers.first().number)
        }

        binding.ivMore.setOnClickListener {
            openMorePopup(contact)
        }
    }

    private fun openMorePopup(contactModel: ContactDetailModel) {
        val popupBinding = PopupContactMoreBinding.inflate(layoutInflater)
        val popupWindow = getPopup(popupBinding.root, binding.ivMore, true)
        val isBlock = isBlockContactDetail(contactModel)
        popupBinding.txtBlock.text =
            if (isBlock) getString(R.string.unblock) else getString(R.string.block)
        popupBinding.optionDelete.setOnClickListener {
            popupWindow.dismiss()
            if (hasPermissions(*CONTACT_PERMISSION)) {
                initDeleteDialog(contactModel)
            } else {
                showPermissionDialog(getString(R.string.contact_per)) {
                    checkRunTimePermission(*CONTACT_PERMISSION) {}
                }
            }
        }
        popupBinding.txtBlock.setOnClickListener {
            popupWindow.dismiss()
            if (isDefaultDialer()) {
                if (isBlock) {
                    unblockContact(contactModel) {}
                } else {
                    blockContact(contactModel) {}
                }

                updateTopBlockView(contactModel)
                binding.numberList.adapter?.notifyDataSetChanged()
            } else {
                showPermissionDialog(getString(R.string.default_per)) {
                    setPhoneDefault()
                }
            }
        }

        popupBinding.txtSetRingtone.setOnClickListener {
            popupWindow.dismiss()
            if (hasPermissions(*CONTACT_PERMISSION)) {
                launchRingtone()
            } else {
                showPermissionDialog(getString(R.string.contact_per)) {
                    checkRunTimePermission(*CONTACT_PERMISSION) {
                        launchRingtone()
                    }
                }
            }
        }

        popupBinding.txtShare.setOnClickListener {
            popupWindow.dismiss()
            openSharePopup(contactModel)
        }
    }

    private fun openSharePopup(contactModel: ContactDetailModel) {
        val popupBinding = PopupShareContactBinding.inflate(layoutInflater)
        val popupWindow = getPopup(popupBinding.root, binding.ivMore)

        popupBinding.optionVcf.setOnClickListener {
            shareVCF(contactModel)
            popupWindow.dismiss()
        }
        popupBinding.optionText.setOnClickListener {
            shareTXt(contactModel)
            popupWindow.dismiss()
        }
    }

    private fun shareVCF(contactModel: ContactDetailModel) {
        val vcfContent = createVcfContent(contactModel)
        val vcfFile = writeVcfToFile(vcfContent)

        val fileUri: Uri = FileProvider.getUriForFile(
            this, "${packageName}.provider", vcfFile
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/x-vcard"
            putExtra(Intent.EXTRA_STREAM, fileUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }

        startActivity(Intent.createChooser(shareIntent, "Share Contact"))
    }

    private fun createVcfContent(contactModel: ContactDetailModel): String {
        val numberList = extractNumberModels(contactModel)
        val vCardBuilder = StringBuilder()

        vCardBuilder.append("BEGIN:VCARD\n")
        vCardBuilder.append("VERSION:3.0\n")
        vCardBuilder.append("FN:${contactModel.contact.displayName}\n")

        for (i in numberList) {
            vCardBuilder.append("TEL;TYPE=${i.labelText}:${i.number}\n")
        }
        for (i in contactModel.events) {
            vCardBuilder.append(
                "X-ANNIVERSARY;TYPE=${getOriginalTypeEvent(i.eventType).eventType}label:${
                    formatEventDate(i.eventDate)
                }\n"
            )
        }
        for (i in contactModel.websites) {
            vCardBuilder.append("URL;TYPE=WEBSITE:${i.website}\n")
        }
        for (i in contactModel.emails) {
            vCardBuilder.append(
                "EMAIL;TYPE=${
                    getOriginalTypeEmailEnum(i.type).type
                }:${i.emailAddress}\n"
            )
        }
        for (note in contactModel.notes) {
            vCardBuilder.append("NOTE:${note.note}\n")
        }
        for (address in contactModel.address) {
            vCardBuilder.append(
                "ADR;TYPE=${getOriginalTypeAddressEnum(address.type).type}:" +
                        "${address.poBox ?: ""};" +
                        "${address.neighborhood ?: ""};" +
                        "${address.street};" +
                        "${address.city};" +
                        "${address.region};" +
                        "${address.postcode};" +
                        "${address.country}\n"
            )
        }

        for (relation in contactModel.relations) {
            vCardBuilder.append("X-RELATIONSHIP;TYPE=${relation.type}:${relation.name}\n")
        }

        contactModel.workInfo?.let { work ->
            vCardBuilder.append("ORG:${work.company};${work.department}\n")
            vCardBuilder.append("TITLE:${work.title}\n")
        }

        vCardBuilder.append("END:VCARD\n")

        return vCardBuilder.toString()
    }

    private fun writeVcfToFile(vcfContent: String): File {
        val vcfFile = File(getExternalFilesDir(null), "contact.vcf")
        FileOutputStream(vcfFile).use {
            it.write(vcfContent.toByteArray())
        }
        return vcfFile
    }

    private fun shareTXt(contactModel: ContactDetailModel) {
        val numberList = extractNumberModels(contactModel)

        val name = "[Name] ${contactModel.contact.displayName}"

        val numberListTxt = numberList.joinToString("\n") { "[${it.labelText}] ${it.number}" }

        val emailTxt =
            if (contactModel.emails.isNotEmpty()) contactModel.emails.joinToString("\n") {
                "[${getOriginalTypeEmailEnum(it.type).type}] ${it.emailAddress}"
            } else ""

        val websiteTxt =
            if (contactModel.websites.isNotEmpty()) contactModel.websites.joinToString("\n") { "[Website] ${it.website}" } else ""

        val eventTxt =
            if (contactModel.events.isNotEmpty()) contactModel.events.joinToString("\n") {
                "[${getOriginalTypeEvent(it.eventType).eventType}] ${
                    formatEventDate(it.eventDate)
                }"
            } else ""

        val noteTxt =
            if (contactModel.notes.isNotEmpty()) contactModel.notes.joinToString("\n") { "[Note] ${it.note}" } else ""

        val workTxt = contactModel.workInfo?.let { work ->
            listOfNotNull(
                "[Company] ${work.company}",
                "[Department] ${work.department}".takeIf { work.department.isNotEmpty() },
                "[Title] ${work.title}".takeIf { work.title.isNotEmpty() }
            ).joinToString("\n")
        } ?: ""

        val relationTxt =
            if (contactModel.relations.isNotEmpty()) contactModel.relations.joinToString("\n") {
                "[${getOriginalTypeRelationEnum(it.type).type}] ${it.name}"
            } else ""

        val addressTxt =
            if (contactModel.address.isNotEmpty()) contactModel.address.joinToString("\n") {
                buildString {
                    append("[Address] ${it.street}, ${it.city}, ${it.region}, ${it.country}, ${it.postcode}")
                    if (it.poBox.isNotEmpty()) append(" (PoBox: ${it.poBox})")
                    if (it.neighborhood.isNotEmpty()) append(" (Neighborhood: ${it.neighborhood})")
                }
            } else ""

        val shareString = listOf(
            name, numberListTxt, emailTxt, websiteTxt,
            eventTxt, noteTxt, workTxt, relationTxt, addressTxt
        ).filter { it.isNotEmpty() }.joinToString("\n")

        val sendIntent = Intent()
        sendIntent.action = Intent.ACTION_SEND
        sendIntent.putExtra(Intent.EXTRA_TEXT, shareString)
        sendIntent.type = "text/plain"
        sendIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(sendIntent)
    }

    private fun launchRingtone() {
        val currentRingtoneUri = getCurrentRingtoneUri(contactId)
        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_RINGTONE)
            putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Select Ringtone")
            putExtra(
                RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, currentRingtoneUri
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            )
        }
        ringLauncher.launch(intent)
    }

    private fun initDeleteDialog(contactModel: ContactDetailModel) {
        val deleteDialog = BottomSheetDialog(this, R.style.BottomSheetDialog)
        val deleteBinding = BottomsheetDialogRecyclerDeleteBinding.inflate(layoutInflater)
        deleteDialog.setContentView(deleteBinding.root)
        deleteDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        deleteDialog.setCancelable(true)

        if (SharedPref.showRecyclerList) {
            deleteBinding.title.text = getString(R.string.move_to_recycler_bin)
            deleteBinding.dec.gone()
        } else {
            deleteBinding.dec.visible()
            deleteBinding.title.text = getString(R.string.delete_permanently)
        }

        deleteBinding.okBtn.text = if (SharedPref.showRecyclerList) {
            getString(R.string.move_to_recycler)
        } else getString(R.string.delete)

        deleteBinding.okBtn.setOnClickListener {
            deleteDialog.dismiss()
            deleteContact(contactModel)
        }
        deleteBinding.cancelBtn.setOnClickListener {
            deleteDialog.dismiss()
        }
        deleteDialog.show()
    }

    private fun deleteContact(contactModel: ContactDetailModel) {
        CoroutineScope(Dispatchers.IO).launch {
            if (SharedPref.showRecyclerList) {
                contactViewModel.insertAll(listOf(contactModel.contact.contactId))
            }
            contactViewModel.deleteContactList(listOf(contactModel.contact.contactId))
        }
    }

    private fun updateFav(contact: ContactDetailModel) {
        if (hasPermissions(*CONTACT_PERMISSION)) {
            binding.ivStar.isSelected = contactViewModel.isFavorite(contact.contact.contactId)
        } else {
            binding.ivStar.isSelected = contact.contact.starred == 1
        }
    }

    private fun setupData(contactModel: ContactDetailModel) {
        binding.txtName.text = contactModel.contact.displayName
        updateTopBlockView(contactModel)
        setupAllList(contactModel)
    }

    private fun updateTopBlockView(contactModel: ContactDetailModel) {
        var popupNumber = ""
        var phoneId = -1L

        if (contactModel.numbers.isNotEmpty()) {
            if (contactModel.numbers.any { it.isPrimary == 1 }) {
                val number = contactModel.numbers.first { it.isPrimary == 1 }
                binding.txtLabel.text = convertEnglishLabelToAnyLanguage(
                    this, getOriginalTypeEnum(number.labelType).phoneType
                )
                popupNumber = number.number
                phoneId = number.id
                binding.txtNumber.text =
                    String.format(getString(R.string.number_format), number.number)
            } else {
                binding.txtLabel.text = convertEnglishLabelToAnyLanguage(
                    this, getOriginalTypeEnum(contactModel.numbers.first().labelType).phoneType
                )
                popupNumber = contactModel.numbers.first().number
                phoneId = contactModel.numbers.first().id
                binding.txtNumber.text = String.format(
                    getString(
                        R.string.number_format
                    ),
                    contactModel.numbers.first().number
                )
            }
        } else {
            binding.txtLabel.text = convertEnglishLabelToAnyLanguage(
                this, getOriginalTypeEnum(contactModel.contact.labelType).phoneType
            )
            popupNumber = contactModel.contact.number
            phoneId = -1L
            binding.txtNumber.text =
                String.format(getString(R.string.number_format), contactModel.contact.number)
        }

        binding.txtNumber.setOnLongClickListener {
            openNumberPopup(contactModel, popupNumber.removeCountryCode(), phoneId, it)
            true
        }

        if (isBlockContactNumber(popupNumber.removeCountryCode())) {
            binding.blockNoIcon.visible()
        } else {
            binding.blockNoIcon.gone()
        }
    }

    private fun openNumberPopup(
        contactModel: ContactDetailModel, number: String, phoneId: Long, view: View, type: Int = 0,
    ) {
        val popupBinding = PopupContactDetailNumberBinding.inflate(layoutInflater)
        val popupWindow = getPopup(popupBinding.root, view)
        popupBinding.number.text = String.format(getString(R.string.number_format), number)
        popupBinding.copyOption.setOnClickListener {
            popupWindow.dismiss()
            copyToClipboard(number)
        }
        if (type == 1) {
            popupBinding.defaultOption.visible()
        } else {
            popupBinding.defaultOption.gone()
        }
        popupBinding.blockOption.text =
            if (isBlockContactNumber(number)) getString(R.string.unblock) else getString(R.string.block_single_number)
        popupBinding.blockOption.setOnClickListener {
            popupWindow.dismiss()
            if (isBlockContactNumber(number)) {
                unblockContactNumber(number) {}
            } else {
                blockContactNumber(number) {}
            }
            if (type == 1) {
                binding.numberList.adapter?.notifyDataSetChanged()
            } else {
                updateTopBlockView(contactModel)
            }
        }
        popupBinding.defaultOption.setOnClickListener {
            popupWindow.dismiss()
            if (hasPermissions(*CONTACT_PERMISSION)) {
                contactViewModel.setDefaultPhoneNumber(phoneId)
                CoroutineScope(Dispatchers.IO).launch {
                    delay(100)
                    setAllData(contactModel)
                }
            } else {
                showPermissionDialog(getString(R.string.contact_per)) {
                    checkRunTimePermission(*CONTACT_PERMISSION) {
                        contactViewModel.setDefaultPhoneNumber(phoneId)
                        CoroutineScope(Dispatchers.IO).launch {
                            delay(100)
                            setAllData(contactModel)
                        }
                    }
                }
            }
        }
    }

    private fun setupAllList(contactModel: ContactDetailModel) {
        binding.emailList.layoutManager = LinearLayoutManager(this)
        binding.emailList.adapter = ContactEmailListAdapter(this, contactModel.emails) {
            sendEmail(it)
        }

        binding.websiteList.layoutManager = LinearLayoutManager(this)
        binding.websiteList.adapter = ContactWebsiteListAdapter(this, contactModel.websites) {
            openWebsite(it)
        }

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
            binding.numberArrow.visible()
            val popupNumber = if (contactModel.numbers.isNotEmpty()) {
                if (contactModel.numbers.any { it.isPrimary == 1 }) {
                    val number = contactModel.numbers.first { it.isPrimary == 1 }
                    number.number
                } else {
                    contactModel.numbers.first().number
                }
            } else {
                contactModel.contact.number
            }

            val filteredNumberList =
                numberList.filterNot { it.isPrimary == 1 || it.number == popupNumber.removeCountryCode() || it.normalizerNumber == popupNumber.removeCountryCode() }
            binding.numberList.adapter =
                ContactNumberListAdapter(this, filteredNumberList, { numberModel, position ->
                    when (position) {
                        1 -> initCall(numberModel.number)
                        2 -> sendTextMessage(numberModel.number)
                        3 -> makeAVideoCall(numberModel.number)
                    }
                }, pressBack = { number, id, view ->
                    openNumberPopup(contactModel, number, id, view, 1)
                })
        } else {
            binding.numberArrow.gone()
        }

        binding.numberArrow.setOnClickListener {
            openDefaultPopup(contactModel, numberList)
        }

        val whatsappList = numberList.filter { it.isWhatsApp }
        if (whatsappList.isEmpty()) {
            binding.clWhatsApp.gone()
        } else {
            binding.clWhatsApp.visible()
            binding.clWhatsApp.setOnClickListener {
                if (whatsappList.size == 1) {
                    sendWhatsAppMessage(whatsappList[0].number)
                } else {
                    openWhatsappPopup(whatsappList)
                }
            }
        }
    }

    private fun openDefaultPopup(contactModel: ContactDetailModel, numberList: List<NumberModelNew>) {
        val popupBinding = PopupContactDefaultNumberBinding.inflate(layoutInflater)
        val popupWindow = getPopup(popupBinding.root, binding.label)
        popupBinding.NumberLabelList.layoutManager = LinearLayoutManager(this)
        popupBinding.NumberLabelList.adapter =
            DefaultNumberListAdapter(this, numberList) { numberModel ->
                popupWindow.dismiss()
                if (hasPermissions(*CONTACT_PERMISSION)) {
                    contactViewModel.setDefaultPhoneNumber(numberModel.id)
                    CoroutineScope(Dispatchers.IO).launch {
                        delay(100)
                        setAllData(contactModel)
                    }
                } else {
                    showPermissionDialog(getString(R.string.contact_per)) {
                        checkRunTimePermission(*CONTACT_PERMISSION) {
                            contactViewModel.setDefaultPhoneNumber(numberModel.id)
                            CoroutineScope(Dispatchers.IO).launch {
                                delay(100)
                                setAllData(contactModel)
                            }
                        }
                    }
                }
            }
    }

    private fun setupLauncher() {
        contactLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            }

        bgLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            }

        ringLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                if (it.resultCode == RESULT_OK) {
                    val ringtoneUri: Uri? =
                        it.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
                    if (ringtoneUri != null) {
                        val contactUri = getContactUriById(contactId)
                        val values = ContentValues().apply {
                            put(ContactsContract.Contacts.CUSTOM_RINGTONE, ringtoneUri.toString())
                        }
                        contentResolver.update(contactUri, values, null, null)
                    }
                }
            }
    }

    private fun getContactUriById(contactId: Long): Uri {
        return Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_URI, contactId.toString())
    }

    private fun getCurrentRingtoneUri(contactId: Long): Uri? {
        val contactUri = getContactUriById(contactId)
        val projection = arrayOf(ContactsContract.Contacts.CUSTOM_RINGTONE)

        contentResolver.query(contactUri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val ringtoneUri =
                    cursor.getString(cursor.getColumnIndexOrThrow(ContactsContract.Contacts.CUSTOM_RINGTONE))
                return if (!ringtoneUri.isNullOrEmpty()) Uri.parse(ringtoneUri) else null
            }
        }
        return null
    }

    private suspend fun getContactDataFromCursor(contactRawId: Long, contactId: Long): ContactDetailModel? =
        withContext(Dispatchers.IO) {
            var contact: ContactDetailModel? = null
            if (contactRawId != -1L) {
                isChangeMy = true
                val contactJob = async { getContactsFromRawId(contactRawId) }
                val numberJob = async { getContactsPhoneNumberRawId(contactRawId, contactId) }
                val emailJob = async { getContactEmailRawId(contactRawId) }
                val websiteJob = async { getContactWebsiteRawId(contactRawId) }
                val eventJob = async { getContactEventRawId(contactRawId) }
                val noteJob = async { getContactNoteRawId(contactRawId) }
                val relationJob = async { getContactRelationShipRawId(contactRawId) }
                val workInfoJob = async { getContactWorkInfoRawId(contactRawId) }
                val addressJob = async { getContactAddressRawId(contactRawId) }

                val contacts = contactJob.await()
                val numbers = numberJob.await()
                val emails = emailJob.await()
                val websites = websiteJob.await()
                val events = eventJob.await()
                val notes = noteJob.await()
                val relation = relationJob.await()
                val workInfo = workInfoJob.await()
                val address = addressJob.await()

                contacts?.let {
                    contact = ContactDetailModel(
                        contact = it, conicalNames = null, numbers = numbers,
                        emails = emails, websites = websites, events = events,
                        notes = notes, relations = relation, workInfo = workInfo, address = address
                    )

                    contact?.let { contactModel ->
                        CoroutineScope(Dispatchers.Main).launch {
                            setupData(contactModel)
                            setupClick(contactModel)
                            CoroutineScope(Dispatchers.IO).launch {
                                launch {
                                    contactViewModel.insertAllNumbers(numbers)
                                }
                                launch {
                                    val oldList = contactViewModel.getEmailListRaw(contactRawId)
                                    val newToInsert = emails.filter { newIds ->
                                        oldList.none { oldIds ->
                                            oldIds.id == newIds.id
                                                    && oldIds.emailAddress == newIds.emailAddress
                                                    && oldIds.type == newIds.type
                                        }
                                    }

                                    val oldToDelete = oldList.filter { existingIds ->
                                        emails.none { oldIds ->
                                            oldIds.id == existingIds.id
                                                    && oldIds.emailAddress == existingIds.emailAddress
                                                    && oldIds.type == existingIds.type
                                        }
                                    }
                                    contactViewModel.deleteEmailList(oldToDelete.map { deleteIds -> deleteIds.id })
                                    contactViewModel.insertAllEmail(newToInsert)
                                }
                                launch {
                                    val oldList = contactViewModel.getEventListRaw(contactRawId)

                                    val newToInsert = events.filter { newIds ->
                                        oldList.none { oldIds ->
                                            oldIds.id == newIds.id
                                                    && oldIds.eventType == newIds.eventType
                                                    && oldIds.eventDate == newIds.eventDate
                                        }
                                    }
                                    val oldToDelete = oldList.filter { existingIds ->
                                        events.none { oldIds ->
                                            oldIds.id == existingIds.id
                                                    && oldIds.eventType == existingIds.eventType
                                                    && oldIds.eventDate == existingIds.eventDate
                                        }
                                    }
                                    contactViewModel.deleteEventList(oldToDelete.map { deleteIds -> deleteIds.id })
                                    contactViewModel.insertAllEvent(newToInsert)
                                }
                                launch {
                                    val oldNotesList = contactViewModel.getNoteListRaw(contactRawId)

                                    val noteToInsert = notes.filter { newNote ->
                                        oldNotesList.none { oldIds ->
                                            oldIds.id == newNote.id
                                                    && oldIds.note == newNote.note
                                        }
                                    }
                                    val notesToDelete = oldNotesList.filter { existingNotes ->
                                        notes.none { oldIds ->
                                            oldIds.id == existingNotes.id
                                                    && oldIds.note == existingNotes.note
                                        }
                                    }
                                    contactViewModel.deleteNoteList(notesToDelete.map { deleteIds -> deleteIds.id })
                                    contactViewModel.insertAllNote(noteToInsert)
                                }

                                launch {
                                    val oldList = contactViewModel.getWebsitesListRaw(contactRawId)

                                    val websitesToInsert = websites.filter { newIds ->
                                        oldList.none { oldIds ->
                                            oldIds.id == newIds.id
                                                    && oldIds.website == newIds.website
                                        }
                                    }
                                    val websitesToDelete = oldList.filter { existingIds ->
                                        websites.none { oldIds ->
                                            oldIds.id == existingIds.id
                                                    && oldIds.website == existingIds.website
                                        }
                                    }
                                    contactViewModel.deleteWebsites(websitesToDelete.map { deleteIds -> deleteIds.id })
                                    contactViewModel.insertAllWebsite(websitesToInsert)
                                }
                                launch {
                                    val oldList = contactViewModel.getRelationListRaw(contactRawId)

                                    val relationShipsToInsert = relation.filter { newNote ->
                                        oldList.none { oldIds ->
                                            oldIds.id == newNote.id
                                                    && oldIds.name == newNote.name
                                                    && oldIds.type == newNote.type
                                        }
                                    }
                                    val relationShipsToDelete = oldList.filter { existingNotes ->
                                        relation.none { oldIds ->
                                            oldIds.id == existingNotes.id
                                                    && oldIds.name == existingNotes.name
                                                    && oldIds.type == existingNotes.type
                                        }
                                    }
                                    contactViewModel.deleteRelationsList(relationShipsToDelete.map { deleteIds -> deleteIds.id })
                                    contactViewModel.insertAllRelation(relationShipsToInsert)
                                }
                                launch {
                                    val oldList = contactViewModel.getWorkInfoListRaw(contactRawId)
                                    val newWorkInfoList =
                                        if (workInfo == null) listOf() else listOf(
                                            workInfo
                                        )

                                    val workInfoToInsert = newWorkInfoList.filter { newNote ->
                                        oldList.none { oldIds ->
                                            oldIds.company == newNote.company
                                                    && oldIds.title == newNote.title
                                                    && oldIds.department == newNote.department
                                        }
                                    }
                                    val workInfoToDelete = oldList.filter { existingNotes ->
                                        newWorkInfoList.none { oldIds ->
                                            oldIds.company == existingNotes.company
                                                    && oldIds.title == existingNotes.title
                                                    && oldIds.department == existingNotes.department
                                        }
                                    }
                                    contactViewModel.deleteWorkInfo(workInfoToDelete.map { deleteIds -> deleteIds.rawId })
                                    contactViewModel.insertAllWorkInfo(workInfoToInsert)
                                }
                                launch {
                                    val oldList = contactViewModel.getAddressListRaw(contactRawId)

                                    val addressToInsert = address.filter { newNote ->
                                        oldList.none { oldIds ->
                                            oldIds.id == newNote.id
                                                    && oldIds.street == newNote.street
                                                    && oldIds.city == newNote.city
                                                    && oldIds.region == newNote.region
                                                    && oldIds.postcode == newNote.postcode
                                                    && oldIds.country == newNote.country
                                                    && oldIds.formattedAddress == newNote.formattedAddress
                                                    && oldIds.type == newNote.type
                                        }
                                    }
                                    val addressToDelete = oldList.filter { existingNotes ->
                                        address.none { oldIds ->
                                            oldIds.id == existingNotes.id
                                                    && oldIds.street == existingNotes.street
                                                    && oldIds.city == existingNotes.city
                                                    && oldIds.region == existingNotes.region
                                                    && oldIds.postcode == existingNotes.postcode
                                                    && oldIds.country == existingNotes.country
                                                    && oldIds.formattedAddress == existingNotes.formattedAddress
                                                    && oldIds.type == existingNotes.type
                                        }
                                    }
                                    contactViewModel.deleteAddressList(addressToDelete.map { deleteIds -> deleteIds.id })
                                    contactViewModel.insertAllAddress(addressToInsert)
                                }
                            }
                        }
                    }
                }
            }
            isChangeMy = false
            return@withContext contact
        }

    private fun initCall(number: String) {
        if (number.isNotEmpty()) {
            if (isDefaultDialer()) {
                if (number.isNotEmpty()) {
                    SharedPref.lastNumber = number
                    startCallIntent(number)
                }
            } else {
                setPhoneDefault()
            }
        }
    }

    private fun sendTextMessage(phoneNumbers: String) {
        val intent = Intent(Intent.ACTION_SENDTO)
        intent.data = Uri.fromParts("smsto", phoneNumbers, null)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.no_app_found, Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            try {
                val chooser = Intent.createChooser(intent, "Choose App")
                startActivity(chooser)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            e.printStackTrace()
        }
    }

    private fun makeAVideoCall(phoneNumbers: String) {
        try {
            val intent = Intent("com.android.phone.videocall")
            intent.data = Uri.parse("tel:$phoneNumbers")
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            if (intent.resolveActivity(packageManager) != null) {
                startActivity(intent)
            } else {
                val intentVideo = Intent()
                intentVideo.setPackage("com.google.android.apps.tachyon")
                intentVideo.action = "com.google.android.apps.tachyon.action.CALL"
                intentVideo.data = Uri.parse("tel:$phoneNumbers")
                intentVideo.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intentVideo)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            sendWhatsAppMessage1(phoneNumbers)
        }
    }

    private fun sendWhatsAppMessage1(phoneNumber: String) {
        try {
            val uri = Uri.parse(
                "https://api.whatsapp.com/send?phone=${
                    getCountryCode(phoneNumber)
                }"
            )
            val intent = Intent(Intent.ACTION_VIEW, uri)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, getString(R.string.no_app_found), Toast.LENGTH_SHORT).show()
        }
    }

    private fun sendEmail(emailAddress: String) {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$emailAddress")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.no_email_found), Toast.LENGTH_SHORT).show()
        }
    }

    private fun openWebsite(website: String) {
        val url = if (!website.startsWith("http://") && !website.startsWith("https://")) {
            "https://$website"
        } else {
            website
        }
        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse(url)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.no_web_found), Toast.LENGTH_SHORT).show()
        }
    }

    private fun openWhatsappPopup(whatsappList: List<NumberModelNew>) {
        val popupBinding = PopupWhatsappNumberBinding.inflate(layoutInflater)
        val popupWindow = getPopup(popupBinding.root, binding.ivWhatsapp)
        popupBinding.whatsappNumberList.layoutManager = LinearLayoutManager(this)
        popupBinding.whatsappNumberList.adapter =
            WhatsAppListAdapter(this, whatsappList) { numberModel ->
                popupWindow.dismiss()
                sendWhatsAppMessage(numberModel.number)
            }
    }

    private fun sendWhatsAppMessage(phoneNumber: String) {
        try {
            val uri = Uri.parse(
                "https://api.whatsapp.com/send?phone=${
                    getCountryCode(phoneNumber)
                }"
            )

            val intent = Intent(Intent.ACTION_VIEW, uri)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, getString(R.string.whatsapp_not_found), Toast.LENGTH_SHORT).show()
        }
    }

    private fun setPhoneDefault() {
        if (getSystemService(TelecomManager::class.java).defaultDialerPackage != packageName) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val rm: RoleManager =
                        getSystemService(ROLE_SERVICE) as RoleManager
                    if (rm.isRoleAvailable(RoleManager.ROLE_DIALER) && !rm.isRoleHeld(RoleManager.ROLE_DIALER)) {
                        val intent = rm.createRequestRoleIntent(RoleManager.ROLE_DIALER)
                        contactLauncher.launch(intent)
                    }
                } else {
                    contactLauncher.launch(Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).apply {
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

    @SuppressLint("Range")
    private suspend fun getContactsFromRawId(contactRawId: Long): ContactEntity? =
        withContext(Dispatchers.IO) {
            var contactEntity: ContactEntity? = null
            val sortOrder =
                ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME_PRIMARY + " ASC"
            val selection = "${ContactsContract.CommonDataKinds.Phone.RAW_CONTACT_ID} = ?"
            val selectionArgs = arrayOf(contactRawId.toString())

            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.RAW_CONTACT_ID,
                ContactsContract.RawContacts.CONTACT_ID,
                ContactsContract.RawContacts.ACCOUNT_TYPE,
                ContactsContract.RawContacts.ACCOUNT_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.NORMALIZED_NUMBER,
                ContactsContract.CommonDataKinds.Phone.TYPE,
                ContactsContract.Contacts.DISPLAY_NAME,
                ContactsContract.Contacts.DISPLAY_NAME_ALTERNATIVE,
                ContactsContract.CommonDataKinds.Phone.TYPE,
                ContactsContract.CommonDataKinds.Phone.LABEL,
                ContactsContract.CommonDataKinds.Photo.PHOTO_URI,
                ContactsContract.CommonDataKinds.Phone.STARRED,
                ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY,
            )
            val phoneCursor: Cursor? = contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                sortOrder
            )
            if (phoneCursor != null && phoneCursor.count > 0) {
                if (phoneCursor.moveToNext()) {
                    val accountType: String =
                        phoneCursor.getStringOrNull(phoneCursor.getColumnIndex(ContactsContract.RawContacts.ACCOUNT_TYPE))
                            .toString()
                    val accountName = phoneCursor.getStringOrNull(
                        phoneCursor.getColumnIndex(
                            ContactsContract.RawContacts.ACCOUNT_NAME
                        )
                    )
                    if (accountType.contains("whatsapp", ignoreCase = true)
                        || accountType.contains("telegram", ignoreCase = true)
                        || accountType.contains(
                            "com.google.android.apps.tachyon", ignoreCase = true
                        )
                    ) {
                    } else {
                        val rawId: Long =
                            phoneCursor.getLong(
                                phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.RAW_CONTACT_ID)
                            )

                        val contactId = phoneCursor.getString(
                            phoneCursor.getColumnIndex(ContactsContract.RawContacts.CONTACT_ID)
                        )

                        val displayName: String = phoneCursor.getString(
                            phoneCursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
                        )
                        val displayAlternativeName: String = phoneCursor.getString(
                            phoneCursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME_ALTERNATIVE)
                        )
                        val labelType = phoneCursor.getInt(
                            phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.TYPE)
                        )
                        val photoUri: String? =
                            phoneCursor.getStringOrNull(phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.PHOTO_URI))
                        val starred: Int = phoneCursor.getInt(
                            phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.STARRED)
                        )
                        val lookupKey: String = phoneCursor.getString(
                            phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.LOOKUP_KEY)
                        )
                        val number = phoneCursor.getStringOrNull(
                            phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                        ).orEmpty().replace("tel:", "")
                        val normalizedNumber = number.removeCountryCode()
                        contactEntity = ContactEntity(
                            rawId = rawId,
                            contactId = contactId.toLong(),
                            accountType = accountType,
                            accountName = accountName ?: "Phone Storage",
                            displayName = displayName,
                            number = number,
                            normalizedNumber = normalizedNumber,
                            labelType = labelType,
                            displayAlternativeName = displayAlternativeName,
                            photoUri = photoUri ?: "",
                            starred = starred,
                            lookupKey = lookupKey,
                            deleteDate = 0L,
                            isDeleted = 0,
                        )
                    }
                }
                phoneCursor.close()
            }
            return@withContext contactEntity
        }

    @SuppressLint("Range")
    private suspend fun getContactsPhoneNumberRawId(contactRawId: Long, contactId: Long): List<PhoneNumberEntity> =
        withContext(Dispatchers.IO) {
            val sortOrder =
                ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME_PRIMARY + " ASC"
            val contactsNumberMap: ArrayList<PhoneNumberEntity> = arrayListOf()
            val selection = if (contactId != -1L) {
                "${ContactsContract.RawContacts.CONTACT_ID} = ?"
            }else{
                "${ContactsContract.CommonDataKinds.Phone.RAW_CONTACT_ID} = ?"
            }

            val selectionArgs = if (contactId != -1L) {
                arrayOf(contactId.toString())
            } else {
                arrayOf(contactRawId.toString())
            }


            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.RAW_CONTACT_ID,
                ContactsContract.RawContacts.ACCOUNT_TYPE,
                ContactsContract.RawContacts.ACCOUNT_NAME,
                ContactsContract.CommonDataKinds.Phone._ID,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
                ContactsContract.CommonDataKinds.Phone.IS_PRIMARY,
                ContactsContract.CommonDataKinds.Phone.TYPE,
                ContactsContract.CommonDataKinds.Phone.LABEL,
            )

            val phoneCursor: Cursor? = contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                sortOrder
            )
            val contactsNumberList: ArrayList<PhoneNumberEntity> = arrayListOf()
            if (phoneCursor != null && phoneCursor.count > 0) {
                while (phoneCursor.moveToNext()) {
                    val accountType: String = phoneCursor.getStringOrNull(
                        phoneCursor.getColumnIndex(ContactsContract.RawContacts.ACCOUNT_TYPE)
                    ).toString()
                    val accountName = phoneCursor.getStringOrNull(
                        phoneCursor.getColumnIndex(ContactsContract.RawContacts.ACCOUNT_NAME)
                    ) ?: "Phone Storage"

                    val rawId = phoneCursor.getLong(
                        phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.RAW_CONTACT_ID)
                    )

                    val number = phoneCursor.getStringOrNull(
                        phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    ).orEmpty().replace("tel:", "")

                    if (number.isNotBlank()) {

                        val isWhatsAppAccount = accountType.contains("whatsapp", ignoreCase = true)
                        val id = phoneCursor.getLong(
                            phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone._ID)
                        )
                        val labelType = phoneCursor.getInt(
                            phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.TYPE)
                        )
                        val isPrimary = phoneCursor.getInt(
                            phoneCursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.IS_PRIMARY)
                        )
                        val labelText =
                            phoneCursor.getStringOrNull(
                                phoneCursor.getColumnIndex(
                                    ContactsContract.CommonDataKinds.Phone.LABEL
                                )
                            ) ?: getOriginalTypeEnum(labelType).phoneType
                        val normalizedNumber = number.removeCountryCode()
                        val phoneEntity = PhoneNumberEntity(
                            id = id,
                            rawId = rawId,
                            number = number,
                            normalizedNumber = normalizedNumber,
                            accountType = if (accountName.matches("[0-9]+".toRegex())) "phone" else accountType,
                            accountName = if (accountName.matches("[0-9]+".toRegex())) "Phone Storage" else accountName,
                            labelType = labelType,
                            labelText = labelText,
                            isWhatsapp = isWhatsAppAccount,
                            isPrimary = isPrimary
                        )
                        contactsNumberList.add(phoneEntity)
                    }
                }
                phoneCursor.close()
                val groupedContacts = contactsNumberList.groupBy { it.normalizedNumber }

                groupedContacts.forEach { (_, contacts) ->
                    val groupedByRawId = contacts.groupBy { it.rawId }
                    groupedByRawId.forEach { (_, contactsWithSameRawId) ->
                        val phoneStorageEntry = contactsWithSameRawId.find {
                            it.accountType.contains("phone", ignoreCase = true)
                                    || it.accountType.contains("local", ignoreCase = true)
                                    || it.accountType.contains("gmail", ignoreCase = true)
                                    || it.accountName.contains("gmail", ignoreCase = true)
                                    || it.accountName.contains("Phone Storage", ignoreCase = true)
                                    || it.accountName.contains("SIM", ignoreCase = true)
                        }

                        if (phoneStorageEntry != null) {
                            val hasWhatsAppAccount =
                                contacts.any {
                                    it.accountType.contains("whatsapp", ignoreCase = true)
                                }

                            phoneStorageEntry.isWhatsapp = hasWhatsAppAccount
                            contactsNumberMap.add(phoneStorageEntry)
                        }
                    }
                }
            }
            return@withContext contactsNumberMap
        }

    @SuppressLint("Range")
    private suspend fun getContactEmailRawId(contactRawId: Long): List<EmailEntity> =
        withContext(Dispatchers.IO) {
            val newEmailList = arrayListOf<EmailEntity>()

            val projectionE = arrayOf(
                ContactsContract.CommonDataKinds.Email.CONTACT_ID,
                ContactsContract.CommonDataKinds.Email._ID,
                ContactsContract.CommonDataKinds.Email.RAW_CONTACT_ID,
                ContactsContract.CommonDataKinds.Email.DATA1,
                ContactsContract.CommonDataKinds.Email.DATA2,
                ContactsContract.CommonDataKinds.Email.DATA3
            )

            val selection =
                ("${ContactsContract.Data.MIMETYPE} = ? AND ${ContactsContract.CommonDataKinds.Email.RAW_CONTACT_ID} = ?")
            val selectionArgs = arrayOf(
                ContactsContract.CommonDataKinds.Email.CONTENT_ITEM_TYPE,
                contactRawId.toString()
            )
            val cursor = contentResolver.query(
                ContactsContract.CommonDataKinds.Email.CONTENT_URI,
                projectionE,
                selection,
                selectionArgs,
                null
            )

            cursor?.use {
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Email._ID)
                    )

                    val rawId = cursor.getLong(
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Email.RAW_CONTACT_ID)
                    )

                    val emailAddress = cursor.getString(
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Email.DATA1)
                    ) ?: ""
                    val type = cursor.getInt(
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Email.DATA2)
                    )
                    val label = cursor.getString(
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Email.DATA3)
                    ) ?: ""

                    if (emailAddress.isNotEmpty()) {
                        newEmailList.add(
                            EmailEntity(
                                id = id, rawId = rawId, emailAddress = emailAddress,
                                type = type, label = label,
                            )
                        )
                    }
                }
            }
            return@withContext newEmailList
        }

    @SuppressLint("Range")
    private suspend fun getContactEventRawId(contactRawId: Long): List<EventEntity> =
        withContext(Dispatchers.IO) {
            val eventList = arrayListOf<EventEntity>()
            val projectionE = arrayOf(
                ContactsContract.CommonDataKinds.Event._ID,
                ContactsContract.CommonDataKinds.Event.RAW_CONTACT_ID,
                ContactsContract.CommonDataKinds.Event.START_DATE,
                ContactsContract.CommonDataKinds.Event.TYPE
            )

            val selection =
                ("${ContactsContract.Data.MIMETYPE} = ? AND ${ContactsContract.CommonDataKinds.Event.RAW_CONTACT_ID} = ?")
            val selectionArgs = arrayOf(
                ContactsContract.CommonDataKinds.Event.CONTENT_ITEM_TYPE,
                contactRawId.toString()
            )
            val cursor = contentResolver.query(
                ContactsContract.Data.CONTENT_URI,
                projectionE,
                selection,
                selectionArgs,
                null
            )
            cursor?.use {
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Event._ID)
                    )

                    val rawId = cursor.getLong(
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Event.RAW_CONTACT_ID)
                    )

                    val eventDate = cursor.getString(
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Event.START_DATE)
                    ) ?: ""
                    val eventType = cursor.getInt(
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Event.TYPE)
                    )
                    if (eventDate.isNotEmpty()) {
                        eventList.add(
                            EventEntity(
                                id = id, rawId = rawId,
                                eventDate = eventDate, eventType = eventType
                            )
                        )
                    }
                }
            }
            return@withContext eventList
        }

    @SuppressLint("Range")
    private suspend fun getContactNoteRawId(contactRawId: Long): List<NoteEntity> =
        withContext(Dispatchers.IO) {
            val noteList = arrayListOf<NoteEntity>()
            val projectionE = arrayOf(
                ContactsContract.CommonDataKinds.Note._ID,
                ContactsContract.CommonDataKinds.Note.RAW_CONTACT_ID,
                ContactsContract.CommonDataKinds.Note.NOTE
            )

            val selection =
                ("${ContactsContract.Data.MIMETYPE} = ? AND ${ContactsContract.CommonDataKinds.Note.RAW_CONTACT_ID} = ?")
            val selectionArgs = arrayOf(
                ContactsContract.CommonDataKinds.Note.CONTENT_ITEM_TYPE,
                contactRawId.toString()
            )
            val cursor = contentResolver.query(
                ContactsContract.Data.CONTENT_URI,
                projectionE,
                selection,
                selectionArgs,
                null
            )
            cursor?.use {
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Note._ID)
                    )
                    val rawId = cursor.getLong(
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Note.RAW_CONTACT_ID)
                    )

                    val note = cursor.getString(
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Note.NOTE)
                    ) ?: ""

                    if (note.isNotEmpty()) {
                        noteList.add(
                            NoteEntity(id = id, rawId = rawId, note = note)
                        )
                    }
                }
            }
            return@withContext noteList
        }

    @SuppressLint("Range")
    private suspend fun getContactWebsiteRawId(contactRawId: Long): List<WebsiteEntity> =
        withContext(Dispatchers.IO) {
            val websiteList = arrayListOf<WebsiteEntity>()
            val projectionE = arrayOf(
                ContactsContract.CommonDataKinds.Website._ID,
                ContactsContract.CommonDataKinds.Website.RAW_CONTACT_ID,
                ContactsContract.CommonDataKinds.Website.URL
            )

            val selection =
                ("${ContactsContract.Data.MIMETYPE} = ? AND ${ContactsContract.CommonDataKinds.Website.RAW_CONTACT_ID} = ?")
            val selectionArgs = arrayOf(
                ContactsContract.CommonDataKinds.Website.CONTENT_ITEM_TYPE,
                contactRawId.toString()
            )
            val cursor = contentResolver.query(
                ContactsContract.Data.CONTENT_URI,
                projectionE,
                selection,
                selectionArgs,
                null
            )
            cursor?.use {
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Website._ID)
                    )
                    val rawId = cursor.getLong(
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Website.RAW_CONTACT_ID)
                    )

                    val website = cursor.getString(
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Website.URL)
                    ) ?: ""
                    if (website.isNotEmpty()) {
                        websiteList.add(
                            WebsiteEntity(id = id, rawId = rawId, website = website)
                        )
                    }
                }
            }
            return@withContext websiteList
        }

    @SuppressLint("Range")
    private suspend fun getContactRelationShipRawId(contactRawId: Long): List<RelationsEntity> =
        withContext(Dispatchers.IO) {
            val relationShipList = arrayListOf<RelationsEntity>()
            val projectionE = arrayOf(
                ContactsContract.Data.RAW_CONTACT_ID,
                ContactsContract.CommonDataKinds.Relation._ID,
                ContactsContract.CommonDataKinds.Relation.NAME,
                ContactsContract.CommonDataKinds.Relation.TYPE,
            )

            val selection =
                ("${ContactsContract.Data.MIMETYPE} = ? AND ${ContactsContract.CommonDataKinds.Relation.RAW_CONTACT_ID} = ?")
            val selectionArgs = arrayOf(
                ContactsContract.CommonDataKinds.Relation.CONTENT_ITEM_TYPE,
                contactRawId.toString()
            )
            val cursor = contentResolver.query(
                ContactsContract.Data.CONTENT_URI,
                projectionE,
                selection,
                selectionArgs,
                null
            )
            cursor?.use {
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Relation._ID)
                    )
                    val rawId = cursor.getLong(
                        cursor.getColumnIndex(ContactsContract.Data.RAW_CONTACT_ID)
                    )

                    val name = cursor.getString(
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Relation.NAME)
                    ) ?: ""

                    val type = cursor.getInt(
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Relation.TYPE)
                    )

                    relationShipList.add(
                        RelationsEntity(
                            id = id, rawId = rawId, name = name, type = type
                        )
                    )
                }
            }
            return@withContext relationShipList
        }

    @SuppressLint("Range")
    private suspend fun getContactWorkInfoRawId(contactRawId: Long): WorkEntity? =
        withContext(Dispatchers.IO) {
            var workInfo: WorkEntity? = null
            val projectionE = arrayOf(
                ContactsContract.Data.RAW_CONTACT_ID,
                ContactsContract.CommonDataKinds.Organization.COMPANY,
                ContactsContract.CommonDataKinds.Organization.TITLE,
                ContactsContract.CommonDataKinds.Organization.DEPARTMENT
            )

            val selection =
                ("${ContactsContract.Data.MIMETYPE} = ? AND ${ContactsContract.CommonDataKinds.Organization.RAW_CONTACT_ID} = ?")
            val selectionArgs = arrayOf(
                ContactsContract.CommonDataKinds.Organization.CONTENT_ITEM_TYPE,
                contactRawId.toString()
            )
            val cursor = contentResolver.query(
                ContactsContract.Data.CONTENT_URI,
                projectionE,
                selection,
                selectionArgs,
                null
            )
            cursor?.use {
                if (cursor.moveToNext()) {
                    val rawId = cursor.getLong(
                        cursor.getColumnIndex(ContactsContract.Data.RAW_CONTACT_ID)
                    )

                    val company = cursor.getString(
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Organization.COMPANY)
                    ) ?: ""

                    val title = cursor.getString(
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Organization.TITLE)
                    ) ?: ""

                    val department = cursor.getString(
                        cursor.getColumnIndex(ContactsContract.CommonDataKinds.Organization.DEPARTMENT)
                    ) ?: ""

                    workInfo = WorkEntity(
                        rawId = rawId, company = company, title = title, department = department
                    )
                }
            }
            return@withContext workInfo
        }

    @SuppressLint("Range")
    private suspend fun getContactAddressRawId(contactRawId: Long): List<AddressEntity> =
        withContext(Dispatchers.IO) {
            val addressList = arrayListOf<AddressEntity>()
            val projectionE = arrayOf(
                ContactsContract.Data.RAW_CONTACT_ID,
                ContactsContract.CommonDataKinds.StructuredPostal._ID,
                ContactsContract.CommonDataKinds.StructuredPostal.STREET,
                ContactsContract.CommonDataKinds.StructuredPostal.POBOX,
                ContactsContract.CommonDataKinds.StructuredPostal.NEIGHBORHOOD,
                ContactsContract.CommonDataKinds.StructuredPostal.CITY,
                ContactsContract.CommonDataKinds.StructuredPostal.REGION,
                ContactsContract.CommonDataKinds.StructuredPostal.POSTCODE,
                ContactsContract.CommonDataKinds.StructuredPostal.COUNTRY,
                ContactsContract.CommonDataKinds.StructuredPostal.FORMATTED_ADDRESS,
                ContactsContract.CommonDataKinds.StructuredPostal.TYPE
            )

            val selection =
                ("${ContactsContract.Data.MIMETYPE} = ? AND ${ContactsContract.CommonDataKinds.StructuredPostal.RAW_CONTACT_ID} = ?")
            val selectionArgs = arrayOf(
                ContactsContract.CommonDataKinds.StructuredPostal.CONTENT_ITEM_TYPE,
                contactRawId.toString()
            )
            val cursor = contentResolver.query(
                ContactsContract.Data.CONTENT_URI,
                projectionE,
                selection,
                selectionArgs,
                null
            )
            cursor?.use {
                while (cursor.moveToNext()) {
                    val id =
                        cursor.getLong(
                            cursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredPostal._ID)
                        )
                    val rawId = cursor.getLong(
                        cursor.getColumnIndex(ContactsContract.Data.RAW_CONTACT_ID)
                    )
                    val street =
                        cursor.getString(
                            cursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredPostal.STREET)
                        ) ?: ""
                    val poBox =
                        cursor.getString(
                            cursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredPostal.POBOX)
                        ) ?: ""
                    val neighborhood =
                        cursor.getString(
                            cursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredPostal.NEIGHBORHOOD)
                        ) ?: ""
                    val city =
                        cursor.getString(
                            cursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredPostal.CITY)
                        ) ?: ""
                    val region =
                        cursor.getString(
                            cursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredPostal.REGION)
                        ) ?: ""
                    val postcode =
                        cursor.getString(
                            cursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredPostal.POSTCODE)
                        ) ?: ""
                    val country =
                        cursor.getString(
                            cursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredPostal.COUNTRY)
                        ) ?: ""
                    val formattedAddress =
                        cursor.getString(
                            cursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredPostal.FORMATTED_ADDRESS)
                        ) ?: ""
                    val type =
                        cursor.getInt(
                            cursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredPostal.TYPE)
                        )
                    addressList.add(
                        AddressEntity(
                            id = id, rawId = rawId,
                            street = street, poBox = poBox,
                            neighborhood = neighborhood, city = city,
                            region = region, postcode = postcode,
                            country = country, formattedAddress = formattedAddress, type = type
                        )
                    )
                }
            }
            return@withContext addressList
        }

    override fun networkStateChanged(state: NetworkChangeReceiver.NetworkState?) {
        super.networkStateChanged(state)
        if (state == NetworkChangeReceiver.NetworkState.CONNECTED && !AdsUtility.config.stopAllAd) {
            if (AdsUtility.config.contactsInfoScreenShowBannerAd) {
                bannerAd(AdsUtility.config.adMob.contactsInfoScreenBannerId){}
            } else {
                binding.divider.gone()
                binding.adContainer.gone()
            }
        } else {
            binding.adContainer.gone()
        }
    }

    override fun onResume() {
        super.onResume()
        AppOpenManager.submitMainActivityName(this)
    }
}