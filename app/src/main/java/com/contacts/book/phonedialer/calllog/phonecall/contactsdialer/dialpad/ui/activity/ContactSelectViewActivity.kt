package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.app.role.RoleManager
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.telecom.TelecomManager
import android.text.Editable
import android.text.TextWatcher
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.content.res.AppCompatResources
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed.NewContactItem
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivityContactSelectViewBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.ContactSelectMiniAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.SelectContactAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.ContactViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.SelectionViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_MODEL
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.FROM_TYPE
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SPEED_NO
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.hideKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.showKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isDefaultDialer
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.showPermissionDialog
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.visible
import com.example.contact.utils.blockContactNumber
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.zhanghai.android.fastscroll.FastScroller
import me.zhanghai.android.fastscroll.FastScrollerBuilder
import me.zhanghai.android.fastscroll.ScrollingViewOnApplyWindowInsetsListener
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager

@AndroidEntryPoint
class ContactSelectViewActivity : BaseBindActivity<ActivityContactSelectViewBinding>() {

    private val contactViewModel: ContactViewModel by viewModels()
    private val selectionViewModel: SelectionViewModel by viewModels()
    private lateinit var contactSelectAdapter: SelectContactAdapter
    private lateinit var contactSelectMiniAdapter: ContactSelectMiniAdapter

    private lateinit var contactLauncher: ActivityResultLauncher<Intent>

    private var fromType = ""
    private var speedNo = ""

    override fun getViewBinding(): ActivityContactSelectViewBinding = ActivityContactSelectViewBinding.inflate(layoutInflater)

    override fun initData() {
        fromType = intent.getStringExtra(FROM_TYPE) ?: ""
        speedNo = intent.getStringExtra(SPEED_NO) ?: ""
        setupRecyclerView()
        setupAdapter()
        setupScope()
        setupEditText()
        setupClick()

    }

    private fun setupRecyclerView() {
        contactLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {}

        binding.selectedList.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.contactList.layoutManager = LinearLayoutManager(this)

        val fastScroller: FastScroller = createFastScroller(binding.contactList)
        binding.contactList.setOnApplyWindowInsetsListener(
            ScrollingViewOnApplyWindowInsetsListener(binding.contactList, fastScroller)
        )

        binding.searchEdit.setOnTouchListener { _, _ ->
            binding.contactList.stopScroll()
            binding.searchEdit.requestFocus()
            binding.searchEdit.showKeyboard()
            true
        }
    }

    private fun createFastScroller(recyclerView: RecyclerView): FastScroller {
        return FastScrollerBuilder(recyclerView, 1).setThumbDrawable(
            AppCompatResources.getDrawable(
                this, R.drawable.afs_thumb_stateful
            )!!
        ).setPopupTextProvider { _, position ->
            contactSelectAdapter.getPositionText(position)
        }.build()
    }

