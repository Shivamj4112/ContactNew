package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity


import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.telecom.TelecomManager
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactDetailModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NewContactDetail
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed.RecentItem
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivityRecentListBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.BottomsheetDialogAddContactBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.BottomsheetDialogRecyclerDeleteBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.HistoryAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.ContactViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_ID
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_MODEL
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_TYPE
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.FROM_TYPE
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.FULL_NUMBER
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.LOG_PERMISSION_GRANTED
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.NORMAL_NUMBER
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.NUMBER
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.RAW_ID
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.checkRunTimePermission
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.visible
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isDefaultDialer
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.showPermissionDialog
import com.example.contact.utils.blockContact
import com.example.contact.utils.blockContactNumber
import com.example.contact.utils.isBlockContact
import com.example.contact.utils.isBlockContactNumber
import com.example.contact.utils.unblockContact
import com.example.contact.utils.unblockContactNumber
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager

@AndroidEntryPoint
class RecentListActivity : BaseBindActivity<ActivityRecentListBinding>() {

    private val contactViewModel: ContactViewModel by viewModels()

    private var selectedList: MutableSet<RecentItem.Recent> = mutableSetOf()
    private var selectedListForDelete: ArrayList<String> = arrayListOf()
    private lateinit var recentWithoutGroupAdapter: HistoryAdapter
    private lateinit var contactLauncher: ActivityResultLauncher<Intent>
    private lateinit var selectContactLauncher: ActivityResultLauncher<Intent>
    var number: String? = null
    private var normNumber: String? = null
    private var isChange = false
    private var myContactModel: NewContactDetail? = null

    override fun networkStateChanged(state: NetworkChangeReceiver.NetworkState?) {
        super.networkStateChanged(state)
        if (state == NetworkChangeReceiver.NetworkState.CONNECTED && !AdsUtility.config.stopAllAd) {
            if (AdsUtility.config.recentsInfoScreenShowBannerAd) {
                bannerAd(AdsUtility.config.adMob.recentsInfoScreenBannerId){}
            } else {
                binding.divider.gone()
                binding.adContainer.gone()
            }
        } else {
            binding.divider.gone()
            binding.adContainer.gone()
        }
    }


    override fun getViewBinding(): ActivityRecentListBinding =
        ActivityRecentListBinding.inflate(layoutInflater)

    override fun initData() {
        setupLauncher()
        binding.rvRecentList.layoutManager = LinearLayoutManager(this)

        recentWithoutGroupAdapter = HistoryAdapter(this, mutableListOf(),
            longPress = {
                showToolBottomBar(true)
            }, selectedListCallback = { selectList ->
                selectedList = selectList
                selectedListForDelete = ArrayList()
                for (i in selectList) {
                    selectedListForDelete.addAll(i.callIds)
                }
                if (selectList.size > 0) {
                    binding.checkBoxSelector.isSelected =
                        selectList.size == recentWithoutGroupAdapter.getRecentListSize()
                    binding.selectedTxt.text =
                        String.format(getString(R.string.item_selected), selectList.size.toString())
                    if (!binding.secBottomBar.isVisible) binding.secBottomBar.visible()
                } else {
                    binding.selectedTxt.text = getString(R.string.select_items)
                    binding.secBottomBar.gone()
                }
            })
        binding.rvRecentList.adapter = recentWithoutGroupAdapter

        number = intent.getStringExtra(FULL_NUMBER)
        normNumber = intent.getStringExtra(NORMAL_NUMBER)
        setupScope(number, normNumber)
    }

    private fun setupScope(number: String?, normNumber: String?) {
        number?.let {
            lifecycleScope.launch {
                launch {
                    contactViewModel.getRecentListByNumber(normNumber ?: number)
                }
                launch {
                    val contactModel =
                        contactViewModel.getContactDetailByNumber1(normNumber ?: number)
                    contactModel.collectLatest { contact ->
                        myContactModel = contact
                        setupData(contact, it)
                        setupClick(contact)
                    }
                }
            }

            lifecycleScope.launch {
                contactViewModel.allRecentListByNumber.flowWithLifecycle(
                    lifecycle,
                    Lifecycle.State.STARTED
                ).collectLatest {
                    if (!it.isLoading) {
                        if (it.items.isEmpty()) {
                            finish()
                        }
                        recentWithoutGroupAdapter.updateList(it.items)
                    }
                }
            }
        } ?: finish()
    }

