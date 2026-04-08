package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.content.ContentValues
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.viewModels
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactDetailModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivityExportContactBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.ExportViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.STORAGE_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.checkRunTimePermission1
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.formatEventDate
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalTypeAddressEnum
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalTypeEmailEnum
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalTypeEvent
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.hasPermissions
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isQPlus
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.showPermissionDialog
import com.example.contact.utils.extractNumberModels
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager
import java.io.File
import java.io.FileOutputStream

@AndroidEntryPoint
class ContactExportActivity : BaseBindActivity<ActivityExportContactBinding>() {
    private val exportViewModel: ExportViewModel by viewModels()

    private var contactListModel = listOf<ContactDetailModel>()

    override fun getViewBinding(): ActivityExportContactBinding =
        ActivityExportContactBinding.inflate(layoutInflater)

    override fun initData() {

        CoroutineScope(Dispatchers.IO).launch {
            exportViewModel.allContactFullList.collectLatest {
                contactListModel = it.items
                withContext(Dispatchers.Main) {
                    binding.contactSize.text =
                        String.format(getString(R.string.small_contacts), it.items.size.toString())
                }
            }
        }
        setupClick()
    }

    private fun setupClick() {
        val downloadsDir =
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val vcfFile = File(downloadsDir, "contacts_export.vcf")
        binding.importTitle.text = vcfFile.path
        binding.exportBtn.setOnClickListener {
            if (contactListModel.isNotEmpty()) {
                if (isQPlus()) {
                    val vCardContent = createVcfContent(contactListModel)
                    exportContactsToVcf(vCardContent)
                } else {
                    if (hasPermissions(*STORAGE_PERMISSION)) {
                        val vCardContent = createVcfContent(contactListModel)
                        exportContactsToVcf(vCardContent)
                    } else {
                        showPermissionDialog(getString(R.string.storage_per)) {
                            checkRunTimePermission1(*STORAGE_PERMISSION) {
                                if (it) {
                                    val vCardContent = createVcfContent(contactListModel)
                                    exportContactsToVcf(vCardContent)
                                }
                            }
                        }
                    }
                }
            }
        }
        binding.ivBack.setOnClickListener {
            finish()
        }
    }

    private fun createVcfContent(contactList: List<ContactDetailModel>): String {
        val vCardBuilder = StringBuilder()
        contactList.forEach { contactModel ->
            val numberList = extractNumberModels(contactModel)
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
        }
        return vCardBuilder.toString()
    }

    private fun exportContactsToVcf(vcfContent: String) {
        if (isQPlus()) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, "contacts_export.vcf")
                put(MediaStore.MediaColumns.MIME_TYPE, "text/vcard")
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    Environment.DIRECTORY_DOWNLOADS
                )
            }

            val resolver = applicationContext.contentResolver

            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)

            uri?.let {
                resolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(vcfContent.toByteArray())
                }
            }
        } else {
            val downloadsDir =
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val vcfFile = File(downloadsDir, "contacts_export.vcf")
            FileOutputStream(vcfFile).use { fos ->
                fos.write(vcfContent.toByteArray())
            }
        }
        Toast.makeText(this, getString(R.string.export_contact_success), Toast.LENGTH_SHORT).show()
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