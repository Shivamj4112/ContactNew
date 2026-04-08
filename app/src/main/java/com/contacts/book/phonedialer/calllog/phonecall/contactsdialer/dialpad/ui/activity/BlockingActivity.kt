package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.app.Activity
import android.app.role.RoleManager
import android.content.ContentValues
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.provider.BlockedNumberContract
import android.provider.ContactsContract
import android.telecom.TelecomManager
import android.view.View
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.BlockAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.BlockContact
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivityBlockingBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.PopupUnblockAllBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getPopup2
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.hideKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isDefaultDialer
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isQPlus
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.showPermissionDialog
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.visible
import com.example.contact.utils.isBlockContactNumber
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager

@AndroidEntryPoint
class BlockingActivity : BaseBindActivity<ActivityBlockingBinding>() {

    private lateinit var blockAdapter: BlockAdapter
    private var blockContact = mutableListOf<BlockContact>()
    private lateinit var contactLauncher: ActivityResultLauncher<Intent>
    private lateinit var callIdLauncher: ActivityResultLauncher<Intent>

    override fun getViewBinding() = ActivityBlockingBinding.inflate(layoutInflater)

    override fun initData() {
        setupLauncher()
        setupView()
        setupAdapter()
        setupClick()
    }

    private fun setupLauncher() {
        contactLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {}

        callIdLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                SharedPref.unknownBlock = !SharedPref.unknownBlock
                binding.unknownToggle.isSelected = SharedPref.unknownBlock
            } else {
                SharedPref.unknownBlock = false
                binding.unknownToggle.isSelected = false
            }
        }
    }

    private fun setupView() {
        if (isQPlus()) {
            binding.unknownView.visible()
        } else {
            binding.unknownView.gone()
        }

        if (!isDefaultDialer()) {
            SharedPref.unknownBlock = false
            binding.unknownToggle.isSelected = false
        } else {
            binding.unknownToggle.isSelected = SharedPref.unknownBlock
        }

        binding.unknownToggle.isSelected = SharedPref.unknownBlock

        binding.unknownView.setOnClickListener {
            if (!isDefaultDialer()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    setDefaultCallerIdApp()
                }
            } else {
                SharedPref.unknownBlock = !SharedPref.unknownBlock
                binding.unknownToggle.isSelected = SharedPref.unknownBlock
            }
        }

        binding.numberEdit.addTextChangedListener {
            it?.let {
                if (isBlockContactNumber(it.toString())) {
                    binding.alreadyBlock.visible()
                    binding.viewLine.background = AppCompatResources.getDrawable(this, R.color.red)
                } else {
                    binding.alreadyBlock.gone()
                    binding.viewLine.background = AppCompatResources.getDrawable(this, R.color.divider_add_contact)
                }
            }
        }
    }

    private fun setupAdapter() {
        binding.blockList.layoutManager = LinearLayoutManager(this)
        blockAdapter = BlockAdapter(this, mutableListOf(), { blockContact, position ->
            unBlockContact(blockContact.originalNumber, position)
        }, {})
        binding.blockList.adapter = blockAdapter
    }

    private fun setupClick() {
        binding.ivBack.setOnClickListener {
            onBackPressed()
        }

        binding.ivMore.setOnClickListener {
            binding.numberEdit.clearFocus()
            binding.numberEdit.hideKeyboard()
            openSettingPopup()
        }

        binding.addNumber.setOnClickListener {
            if (binding.numberEdit.text.toString().isNotEmpty()) {
                blockContact(binding.numberEdit.text.toString())
            } else {
                Toast.makeText(this, getString(R.string.number_empty), Toast.LENGTH_SHORT).show()
            }
        }

        binding.contactOpenView.setOnClickListener {
            contactLauncher.launch(Intent(this, ContactSelectViewActivity::class.java))
        }

        binding.recentOpenView.setOnClickListener {
            contactLauncher.launch(Intent(this, RecentSelectViewActivity::class.java))
        }

        binding.ivSearch.setOnClickListener {
            startActivity(Intent(this, SearchBlockActivity::class.java))
        }
    }

    private fun openSettingPopup() {
        val popupBinding = PopupUnblockAllBinding.inflate(layoutInflater)
        val popupWindow = getPopup2(popupBinding.root, binding.ivMore)
        popupBinding.searchSetting.setOnClickListener {
            popupWindow.dismiss()
            if (isDefaultDialer() && blockContact.isNotEmpty()) {
                blockContact.forEach {
                    unBlockContact(it.originalNumber, -1)
                }
                updateBlockList()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        AppOpenManager.submitSettingsActivityName(this)
        updateBlockList()
    }

    private fun updateBlockList() {
        if (isDefaultDialer()) {
            CoroutineScope(Dispatchers.IO).launch {
                blockContact = mutableListOf()
                
                val cursor: Cursor? =
                    contentResolver.query(
                        BlockedNumberContract.BlockedNumbers.CONTENT_URI, arrayOf(
                            BlockedNumberContract.BlockedNumbers.COLUMN_ID,
                            BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER,
                            BlockedNumberContract.BlockedNumbers.COLUMN_E164_NUMBER
                        ), null, null, null
                    )
                if (cursor != null) {
                    while (cursor.moveToNext()) {
                        val id = cursor.getString(0)
                        val originalNumber = cursor.getString(1)
                        val e164Number = cursor.getString(2)

                        val contactName =
                            if (hasPermissions(*CONTACT_PERMISSION)) getContactNameFromNumber(
                                originalNumber
                            ) else ""

                        val contact = BlockContact().apply {
                            this.id = id
                            this.originalNumber = originalNumber
                            this.e164Number = e164Number
                            this.contactName = contactName
                        }
                        blockContact.add(contact)
                    }
                    cursor.close()
                }
                CoroutineScope(Dispatchers.Main).launch {
                    updateView()
                    blockAdapter.updateList(blockContact)
                }
            }
        } else {
            binding.ivMore.visibility = View.GONE
        }
    }

    private fun getContactNameFromNumber(phoneNumber: String): String {
        val uri = Uri.withAppendedPath(
            ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
            Uri.encode(phoneNumber)
        )
        val projection = arrayOf(ContactsContract.PhoneLookup.DISPLAY_NAME)

        val cursor = contentResolver.query(uri, projection, null, null, null)

        var contactName: String? = null
        cursor?.use {
            if (it.moveToFirst()) {
                contactName = it.getString(it.getColumnIndexOrThrow(ContactsContract.PhoneLookup.DISPLAY_NAME))
            }
        }
        cursor?.close()
        return contactName ?: ""
    }

    private fun blockContact(number: String) {
        if (!isDefaultDialer()) {
            showPermissionDialog(getString(R.string.default_per)) {
                setPhoneDefault()
            }
            return
        }
        if (!BlockedNumberContract.isBlocked(applicationContext, number)) {
            val values = ContentValues().apply {
                put(BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER, number)
            }
            contentResolver.insert(BlockedNumberContract.BlockedNumbers.CONTENT_URI, values)

            binding.numberEdit.setText("")
            updateBlockList()
        }
    }

    private fun unBlockContact(number: String, position: Int) {
        if (!isDefaultDialer()) {
            showPermissionDialog(getString(R.string.default_per)) {
                setPhoneDefault()
            }
            return
        }
        val values = ContentValues()
        values.put(BlockedNumberContract.BlockedNumbers.COLUMN_ORIGINAL_NUMBER, number)
        val uri: Uri = contentResolver.insert(BlockedNumberContract.BlockedNumbers.CONTENT_URI, values)!!
        contentResolver.delete(uri, null, null);
        if (position != -1) {
            blockContact.removeAt(position)
            blockAdapter.notifyDataSetChanged()
        }
        updateView()
    }

    private fun updateView() {
        if (blockContact.isEmpty()) {
            binding.ivMore.visibility = View.GONE
        } else {
            binding.ivMore.visibility = View.VISIBLE
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    fun setDefaultCallerIdApp() {
        val roleManager = getSystemService(RoleManager::class.java)
        if (roleManager.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING)
            && !roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)
        ) {
            val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
            callIdLauncher.launch(intent)
        }
    }

    private fun setPhoneDefault() {
        if (getSystemService(TelecomManager::class.java).defaultDialerPackage != packageName) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val rm: RoleManager = getSystemService(ROLE_SERVICE) as RoleManager
                    if (rm.isRoleAvailable(RoleManager.ROLE_DIALER) && !rm.isRoleHeld(RoleManager.ROLE_DIALER)) {
                        val intent = rm.createRequestRoleIntent(RoleManager.ROLE_DIALER)
                        contactLauncher.launch(intent)
                    }
                } else {
                    contactLauncher.launch(Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).apply {
                        putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, packageName)
                    })
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
    }

    override fun networkStateChanged(state: NetworkChangeReceiver.NetworkState?) {
        super.networkStateChanged(state)
        if (state == NetworkChangeReceiver.NetworkState.CONNECTED && !AdsUtility.config.stopAllAd) {
            bannerAd(AdsUtility.config.adMob.settingsBannerId){}
        } else {
            binding.adContainer.gone()
        }
    }
}