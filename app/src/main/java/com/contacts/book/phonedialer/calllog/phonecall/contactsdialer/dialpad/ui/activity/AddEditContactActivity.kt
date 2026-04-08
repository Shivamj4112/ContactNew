package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.accounts.Account
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.AddressModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactAddEditModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactDetailModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.EmailModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.EventModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NumberModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.RelationModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.WebsiteModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.WorkInfoModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivityAddEditContactBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.AddContactAddressAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.AddContactEmailAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.AddContactEventAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.AddContactNumberAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.AddContactRelationAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.AddContactWebsiteAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.ContactDetailViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.SelectionViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_ID
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_TYPE
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.NUMBER
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.checkRunTimePermission
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertAnyLanguageEmailLabelToEnglish
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertAnyLanguageEventLabelToEnglish
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertAnyLanguageNumberLabelToEnglish
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertAnyLanguageRelationLabelToEnglish
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertEnglishLabelToAnyLanguage
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getAccName
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.hideKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.isValidEmail
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.labelAddressList
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.labelDateList
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.labelEmailList
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.labelNumberList
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.labelRelationList
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.showKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.toAddressType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.toEmailType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.toEventType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.toPhoneNumberType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.toRelationType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.visible
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalAddressType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalEmailType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalEventType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalRelationType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalTypeAddressEnum
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalTypeRelationEnum
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.hideKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isChangeMy
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.showPermissionDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility

@AndroidEntryPoint
class AddEditContactActivity : BaseBindActivity<ActivityAddEditContactBinding>() {

    private val contactViewModel: ContactDetailViewModel by viewModels()
    private val selectionViewModel: SelectionViewModel by viewModels()
    private lateinit var addContactNumberAdapter: AddContactNumberAdapter
    private lateinit var addContactEmailAdapter: AddContactEmailAdapter
    private lateinit var addContactEventAdapter: AddContactEventAdapter
    private lateinit var addContactWebsiteAdapter: AddContactWebsiteAdapter
    private lateinit var addContactRelationsAdapter: AddContactRelationAdapter
    private lateinit var addContactAddressAdapter: AddContactAddressAdapter