    private fun setupEditText() {
        binding.searchEdit.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                contactSelectAdapter.filter.filter(s)
                if (s.toString().isEmpty()) {
                    binding.closeBtn.gone()
                } else {
                    binding.closeBtn.visible()
                }
                Handler(Looper.getMainLooper()).postDelayed({
                    if (binding.searchEdit.text.toString().isNotEmpty() && contactSelectAdapter.itemCount == 0) {
                        binding.noResultData.visible()
                    } else {
                        binding.noResultData.gone()
                    }
                }, 200)
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })
        binding.searchEdit.requestFocus()
        binding.searchEdit.isFocusable = true
        binding.searchEdit.isFocusableInTouchMode = true
        binding.searchEdit.isCursorVisible = true
        Handler(Looper.getMainLooper()).postDelayed({
            showKeyboard(binding.searchEdit)
        }, 500)

        binding.contactList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (dy > 0) {
                    hideKeyboard()
                }
            }
        })
    }

    private fun setupAdapter() {
        contactSelectMiniAdapter = ContactSelectMiniAdapter(this) {
            contactSelectAdapter.removeItemFromList(it)
        }
        contactSelectAdapter = SelectContactAdapter(this, mutableListOf(), selectedListCallback = { list, type ->
            selectionViewModel.selectedList = list
            when (fromType) {
                "SpeedDial" -> {
                    val intent = if (speedNo.isNotEmpty()) {
                        Intent().putExtra(
                            CONTACT_MODEL, Gson().toJson(selectionViewModel.selectedList.toList().first())
                        ).putExtra(SPEED_NO, speedNo)
                    } else {
                        Intent().putExtra(
                            CONTACT_MODEL, Gson().toJson(selectionViewModel.selectedList.toList().first())
                        )
                    }
                    setResult(-1, intent)
                    finish()
                }

                "Existing" -> {
                    val intent = Intent().putExtra(
                        CONTACT_MODEL, Gson().toJson(selectionViewModel.selectedList.toList().first())
                    )
                    setResult(-1, intent)
                    finish()
                }

                else -> {
                    if (selectionViewModel.selectedList.isNotEmpty()) {
                        binding.selectedList.visible()
                        binding.doneBtn.visible()
                        binding.txtSetting.text = String.format(
                            getString(R.string.item_selected), selectionViewModel.selectedList.size.toString()
                        )
                    } else {
                        binding.selectedList.gone()
                        binding.doneBtn.gone()
                        binding.txtSetting.text = getString(R.string.select_contact)
                    }
                    contactSelectMiniAdapter.updateList(selectionViewModel.selectedList.toList())
                    if (type != 2) {
                        binding.selectedList.scrollToPosition(selectionViewModel.selectedList.size - 1)
                    }
                }
            }
        })
        binding.contactList.adapter = contactSelectAdapter
        binding.selectedList.adapter = contactSelectMiniAdapter
    }

    private fun setupScope() {
        lifecycleScope.launch {
            combine(
                contactViewModel.showFrequentlyContactList, contactViewModel.allNewContactFullList
            ) { frequentlyList, contactList -> frequentlyList to contactList }.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
                .collectLatest { (frequentlyContactedList, contactList) ->
                    if (!contactList.isLoading) {
                        withContext(Dispatchers.Main) {
                            if (contactList.items.isEmpty()) {
                                binding.noData.visible()
                            } else {
                                binding.noData.gone()
                            }
                        }
                        CoroutineScope(Dispatchers.IO).launch {
                            val fullList = contactList.items.filterNot { it.contact.isDeleted == 1 }
                            val favoriteContacts = fullList.filter { it.contact.starred == 1 }
                            val nonFavoriteContacts = fullList.filterNot { it.contact.starred == 1 }

                            val nonFavoriteNonFrequentContacts = if (!SharedPref.showFrequentlyList) {
                                nonFavoriteContacts
                            } else {
                                nonFavoriteContacts.filterNot { contact ->
                                    frequentlyContactedList.any { contactModel ->
                                        contactModel.numbers.any { accountDetail ->
                                            contact.numbers.any { accountDetail2 ->
                                                accountDetail.normalizedNumber == accountDetail2.normalizedNumber
                                            }
                                        }
                                    }
                                }
                            }

                            val groupedNonFavoriteContacts = nonFavoriteNonFrequentContacts.groupBy {
                                when {
                                    SharedPref.sortByContact -> it.contact.displayName.firstOrNull()?.uppercaseChar() ?: ' '

                                    it.conicalNames?.familyName?.isNotEmpty() == true -> it.conicalNames.familyName?.firstOrNull()?.uppercaseChar()
                                        ?: it.contact.displayName.firstOrNull()?.uppercaseChar() ?: ' '

                                    else -> it.contact.displayName.firstOrNull()?.uppercaseChar() ?: ' '
                                }
                            }.toSortedMap()

                            val contactItems = mutableListOf<NewContactItem>()

                            if (favoriteContacts.isNotEmpty()) {
                                val lang = changeLanguage(SharedPref.language)
                                contactItems.add(NewContactItem.Header(lang.getString(R.string.fav)))

                                favoriteContacts.sortedBy { contact ->
                                    if (SharedPref.sortByContact) {
                                        contact.contact.displayName.firstOrNull()?.uppercaseChar() ?: ' '
                                    } else {
                                        contact.conicalNames?.familyName?.firstOrNull()?.uppercaseChar() ?: contact.contact.displayName.firstOrNull()
                                            ?.uppercaseChar() ?: ' '
                                    }
                                }.forEach { contact ->
                                    contactItems.add(NewContactItem.Contact(contact))
                                }
                            }

                            if (SharedPref.showFrequentlyList) {
                                if (frequentlyContactedList.isNotEmpty()) {
                                    contactItems.add(NewContactItem.Header(getString(R.string.freq_cont)))
                                    frequentlyContactedList.sortedBy { contact ->
                                        if (SharedPref.sortByContact) {
                                            contact.contact.displayName.firstOrNull()?.uppercaseChar() ?: ' '
                                        } else {
                                            contact.conicalNames?.familyName?.firstOrNull()?.uppercaseChar()
                                                ?: contact.contact.displayName.firstOrNull()?.uppercaseChar() ?: ' '
                                        }
                                    }.forEach { contact ->
                                        contactItems.add(NewContactItem.Contact(contact))
                                    }
                                }
                            }
                            groupedNonFavoriteContacts.forEach { (letter, contacts) ->
                                contactItems.add(NewContactItem.Header(letter.toString()))
                                contacts.sortedBy { contact ->
                                    if (SharedPref.sortByContact) {
                                        contact.contact.displayName.firstOrNull()?.uppercaseChar() ?: ' '
                                    } else {
                                        contact.conicalNames?.familyName?.firstOrNull()?.uppercaseChar() ?: contact.contact.displayName.firstOrNull()
                                            ?.uppercaseChar() ?: ' '
                                    }
                                }.forEach { contact ->
                                    contactItems.add(NewContactItem.Contact(contact))
                                }
                            }
                            withContext(Dispatchers.Main) {
                                contactSelectAdapter.updateList(contactItems)
                                if (selectionViewModel.selectedList.isNotEmpty()) {
                                    contactSelectAdapter.updateSelection(selectionViewModel.selectedList)
                                }
                            }
                        }
                    }
                }
        }
    }

    private fun setupClick() {
        binding.ivBack.setOnClickListener {
            onBackPressed()
        }
        binding.doneBtn.setOnClickListener {
            if (isDefaultDialer()) {
                for (i in selectionViewModel.selectedList) {
                    i.numbers.forEach {
                        selectionViewModel.blockSelectedList.add(it.number)
                    }
                }
                blockContactNumber(selectionViewModel.blockSelectedList) {
                    setResult(-1)
                    finish()
                }
            } else {
                showPermissionDialog(getString(R.string.default_per)) {
                    setPhoneDefault()
                }
            }
        }
        binding.closeBtn.setOnClickListener {
            binding.searchEdit.setText("")
            binding.noResultData.gone()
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
        if (fromType == "Existing" || fromType == "SpeedDial") AppOpenManager.submitMainActivityName(this)
        else AppOpenManager.submitSettingsActivityName(this)
    }

    override fun networkStateChanged(state: NetworkChangeReceiver.NetworkState?) {
        super.networkStateChanged(state)
        if (state == NetworkChangeReceiver.NetworkState.CONNECTED && !AdsUtility.config.stopAllAd) {
            bannerAd(AdsUtility.config.adMob.settingsBannerId){}
        } else {
            binding.adContainer.gone()
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
    }
}