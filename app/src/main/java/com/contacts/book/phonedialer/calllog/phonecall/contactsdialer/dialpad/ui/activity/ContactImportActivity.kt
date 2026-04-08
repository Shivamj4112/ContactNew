package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.accounts.Account
import android.accounts.AccountManager
import android.app.Dialog
import android.content.ContentProviderOperation
import android.content.ContentUris
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.provider.ContactsContract
import android.provider.OpenableColumns
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.AddressModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactAddEditModel1
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.EmailModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.EventModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NumberModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.RelationModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.WebsiteModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.WorkInfoModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivityImportContactBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.AccountAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.ExportViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertAnyLanguageEmailLabelToEnglish
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertAnyLanguageEventLabelToEnglish
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertAnyLanguageNumberLabelToEnglish
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertAnyLanguageRelationLabelToEnglish
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.toAddressType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.toEmailType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.toEventType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.toPhoneNumberType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.toRelationType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalAddressType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalEmailType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalEventType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalRelationType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isChangeMy
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager
import java.io.BufferedReader
import java.io.StringReader

@AndroidEntryPoint
class ContactImportActivity : BaseBindActivity<ActivityImportContactBinding>() {
    private val exportViewModel: ExportViewModel by viewModels()
    private lateinit var fileLauncher: ActivityResultLauncher<Intent>
    private lateinit var uri: Uri

    override fun getViewBinding(): ActivityImportContactBinding =
        ActivityImportContactBinding.inflate(layoutInflater)