    private var contactType = "Add"
    private var selectedAccount: Account? = null
    private var photoUri: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            window.navigationBarColor = getColor(R.color.mainBackground)
        }
    }

    override fun getViewBinding(): ActivityAddEditContactBinding =
        ActivityAddEditContactBinding.inflate(layoutInflater)

    override fun initData() {
        contactType = intent.getStringExtra(CONTACT_TYPE).toString()
        selectedAccount = Account("Local", "Phone Storage")
        if (contactType == "Edit") {
            hideKeyboard()
            val id = intent.getLongExtra(CONTACT_ID, -1)
            val number = intent.getStringExtra(NUMBER)
            contactViewModel.getContactDetail(id)
            lifecycleScope.launch {
                contactViewModel.contactDetailById.flowWithLifecycle(
                    lifecycle, Lifecycle.State.STARTED
                ).collectLatest { contactList ->
                    if (!contactList.isLoading) {
                        val contact = contactList.items
                        if (contact != null) {
                            selectedAccount = if (contact.getAccName() == "Phone storage") {
                                Account("Local", "Phone Storage")
                            } else
                                Account(
                                    contact.contact.accountName ?: "",
                                    contact.contact.accountType ?: ""
                                )
                            photoUri = contact.contact.photoUri

                            selectionViewModel.emailArray.clear()
                            selectionViewModel.eventArray.clear()
                            selectionViewModel.websiteArray.clear()
                            selectionViewModel.numberArray.clear()
                            selectionViewModel.relationArray.clear()
                            selectionViewModel.addressArray.clear()
                            extractNumberModels(contact, number)
                            for (i in contact.emails) {
                                selectionViewModel.emailArray.add(
                                    EmailModel(i.type, i.emailAddress, i.label)
                                )
                            }
                            for (i in contact.events) {
                                selectionViewModel.eventArray.add(
                                    EventModel(i.eventType, i.eventDate, "")
                                )
                            }
                            for (i in contact.notes) {
                                binding.noteAdd.setText(i.note)
                            }
                            for (i in contact.websites) {
                                selectionViewModel.websiteArray.add(WebsiteModel(i.website))
                            }
                            for (i in contact.relations) {
                                selectionViewModel.relationArray.add(
                                    RelationModel(
                                        i.type, i.name,
                                        convertEnglishLabelToAnyLanguage(
                                            this@AddEditContactActivity,
                                            getOriginalTypeRelationEnum(i.type).type
                                        )
                                    )
                                )
                            }
                            for (i in contact.address) {
                                selectionViewModel.addressArray.add(
                                    AddressModel(
                                        i.type, i.street, i.poBox,
                                        i.neighborhood, i.city, i.region,
                                        i.postcode, i.country,
                                        convertEnglishLabelToAnyLanguage(
                                            this@AddEditContactActivity,
                                            getOriginalTypeAddressEnum(i.type).type
                                        )
                                    )
                                )
                            }
                            setupView(contact)
                            setupAdapter(contact)
                        } else {
                            finish()
                        }
                    }
                }
            }
        } else {
            binding.name.isFocusable = true
            binding.name.isFocusableInTouchMode = true
            binding.name.isCursorVisible = true
            Handler(Looper.getMainLooper()).postDelayed({
                showKeyboard(binding.name)
            }, 500)

            val number = intent.getStringExtra(NUMBER) ?: ""
            if (number.isNotEmpty()) {
                selectionViewModel.numberArray.add(
                    NumberModel(type = 2, number = number, label = "Mobile", isDefault = 0)
                )
            }
            setupView()
            setupAdapter()
        }
    }

    private fun extractNumberModels(contactModel: ContactDetailModel, number: String?) {
        contactModel.numbers
            .distinctBy { (it.normalizedNumber) }.forEach { accountDetail ->
                selectionViewModel.numberArray.add(
                    NumberModel(
                        type = accountDetail.labelType,
                        number = accountDetail.number,
                        label = accountDetail.labelText,
                        isDefault = accountDetail.isPrimary
                    )
                )
            }
        if (number?.isNotEmpty() == true) {
            selectionViewModel.numberArray.add(
                NumberModel(type = 2, number = number, label = "Mobile", 0)
            )
        }
    }

    private fun setupAdapter(contact: ContactDetailModel? = null) {
        addNumberView()
        addEmailView()
        addEventView()
        addNoteView()
        addWebsiteView()
        addWorkView(contact)
        addRelationView()
        addAddressView()

        binding.name.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_NEXT) {
                if (!binding.nameSubView.isVisible) {
                    if (addContactNumberAdapter.getNumberList().isEmpty()) {
                        binding.phoneNo.performClick()
                        return@setOnEditorActionListener true
                    } else {
                        return@setOnEditorActionListener false
                    }
                } else {
                    return@setOnEditorActionListener false
                }
            }
            false
        }

        binding.lastName.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_NEXT) {
                if (addContactNumberAdapter.getNumberList().isEmpty()) {
                    binding.phoneNo.performClick()
                    return@setOnEditorActionListener true
                }
                return@setOnEditorActionListener false
            }
            false
        }
        binding.companyTitle.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_NEXT) {
                if (addContactAddressAdapter.getAddressList().isEmpty()) {
                    binding.addressAdd.performClick()
                    return@setOnEditorActionListener true
                }
                return@setOnEditorActionListener false
            }
            false
        }
    }

    private fun addNumberView() {
        if (selectionViewModel.numberArray.isNotEmpty()) {
            binding.phoneNo.gone()
            binding.numberListRecycler.visible()
            binding.numberAddView.visible()
        } else {
            binding.phoneNo.visible()
            binding.numberListRecycler.gone()
            binding.numberAddView.gone()
        }
        binding.numberListRecycler.layoutManager = LinearLayoutManager(this)
        addContactNumberAdapter = AddContactNumberAdapter(
            this, selectionViewModel.numberArray, removeCallBack = {
                selectionViewModel.numberArray.removeAt(it)
                addContactNumberAdapter.notifyDataSetChanged()

                if (selectionViewModel.numberArray.size == 0) {
                    binding.phoneNo.visible()
                    binding.numberListRecycler.gone()
                    binding.numberAddView.gone()
                }
            }, nextCallBack = {
                if (addContactEmailAdapter.getEmailList().isEmpty()) {
                    binding.emailAdd.performClick()
                }
            })
        binding.numberListRecycler.adapter = addContactNumberAdapter

        binding.phoneNo.setOnClickListener {
            if (selectionViewModel.numberArray.size == 0) {
                selectionViewModel.numberArray.add(NumberModel(2, "", "Mobile", 0))
                addContactNumberAdapter.updateList(selectionViewModel.numberArray)
            }
            binding.phoneNo.gone()
            binding.numberListRecycler.visible()
            binding.numberAddView.visible()
        }

        binding.numberAddView.setOnClickListener {
            val labelText =
                selectionViewModel.numberArray[selectionViewModel.numberArray.size - 1].label
            var labelIndex = labelNumberList().indexOf(labelText)
            labelIndex =
                if (labelNumberList().size - 1 >= labelIndex + 1) labelIndex + 1 else labelNumberList().size - 1
            val label = labelNumberList()[labelIndex]
            val type =
                getOriginalType((label.convertAnyLanguageNumberLabelToEnglish()).toPhoneNumberType())
            selectionViewModel.numberArray.add(NumberModel(type, "", label, 0))
            addContactNumberAdapter.updateList(selectionViewModel.numberArray)
        }
    }

    private fun addEmailView() {
        if (selectionViewModel.emailArray.isNotEmpty()) {
            binding.emailAdd.gone()
            binding.emailListRecycler.visible()
            binding.emailAddView.visible()
        } else {
            binding.emailAdd.visible()
            binding.emailListRecycler.gone()
            binding.emailAddView.gone()
        }
        binding.emailListRecycler.layoutManager = LinearLayoutManager(this)

        addContactEmailAdapter = AddContactEmailAdapter(
            this, selectionViewModel.emailArray, removeCallBack = {
                selectionViewModel.emailArray.removeAt(it)
                addContactEmailAdapter.notifyDataSetChanged()

                if (selectionViewModel.emailArray.size == 0) {
                    binding.emailAdd.visible()
                    binding.emailListRecycler.gone()
                    binding.emailAddView.gone()
                }
            }, nextCallBack = {
                if (!binding.workInfoConstraint.isVisible) {
                    binding.workAdd.performClick()
                }
            })
        binding.emailListRecycler.adapter = addContactEmailAdapter

        binding.emailAdd.setOnClickListener {
            if (selectionViewModel.emailArray.size == 0) {
                selectionViewModel.emailArray.add(EmailModel(1, "", "Home"))
                addContactEmailAdapter.updateList(selectionViewModel.emailArray)
            }
            binding.emailAdd.gone()
            binding.emailListRecycler.visible()
            binding.emailAddView.visible()
        }

        binding.emailAddView.setOnClickListener {
            val labelText =
                selectionViewModel.emailArray[selectionViewModel.emailArray.size - 1].label
            var labelIndex = labelEmailList().indexOf(labelText)
            labelIndex =
                if (labelEmailList().size - 1 >= labelIndex + 1) labelIndex + 1 else labelEmailList().size - 1
            val label = labelEmailList()[labelIndex]
            val type =
                getOriginalEmailType((label.convertAnyLanguageEmailLabelToEnglish()).toEmailType())

            selectionViewModel.emailArray.add(EmailModel(type, "", label))
            addContactEmailAdapter.updateList(selectionViewModel.emailArray)
        }
    }

    private fun addEventView() {
        if (selectionViewModel.eventArray.isNotEmpty()) {
            binding.eventAdd.gone()
            binding.eventListRecycler.visible()
            binding.eventAddView.visible()
        } else {
            binding.eventAdd.visible()
            binding.eventListRecycler.gone()
            binding.eventAddView.gone()
        }
        binding.eventListRecycler.layoutManager = LinearLayoutManager(this)

        addContactEventAdapter = AddContactEventAdapter(
            this, selectionViewModel.eventArray, removeCallBack = {
                selectionViewModel.eventArray.removeAt(it)
                addContactEventAdapter.notifyDataSetChanged()

                if (selectionViewModel.eventArray.size == 0) {
                    binding.eventAdd.visible()
                    binding.eventListRecycler.gone()
                    binding.eventAddView.gone()
                }
            })
        binding.eventListRecycler.adapter = addContactEventAdapter

        binding.eventAdd.setOnClickListener {
            hideKeyboard()
            if (selectionViewModel.eventArray.size == 0) {
                selectionViewModel.eventArray.add(EventModel(3, "", "Birthday"))
                addContactEventAdapter.updateList(selectionViewModel.eventArray)
            }
            binding.eventAdd.gone()
            binding.eventListRecycler.visible()
            binding.eventAddView.visible()
        }

        binding.eventAddView.setOnClickListener {
            val labelText =
                selectionViewModel.eventArray[selectionViewModel.eventArray.size - 1].label
            var labelIndex = labelDateList().indexOf(labelText)
            labelIndex =
                if (labelDateList().size - 1 >= labelIndex + 1) labelIndex + 1 else labelDateList().size - 1
            val label = labelDateList()[labelIndex]
            val type =
                getOriginalEventType((label.convertAnyLanguageEventLabelToEnglish()).toEventType())

            selectionViewModel.eventArray.add(EventModel(type, "", label))
            addContactEventAdapter.updateList(selectionViewModel.eventArray)
            hideKeyboard()
        }
    }

    private fun addNoteView() {
        if (binding.noteAdd.text.isNotEmpty()) {
            binding.removeNote.visible()
        } else {
            binding.removeNote.gone()
        }

        binding.noteAdd.addTextChangedListener {
            it?.let { editable ->
                if (editable.toString().isNotEmpty()) {
                    binding.removeNote.visible()
                } else {
                    binding.removeNote.gone()
                }
            }
        }

        binding.removeNote.setOnClickListener {
            binding.noteAdd.setText("")
        }
    }

    private fun addWebsiteView() {
        if (selectionViewModel.websiteArray.isNotEmpty()) {
            binding.websiteAdd.gone()
            binding.websiteListRecycler.visible()
            binding.websiteAddView.visible()
        } else {
            binding.websiteAdd.visible()
            binding.websiteListRecycler.gone()
            binding.websiteAddView.gone()
        }
        binding.websiteListRecycler.layoutManager = LinearLayoutManager(this)

        addContactWebsiteAdapter = AddContactWebsiteAdapter(
            this, selectionViewModel.websiteArray,
            removeCallBack = {
                selectionViewModel.websiteArray.removeAt(it)
                addContactWebsiteAdapter.updateList(selectionViewModel.websiteArray)
                if (selectionViewModel.websiteArray.size == 0) {
                    binding.websiteAdd.visible()
                    binding.websiteListRecycler.gone()
                    binding.websiteAddView.gone()
                }
            })
        binding.websiteListRecycler.adapter = addContactWebsiteAdapter

        binding.websiteAdd.setOnClickListener {
            if (selectionViewModel.websiteArray.size == 0) {
                selectionViewModel.websiteArray.add(WebsiteModel(""))
                addContactWebsiteAdapter.updateList(selectionViewModel.websiteArray)
            }
            binding.websiteAdd.gone()
            binding.websiteListRecycler.visible()
            binding.websiteAddView.visible()
        }

        binding.websiteAddView.setOnClickListener {
            selectionViewModel.websiteArray.add(WebsiteModel(""))
            addContactWebsiteAdapter.updateList(selectionViewModel.websiteArray)
        }
    }

    private fun addWorkView(contact: ContactDetailModel? = null) {
        binding.workAdd.setOnClickListener {
            if (!binding.workInfoConstraint.isVisible) {
                binding.workInfoConstraint.visible()
                binding.workAdd.gone()
                Handler(Looper.getMainLooper()).postDelayed({
                    showKeyboard(binding.jobTitle)
                }, 100)
            }
        }
        binding.removeWork.setOnClickListener {
            binding.jobTitle.setText("")
            binding.departmentTitle.setText("")
            binding.companyTitle.setText("")
            binding.workInfoConstraint.gone()
            binding.workAdd.visible()
            hideKeyboard(binding.jobTitle)
            hideKeyboard(binding.departmentTitle)
            hideKeyboard(binding.companyTitle)
        }

        contact?.let {
            if (it.workInfo?.company?.isNotEmpty() == true ||
                it.workInfo?.title?.isNotEmpty() == true ||
                it.workInfo?.department?.isNotEmpty() == true
            ) {
                binding.jobTitle.setText(it.workInfo.title)
                binding.departmentTitle.setText(it.workInfo.department)
                binding.companyTitle.setText(it.workInfo.company)
                binding.workInfoConstraint.visible()
                binding.workAdd.gone()
            } else {
                binding.workInfoConstraint.gone()
                binding.workAdd.visible()
            }
        } ?: run {
            binding.workInfoConstraint.gone()
            binding.workAdd.visible()
        }
    }

    private fun addRelationView() {
        if (selectionViewModel.relationArray.isNotEmpty()) {
            binding.relationsAdd.gone()
            binding.relationsListRecycler.visible()
            binding.relationsAddView.visible()
        } else {
            binding.relationsAdd.visible()
            binding.relationsListRecycler.gone()
            binding.relationsAddView.gone()
        }
        binding.relationsListRecycler.layoutManager = LinearLayoutManager(this)

        addContactRelationsAdapter = AddContactRelationAdapter(
            this, selectionViewModel.relationArray, removeCallBack = {
                selectionViewModel.relationArray.removeAt(it)
                addContactRelationsAdapter.notifyDataSetChanged()

                if (selectionViewModel.relationArray.size == 0) {
                    binding.relationsAdd.visible()
                    binding.relationsListRecycler.gone()
                    binding.relationsAddView.gone()
                }
            })
        binding.relationsListRecycler.adapter = addContactRelationsAdapter

        binding.relationsAdd.setOnClickListener {
            if (selectionViewModel.relationArray.size == 0) {
                selectionViewModel.relationArray.add(RelationModel(9, "", "Parent"))
                addContactRelationsAdapter.updateList(selectionViewModel.relationArray)
            }
            binding.relationsAdd.gone()
            binding.relationsListRecycler.visible()
            binding.relationsAddView.visible()
        }

        binding.relationsAddView.setOnClickListener {
            val labelText =
                selectionViewModel.relationArray[selectionViewModel.relationArray.size - 1].label
            var labelIndex = labelRelationList().indexOf(labelText)
            labelIndex =
                if (labelRelationList().size - 1 >= labelIndex + 1) labelIndex + 1 else labelRelationList().size - 1
            val label = labelRelationList()[labelIndex]
            val type =
                getOriginalRelationType((label.convertAnyLanguageRelationLabelToEnglish()).toRelationType())

            selectionViewModel.relationArray.add(RelationModel(type, "", label))
            addContactRelationsAdapter.updateList(selectionViewModel.relationArray)
        }
    }

    private fun addAddressView() {
        if (selectionViewModel.addressArray.isNotEmpty()) {
            binding.addressAdd.gone()
            binding.addressListRecycler.visible()
            binding.addressAddView.visible()
        } else {
            binding.addressAdd.visible()
            binding.addressListRecycler.gone()
            binding.addressAddView.gone()
        }
        binding.addressListRecycler.layoutManager = LinearLayoutManager(this)

        addContactAddressAdapter = AddContactAddressAdapter(
            this, selectionViewModel.addressArray, removeCallBack = {
                selectionViewModel.addressArray.removeAt(it)
                addContactAddressAdapter.notifyDataSetChanged()

                if (selectionViewModel.addressArray.size == 0) {
                    binding.addressAdd.visible()
                    binding.addressListRecycler.gone()
                    binding.addressAddView.gone()
                }
            })
        binding.addressListRecycler.adapter = addContactAddressAdapter

        binding.addressAdd.setOnClickListener {
            if (selectionViewModel.addressArray.size == 0) {
                selectionViewModel.addressArray.add(
                    AddressModel(
                        1, "", "", "", "", "",
                        "", "", "Home"
                    )
                )
                addContactAddressAdapter.updateList(selectionViewModel.addressArray)
            }
            binding.addressAdd.gone()
            binding.addressListRecycler.visible()
            binding.addressAddView.visible()
        }

        binding.addressAddView.setOnClickListener {
            val labelText =
                selectionViewModel.addressArray[selectionViewModel.addressArray.size - 1].label
            var labelIndex = labelAddressList().indexOf(labelText)
            labelIndex =
                if (labelAddressList().size - 1 >= labelIndex + 1) labelIndex + 1 else labelAddressList().size - 1
            val label = labelAddressList()[labelIndex]
            val type =
                getOriginalAddressType((label.convertAnyLanguageEmailLabelToEnglish()).toAddressType())

            selectionViewModel.addressArray.add(
                AddressModel(
                    type, "", "", "", "",
                    "", "", "", label
                )
            )
            addContactAddressAdapter.updateList(selectionViewModel.addressArray)
        }
    }

    private fun setupView(contact: ContactDetailModel? = null) {
        setupNameView(contact)
        setupClick(contact)
    }

    private fun setupClick(contact: ContactDetailModel?) {
        binding.btnSave.setOnClickListener {
            applySave(contact)
        }

        binding.ivBack.setOnClickListener {
            finish()
        }
    }

    private fun applySave(contact: ContactDetailModel?) {
        if (!hasPermissions(*CONTACT_PERMISSION)) {
            showPermissionDialog(getString(R.string.contact_per)) {
                checkRunTimePermission(*CONTACT_PERMISSION) {}
            }
            return
        }
        val contactModel = getContactData(contact)
        if (binding.name.text.isEmpty()) {
            Toast.makeText(
                this, getString(R.string.name_empty),
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        if (contactModel.numberList.isEmpty()) {
            Toast.makeText(
                this, getString(R.string.number_empty),
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        if (contactModel.emailList.isNotEmpty()) {
            for (e in contactModel.emailList) {
                if (!e.email.isValidEmail()) {
                    Toast.makeText(
                        this, getString(R.string.email_empty),
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }
            }
        }

        AdsUtility.showInterstitialAddEdit(this) {
            CoroutineScope(Dispatchers.Main).launch {
                if (contactType == "Edit") {
                    isChangeMy = true
                    val update = contactViewModel.updateContact(contactModel)
                    if (update) {
                        contactViewModel.updateContactDatabase(contactModel.rawId ?: -1)
                        setResult(-1)
                        finish()
                    } else {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                this@AddEditContactActivity, getString(R.string.something_wrong),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                } else {
                    val add = contactViewModel.addContact(contactModel)
                    if (add) {
                        setResult(-1)
                        finish()
                    } else {
                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                this@AddEditContactActivity, getString(R.string.something_wrong),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }
    }

    private fun setupNameView(contact: ContactDetailModel? = null) {
        if (selectionViewModel.firstName.isEmpty()) {
            selectionViewModel.firstName = contact?.conicalNames?.givenName ?: ""
        }
        if (selectionViewModel.middleName.isEmpty()) {
            selectionViewModel.middleName = contact?.conicalNames?.middleName ?: ""
        }
        if (selectionViewModel.lastName.isEmpty()) {
            selectionViewModel.lastName = contact?.conicalNames?.familyName ?: ""
        }
        if (selectionViewModel.displayName.isEmpty()) {
            selectionViewModel.displayName = contact?.contact?.displayName
                ?: "${contact?.conicalNames?.givenName} ${contact?.conicalNames?.middleName} ${contact?.conicalNames?.familyName}"
        }

        binding.nameExpandIcon.setOnClickListener {
            binding.nameExpandIcon.isSelected = !binding.nameExpandIcon.isSelected
            if (binding.nameExpandIcon.isSelected) {
                binding.nameSubView.visible()
                binding.name.setText(selectionViewModel.firstName.trim())
                binding.name.setSelection(binding.name.text.toString().length)
                binding.name.hint = getString(R.string.firstName)
                binding.middleName.setText(selectionViewModel.middleName.trim())
                binding.lastName.setText(selectionViewModel.lastName.trim())
            } else {
                binding.name.setText(selectionViewModel.displayName.trim())
                binding.name.hint = getString(R.string.name)
                binding.nameSubView.gone()
                binding.name.setSelection(binding.name.text.toString().length)
            }
        }
        if (contact != null) {
            binding.name.setText(selectionViewModel.displayName.trim())
            binding.middleName.setText(selectionViewModel.middleName.trim())
            binding.lastName.setText(selectionViewModel.lastName.trim())

            binding.name.setSelection(binding.name.text.toString().length)
            binding.middleName.setSelection(binding.middleName.text.toString().length)
            binding.lastName.setSelection(binding.lastName.text.toString().length)
        }

        binding.name.addTextChangedListener {
            it?.let {
                if (binding.nameExpandIcon.isSelected) {
                    selectionViewModel.firstName = it.toString()
                    selectionViewModel.displayName =
                        "${selectionViewModel.firstName} ${selectionViewModel.middleName} ${selectionViewModel.lastName}"
                } else {
                    selectionViewModel.displayName = it.toString()
                    val (first, middle, last) = splitDisplayName(selectionViewModel.displayName)
                    selectionViewModel.firstName = first
                    selectionViewModel.middleName = middle
                    selectionViewModel.lastName = last
                }
            }
        }
        binding.middleName.addTextChangedListener {
            it?.let {
                selectionViewModel.middleName = it.toString()
                selectionViewModel.displayName =
                    "${selectionViewModel.firstName} ${selectionViewModel.middleName} ${selectionViewModel.lastName}"

            }
        }
        binding.lastName.addTextChangedListener {
            it?.let {
                selectionViewModel.lastName = it.toString()
                selectionViewModel.displayName =
                    "${selectionViewModel.firstName} ${selectionViewModel.middleName} ${selectionViewModel.lastName}"

            }
        }
    }

    private fun splitDisplayName(displayName: String): Triple<String, String, String> {
        val words = displayName.trim().split("\\s+".toRegex())
        return when {
            words.isEmpty() -> Triple("", "", "")
            words.size == 1 -> Triple(words[0], "", "")
            words.size == 2 -> Triple(words[0], "", words[1])
            else -> {
                val first = words.subList(0, words.size - 2).joinToString(" ")
                val middle = words[words.size - 2]
                val last = words[words.size - 1]
                Triple(first, middle, last)
            }
        }
    }

    private fun getContactData(contactModel: ContactDetailModel? = null): ContactAddEditModel {
        var contactId = -1L
        var accountType = selectedAccount?.type ?: "Local"
        var accountName = selectedAccount?.name ?: "Phone Storage"

        if (contactType == "Edit") {
            contactId = contactModel?.contact?.contactId ?: -1L
            accountType = contactModel?.contact?.accountType ?: "Local"
            accountName = selectedAccount?.name ?: "Phone Storage"
        }

        return ContactAddEditModel(
            contactId = contactId,
            rawId = contactModel?.contact?.rawId ?: -1L,
            accountType = accountType,
            accountName = accountName,
            displayName = "${selectionViewModel.firstName} ${selectionViewModel.middleName} ${selectionViewModel.lastName}",
            displayAlternativeName = "${selectionViewModel.lastName} ${selectionViewModel.middleName} ${selectionViewModel.firstName}",
            photoUri = photoUri ?: "",
            colorType = contactModel?.contact?.colorType ?: "gradiant_1",
            starred = contactModel?.contact?.starred ?: 0,
            givenName = selectionViewModel.firstName,
            familyName = selectionViewModel.lastName,
            middleName = selectionViewModel.middleName,
            eventList = addContactEventAdapter.getEventList(),
            note = binding.noteAdd.text.toString(),
            emailList = addContactEmailAdapter.getEmailList(),
            websiteList = addContactWebsiteAdapter.getWebsiteList(),
            numberList = addContactNumberAdapter.getNumberList(),
            relationList = addContactRelationsAdapter.getRelationList(),
            workInfoList = WorkInfoModel(
                title = binding.jobTitle.text.trim().toString(),
                department = binding.departmentTitle.text.trim().toString(),
                company = binding.companyTitle.text.trim().toString()
            ),
            addressList = addContactAddressAdapter.getAddressList(),
        )
    }

    override fun networkStateChanged(state: NetworkChangeReceiver.NetworkState?) {
        super.networkStateChanged(state)
        if (state == NetworkChangeReceiver.NetworkState.CONNECTED && !AdsUtility.config.stopAllAd) {
            bannerAd(AdsUtility.config.adMob.addEditBannerId){}
            AdsUtility.loadAdMobInterstitialAddEditContact(this)
        } else {
            binding.adContainer.gone()
        }
    }
}