    private fun setupLauncher() {
        contactLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == RESULT_OK) {
                    isChange = true
                    setupScope(number, normNumber)
                }
            }

        selectContactLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    result.data?.let { intent ->
                        val contact = intent.getStringExtra(CONTACT_MODEL)
                        contact?.let { gsonValue ->
                            val contactModel = Gson().fromJson(gsonValue, ContactDetailModel::class.java)
                            val existingIntent = Intent(this, AddEditContactActivity::class.java)
                            existingIntent.putExtra(CONTACT_TYPE, "Edit")
                            existingIntent.putExtra(CONTACT_ID, contactModel.contact.rawId)
                            existingIntent.putExtra(NUMBER, number)
                            contactLauncher.launch(existingIntent)
                        }
                    }
                }
            }
    }

    private fun showToolBottomBar(isShow: Boolean) {
        if (isShow) {
            binding.subToolbar.visible()
            binding.bottomBar.gone()
            binding.secBottomBar.visible()
        } else {
            binding.subToolbar.gone()
            binding.bottomBar.visible()
            binding.secBottomBar.gone()
        }
    }

    private fun setupData(contactModel: NewContactDetail? = null, number: String) {
        if (contactModel != null) {
            binding.infoBtn.visible()
            binding.contactDetailView.visible()
            binding.contactNo1.gone()
            binding.favView.visible()
            binding.addView.gone()
            binding.contactName.text = contactModel.contact.displayName

            binding.infoBtn.setOnClickListener {
                startActivity(
                    Intent(this, ContactDetailActivity::class.java)
                        .putExtra(RAW_ID, contactModel.contact.rawId)
                )
            }
            updateFav(contactModel)

            val isBlock = isBlockContact(contactModel)
            if (isBlock) {
                binding.blockTxt.text = getString(R.string.unblock)
            } else {
                binding.blockTxt.text = getString(R.string.block)
            }
            binding.blockIcon.setOnClickListener {
                if (isDefaultDialer()) {
                    val isBlocks = isBlockContact(contactModel)
                    if (isBlocks) {
                        unblockContact(contactModel) {
                            updateUi(contactModel)
                        }
                    } else {
                        blockContact(contactModel) {
                            updateUi(contactModel)
                        }
                    }
                } else {
                    showPermissionDialog(getString(R.string.default_per)) {
                        setPhoneDefault()
                    }
                }
            }
        } else {
            binding.favView.gone()
            binding.addView.visible()
            binding.infoBtn.gone()
            binding.contactDetailView.gone()
            binding.contactNo1.visible()
            val isBlock = isBlockContactNumber(number)
            if (isBlock) binding.blockTxt.text = getString(R.string.unblock)
            else binding.blockTxt.text = getString(R.string.block)

            binding.blockIcon.setOnClickListener {
                if (isDefaultDialer()) {
                    val isBlocks = isBlockContactNumber(number)
                    if (isBlocks) {
                        unblockContactNumber(number) {
                            updateUi(number = number)
                        }
                    } else {
                        blockContactNumber(number) {
                            updateUi(number = number)
                        }
                    }
                } else {
                    showPermissionDialog(getString(R.string.default_per)) {
                        setPhoneDefault()
                    }
                }
            }
            binding.addView.setOnClickListener {
                if (!hasPermissions(*CONTACT_PERMISSION)) {
                    showPermissionDialog(getString(R.string.contact_per)) {
                        checkRunTimePermission(*CONTACT_PERMISSION) {}
                    }
                } else {
                    openAddContactPopup(number)
                }
            }
        }
        binding.contactNo.text = String.format(getString(R.string.number_format), number)
        binding.contactNo1.text = String.format(getString(R.string.number_format), number)
    }

    private fun openAddContactPopup(dialNumber: String) {
        val filterDialog = BottomSheetDialog(this, R.style.BottomSheetDialog)
        val filterBinding = BottomsheetDialogAddContactBinding.inflate(layoutInflater)
        filterDialog.setContentView(filterBinding.root)
        filterDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        filterDialog.setCancelable(true)

        filterBinding.createNewContact.setOnClickListener {
            filterDialog.dismiss()
            val intent = Intent(this, AddEditContactActivity::class.java)
            intent.putExtra(CONTACT_TYPE, "Add")
            intent.putExtra(NUMBER, dialNumber)
            contactLauncher.launch(intent)
        }

        filterBinding.updateExistingContact.setOnClickListener {
            filterDialog.dismiss()
            val intent = Intent(this, ContactSelectViewActivity::class.java)
            intent.putExtra(FROM_TYPE, "Existing")
            selectContactLauncher.launch(intent)
        }
        filterDialog.show()
    }

    private fun updateFav(contact: NewContactDetail) {
        if (hasPermissions(*CONTACT_PERMISSION)) {
            binding.favIcon.isSelected = contactViewModel.isFavorite(contact.contact.contactId)
        } else {
            binding.favIcon.isSelected = contact.contact.starred == 1
        }
    }

    private fun updateUi(contactModel: NewContactDetail? = null, number: String = "") {
        if (contactModel != null) {
            val isBlock = isBlockContact(contactModel)
            if (isBlock) binding.blockTxt.text = getString(R.string.unblock)
            else binding.blockTxt.text = getString(R.string.block)
        } else {
            val isBlock = isBlockContactNumber(number)
            if (isBlock) binding.blockTxt.text = getString(R.string.unblock)
            else binding.blockTxt.text = getString(R.string.block)
        }
    }

    private fun setupClick(contact: NewContactDetail?) {
        binding.ivBack.setOnClickListener {
            onBackPressed()
        }
        binding.checkBoxSelector.setOnClickListener {
            binding.checkBoxSelector.isSelected = !binding.checkBoxSelector.isSelected
            if (binding.checkBoxSelector.isSelected) {
                recentWithoutGroupAdapter.setAllSelection(
                    selection = true,
                    checkBoxVisibility = true
                )
            } else {
                recentWithoutGroupAdapter.setAllSelection(
                    selection = false,
                    checkBoxVisibility = true
                )
            }
        }
        binding.favView.setOnClickListener {
            if (contact != null) {
                if (!hasPermissions(*CONTACT_PERMISSION)) {
                    showPermissionDialog(getString(R.string.contact_per)) {
                        checkRunTimePermission(*CONTACT_PERMISSION) {}
                    }
                } else {
                    contactViewModel.addRemoveFavorite(
                        contact.contact.contactId,
                        !binding.favIcon.isSelected
                    )
                    updateFav(contact)
                }
            }
        }
        binding.deleteView.setOnClickListener {
            showToolBottomBar(true)
            recentWithoutGroupAdapter.setAllSelection(selection = false, checkBoxVisibility = true)
        }
        binding.deleteSView.setOnClickListener {
            if (!hasPermissions(*LOG_PERMISSION_GRANTED)) {
                showPermissionDialog(getString(R.string.call_log_per)) {
                    checkRunTimePermission(*LOG_PERMISSION_GRANTED) {}
                }
            } else {
                initDeleteDialog()
            }
        }
    }

    private fun initDeleteDialog() {
        val deleteDialog = BottomSheetDialog(this, R.style.BottomSheetDialog)
        val deleteBinding = BottomsheetDialogRecyclerDeleteBinding.inflate(layoutInflater)
        deleteDialog.setContentView(deleteBinding.root)
        deleteDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        deleteDialog.setCancelable(true)

        deleteBinding.title.text = getString(R.string.delete_history)
        deleteBinding.okBtn.text = getString(R.string.delete)

        deleteBinding.okBtn.setOnClickListener {
            deleteDialog.dismiss()
            val selectList = selectedListForDelete.toList()
            contactViewModel.deleteCallLogWithID(selectList)
            if (recentWithoutGroupAdapter.getRecentListSize() == selectList.size) {
                finish()
            } else {
                showToolBottomBar(false)
                recentWithoutGroupAdapter.setAllSelection(
                    selection = false,
                    checkBoxVisibility = false
                )
            }
        }
        deleteBinding.cancelBtn.setOnClickListener {
            deleteDialog.dismiss()
        }
        deleteDialog.show()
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

    override fun onResume() {
        super.onResume()
        AppOpenManager.submitMainActivityName(this)
        myContactModel?.let {
            val isBlock = isBlockContact(it)
            if (isBlock) binding.blockTxt.text = getString(R.string.unblock)
            else binding.blockTxt.text = getString(R.string.block)

        }
    }

    override fun onBackPressed() {
        binding.checkBoxSelector.isSelected = false
        if (binding.subToolbar.isVisible) {
            showToolBottomBar(false)
            recentWithoutGroupAdapter.setAllSelection(selection = false, checkBoxVisibility = false)
        } else {
            finish()
        }
    }
}