    override fun initData() {

        binding.addFileView.isClickable = true
        fileLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == RESULT_OK) {
                    result.data?.data?.let {
                        val fileName = getFileName(it)
                        uri = it
                        binding.addIcon.visibility = View.GONE
                        binding.addTxt.text = fileName
                        binding.addFileView.isClickable = false
                        binding.accountList.visibility = View.VISIBLE
                        binding.toTxt.visibility = View.GONE
                    }
                }
            }
        setupClick()
        setupAdapter()
    }

    private fun setupAdapter() {
        val accountList = getAccounts()
        binding.accountList.layoutManager = LinearLayoutManager(this)
        binding.accountList.adapter = AccountAdapter(this, accountList) { account ->
            importContactsFromVcf(uri, account)
        }
    }

    private fun getFileName(uri: Uri): String? {
        var fileName: String? = null
        val cursor = contentResolver.query(uri, null, null, null, null)
        cursor?.use {
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex != -1) {
                cursor.moveToFirst()
                fileName = cursor.getString(nameIndex)
            }
        }
        return fileName
    }

    private fun setupClick() {
        binding.ivBack.setOnClickListener {
            onBackPressed()
        }
        binding.addFileView.setOnClickListener {
            openFilePicker()
        }
    }

    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "text/x-vcard"
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        fileLauncher.launch(intent)
    }

    private fun importContactsFromVcf(uri: Uri, account: Account) {
        val inputStream = contentResolver.openInputStream(uri)
        inputStream?.bufferedReader().use { reader ->
            val vcfContent = reader?.readText()
            vcfContent?.let {
                val contactList = parseVcfFile(it)
                parseVcfContent(contactList, account)
            }
        }
    }

    private fun parseVcfFile(vcfString: String): List<ContactAddEditModel1> {
        val contacts = mutableListOf<ContactAddEditModel1>()
        StringReader(vcfString).use { reader ->
            val bufferedReader = BufferedReader(reader)
            var line: String?
            var currentContact: ContactAddEditModel1? = null

            while (bufferedReader.readLine().also { line = it } != null) {
                when {
                    line!!.startsWith("BEGIN:VCARD") -> {
                        currentContact = ContactAddEditModel1(
                            contactId = -1,
                            rawId = -1,
                            accountType = "",
                            accountName = "",
                            displayName = "",
                            displayAlternativeName = "",
                            photoUri = "",
                            starred = 0,
                            givenName = "",
                            familyName = "",
                            middleName = "",
                            eventList = mutableListOf(),
                            note = "",
                            emailList = mutableListOf(),
                            websiteList = mutableListOf(),
                            numberList = mutableListOf(),
                            relationList = mutableListOf(),
                            addressList = mutableListOf(),
                            workInfo = null
                        )
                    }

                    line!!.startsWith("FN:") -> {
                        currentContact?.displayName = line!!.substring(3)
                    }

                    line!!.startsWith("TEL;") -> {
                        val telLine = line!!.substringAfter("TEL;")
                        val label = telLine.substringBefore(":").substringAfter("TYPE=")
                        val number = telLine.substringAfter(":")
                        val type =
                            getOriginalType((label.convertAnyLanguageNumberLabelToEnglish()).toPhoneNumberType())
                        currentContact?.numberList?.add(NumberModel(type, number, label, 0))
                    }

                    line!!.startsWith("X-ANNIVERSARY;") -> {
                        val eventLine = line!!.substringAfter("X-ANNIVERSARY;")
                        val label = eventLine.substringBefore(":").substringAfter("TYPE=")
                        val date = eventLine.substringAfter(":")
                        val type =
                            getOriginalEventType((label.convertAnyLanguageEventLabelToEnglish()).toEventType())
                        currentContact?.eventList?.add(EventModel(type, date, label))
                    }

                    line!!.startsWith("URL;") -> {
                        val websiteLine = line!!.substringAfter("URL;")
                        val url = websiteLine.substringAfter(":")
                        currentContact?.websiteList?.add(WebsiteModel(url))
                    }

                    line!!.startsWith("EMAIL;") -> {
                        val emailLine = line!!.substringAfter("EMAIL;")
                        val label = emailLine.substringBefore(":").substringAfter("TYPE=")
                        val email = emailLine.substringAfter(":")
                        val type =
                            getOriginalEmailType((label.convertAnyLanguageEmailLabelToEnglish()).toEmailType())
                        currentContact?.emailList?.add(EmailModel(type, email, label))
                    }

                    line!!.startsWith("X-RELATION;") -> {
                        val relationLine = line!!.substringAfter("X-RELATION;")
                        val label = relationLine.substringBefore(":").substringAfter("TYPE=")
                        val name = relationLine.substringAfter(":")
                        val type =
                            getOriginalRelationType((label.convertAnyLanguageRelationLabelToEnglish()).toRelationType())
                        currentContact?.relationList?.add(RelationModel(type, label, name))
                    }

                    line!!.startsWith("ADR;") -> {
                        val addressLine = line!!.substringAfter("ADR;")
                        val label = addressLine.substringBefore(":").substringAfter("TYPE=")
                        val addressParts = addressLine.substringAfter(":").split(";")

                        if (addressParts.size >= 7) {
                            val poBox = addressParts[0]
                            val street = addressParts[2]
                            val city = addressParts[3]
                            val state = addressParts[4]
                            val postalCode = addressParts[5]
                            val country = addressParts[6]
                            val neighborhood = if (addressParts.size > 7) addressParts[7] else ""
                            val type =
                                getOriginalAddressType((label.convertAnyLanguageEmailLabelToEnglish()).toAddressType())

                            currentContact?.addressList?.add(
                                AddressModel(
                                    type, street, poBox, neighborhood, city, state,
                                    postalCode, country, label
                                )
                            )
                        }
                    }

                    line!!.startsWith("ORG:") -> {
                        val orgInfo = line!!.substringAfter("ORG:").split(";")
                        val company = orgInfo.getOrNull(0) ?: ""
                        val department = orgInfo.getOrNull(1) ?: ""
                        currentContact?.workInfo = WorkInfoModel("", department, company)
                    }

                    line!!.startsWith("TITLE:") -> {
                        val title = line!!.substringAfter("TITLE:")
                        currentContact?.workInfo?.title = title
                    }

                    line!!.startsWith("NOTE:") -> {
                        val note = line!!.substringAfter("NOTE:")
                        currentContact?.note = note
                    }

                    line!!.startsWith("END:VCARD") -> {
                        if (currentContact != null) {
                            contacts.add(currentContact)
                        }
                        currentContact = null
                    }
                }
            }
        }
        return contacts
    }

    private fun parseVcfContent(contactList: List<ContactAddEditModel1>, account: Account) {
        isChangeMy = true
        if (contactList.isEmpty()) return
        val progressDialog = Dialog(this)
        progressDialog.setContentView(R.layout.dialog_progress)
        progressDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        progressDialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        progressDialog.setCancelable(false)
        progressDialog.show()

        CoroutineScope(Dispatchers.IO).launch {
            contactList.forEachIndexed { _, contactModel ->
                val contactProviderOperation = ArrayList<ContentProviderOperation>()
                if (account.name != "Phone Storage") {
                    contactProviderOperation.add(
                        ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
                            .withValue(
                                ContactsContract.RawContacts.ACCOUNT_NAME, account.name
                            ).withValue(
                                ContactsContract.RawContacts.ACCOUNT_TYPE, account.type
                            ).build()
                    )
                } else {
                    contactProviderOperation.add(
                        ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
                            .withValue(
                                ContactsContract.RawContacts.ACCOUNT_NAME, null
                            ).withValue(
                                ContactsContract.RawContacts.ACCOUNT_TYPE, null
                            ).build()
                    )
                }
                val newInsert2 =
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                newInsert2.withValueBackReference(
                    ContactsContract.RawContacts.Data.RAW_CONTACT_ID,
                    0
                )
                newInsert2.withValue(ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/name")
                newInsert2.withValue(
                    ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME,
                    contactModel.displayName
                )
                newInsert2.withValue(
                    ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME,
                    contactModel.givenName
                )
                newInsert2.withValue(
                    ContactsContract.CommonDataKinds.StructuredName.MIDDLE_NAME,
                    contactModel.middleName
                )
                newInsert2.withValue(
                    ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME,
                    contactModel.familyName
                )
                contactProviderOperation.add(newInsert2.build())

                for (phoneNumber in contactModel.numberList) {
                    if (phoneNumber.number.isNotEmpty()) {
                        val newInsert3 =
                            ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                        newInsert3.withValueBackReference(
                            ContactsContract.RawContacts.Data.RAW_CONTACT_ID,
                            0
                        )
                        newInsert3.withValue(
                            ContactsContract.Data.MIMETYPE,
                            "vnd.android.cursor.item/phone_v2"
                        )
                        newInsert3.withValue(
                            ContactsContract.CommonDataKinds.Phone.NUMBER,
                            phoneNumber.number
                        )
                        newInsert3.withValue(
                            ContactsContract.CommonDataKinds.Phone.TYPE,
                            phoneNumber.type
                        )
                        newInsert3.withValue(
                            ContactsContract.CommonDataKinds.Phone.LABEL,
                            phoneNumber.label
                        )
                        contactProviderOperation.add(newInsert3.build())
                    }
                }

                for (email in contactModel.emailList) {
                    val newInsert4 =
                        ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                    newInsert4.withValueBackReference(
                        ContactsContract.RawContacts.Data.RAW_CONTACT_ID,
                        0
                    )
                    newInsert4.withValue(
                        ContactsContract.Data.MIMETYPE,
                        "vnd.android.cursor.item/email_v2"
                    )
                    newInsert4.withValue(
                        ContactsContract.CommonDataKinds.Email.ADDRESS,
                        email.email
                    )
                    newInsert4.withValue(ContactsContract.CommonDataKinds.Email.TYPE, email.type)
                    newInsert4.withValue(ContactsContract.CommonDataKinds.Email.LABEL, email.label)
                    contactProviderOperation.add(newInsert4.build())
                }

                for (event in contactModel.eventList) {
                    val newInsert6 =
                        ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                    newInsert6.withValueBackReference(
                        ContactsContract.RawContacts.Data.RAW_CONTACT_ID,
                        0
                    )
                    newInsert6.withValue(
                        ContactsContract.Data.MIMETYPE,
                        "vnd.android.cursor.item/contact_event"
                    )
                    newInsert6.withValue(
                        ContactsContract.CommonDataKinds.Event.START_DATE,
                        event.eventDate
                    )
                    newInsert6.withValue(ContactsContract.CommonDataKinds.Event.TYPE, event.type)
                    newInsert6.withValue(ContactsContract.CommonDataKinds.Event.LABEL, event.label)
                    contactProviderOperation.add(newInsert6.build())
                }

                val newInsert7 =
                    ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                newInsert7.withValueBackReference(
                    ContactsContract.RawContacts.Data.RAW_CONTACT_ID,
                    0
                )
                newInsert7.withValue(ContactsContract.Data.MIMETYPE, "vnd.android.cursor.item/note")
                newInsert7.withValue(ContactsContract.CommonDataKinds.Note.NOTE, contactModel.note)
                contactProviderOperation.add(newInsert7.build())

                for (website in contactModel.websiteList) {
                    val newInsert9 =
                        ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                    newInsert9.withValueBackReference(
                        ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0
                    )
                    newInsert9.withValue(
                        ContactsContract.Data.MIMETYPE,
                        "vnd.android.cursor.item/website"
                    )
                    newInsert9.withValue(
                        ContactsContract.CommonDataKinds.Website.URL,
                        website.website
                    )
                    newInsert9.withValue(
                        ContactsContract.CommonDataKinds.Website.TYPE,
                        ContactsContract.CommonDataKinds.Website.TYPE_HOMEPAGE
                    )
                    contactProviderOperation.add(newInsert9.build())
                }

                for (relation in contactModel.relationList) {
                    val newInsertRelation =
                        ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                            .withValueBackReference(
                                ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0
                            ).withValue(
                                ContactsContract.Data.MIMETYPE,
                                ContactsContract.CommonDataKinds.Relation.CONTENT_ITEM_TYPE
                            ).withValue(
                                ContactsContract.CommonDataKinds.Relation.NAME,
                                relation.relation
                            ).withValue(
                                ContactsContract.CommonDataKinds.Relation.TYPE,
                                relation.type
                            )
                    contactProviderOperation.add(newInsertRelation.build())
                }

                for (address in contactModel.addressList) {
                    val newInsertAddress =
                        ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                            .withValueBackReference(
                                ContactsContract.RawContacts.Data.RAW_CONTACT_ID, 0
                            ).withValue(
                                ContactsContract.Data.MIMETYPE,
                                ContactsContract.CommonDataKinds.StructuredPostal.CONTENT_ITEM_TYPE
                            ).withValue(
                                ContactsContract.CommonDataKinds.StructuredPostal.POBOX,
                                address.poBox
                            ).withValue(
                                ContactsContract.CommonDataKinds.StructuredPostal.STREET,
                                address.street
                            ).withValue(
                                ContactsContract.CommonDataKinds.StructuredPostal.CITY,
                                address.city
                            ).withValue(
                                ContactsContract.CommonDataKinds.StructuredPostal.REGION,
                                address.state
                            ).withValue(
                                ContactsContract.CommonDataKinds.StructuredPostal.POSTCODE,
                                address.postcode
                            ).withValue(
                                ContactsContract.CommonDataKinds.StructuredPostal.COUNTRY,
                                address.country
                            ).withValue(
                                ContactsContract.CommonDataKinds.StructuredPostal.NEIGHBORHOOD,
                                address.neigherhood
                            ).withValue(
                                ContactsContract.CommonDataKinds.StructuredPostal.TYPE,
                                address.type
                            )
                    contactProviderOperation.add(newInsertAddress.build())

                    contactModel.workInfo?.let { work ->
                        val newInsertWork =
                            ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                                .withValueBackReference(
                                    ContactsContract.RawContacts.Data.RAW_CONTACT_ID,
                                    0
                                ).withValue(
                                    ContactsContract.Data.MIMETYPE,
                                    ContactsContract.CommonDataKinds.Organization.CONTENT_ITEM_TYPE
                                ).withValue(
                                    ContactsContract.CommonDataKinds.Organization.COMPANY,
                                    work.company
                                ).withValue(
                                    ContactsContract.CommonDataKinds.Organization.DEPARTMENT,
                                    work.department
                                ).withValue(
                                    ContactsContract.CommonDataKinds.Organization.TITLE,
                                    work.title
                                )
                        contactProviderOperation.add(newInsertWork.build())
                    }
                }

                try {
                    val applyBatchResult = contentResolver.applyBatch(
                        ContactsContract.AUTHORITY,
                        contactProviderOperation
                    )

                    val uri = applyBatchResult[0].uri
                    val lastPathSegment = uri?.lastPathSegment
                    val contactPhotoUri = contactModel.photoUri
                    val bArr: ByteArray? = if (!contactPhotoUri.isNullOrEmpty()) {
                        val openInputStream =
                            contentResolver.openInputStream(Uri.parse(contactPhotoUri))
                        openInputStream?.readBytes()
                    } else {
                        null
                    }
                    val parseId = ContentUris.parseId(uri!!)

                    if (lastPathSegment != null && lastPathSegment != "") {
                        if (bArr != null) {
                            addFullSizePhoto(parseId, bArr)
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            CoroutineScope(Dispatchers.Main).launch {
                isChangeMy = false
                progressDialog.dismiss()
                exportViewModel.getCursorData()
            }
        }
    }

    private fun addFullSizePhoto(contactId: Long, byteArray: ByteArray) {
        val withAppendedId =
            ContentUris.withAppendedId(ContactsContract.RawContacts.CONTENT_URI, contactId)
        val uri = Uri.withAppendedPath(withAppendedId, "display_photo")

        contentResolver.openAssetFileDescriptor(uri, "rw").use { assetFileDescriptor ->
            assetFileDescriptor?.createOutputStream()?.use { outputStream ->
                outputStream.write(byteArray)
            }
        }
    }

    private fun getAccounts(): List<Account> {
        val accountManager = getSystemService(ACCOUNT_SERVICE) as AccountManager
        val accounts = mutableListOf<Account>()
        val phoneStorageAccount = Account("Phone Storage", "local_phone_account")
        accounts.add(phoneStorageAccount)
        accounts.addAll(accountManager.accounts.filter { it.type == "com.google" }
            .toMutableList())
        return accounts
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