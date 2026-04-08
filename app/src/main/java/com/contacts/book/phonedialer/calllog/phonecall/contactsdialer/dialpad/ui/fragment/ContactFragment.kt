package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.fragment


import android.annotation.SuppressLint
import android.app.Activity
import android.app.role.RoleManager
import android.content.Intent
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.telecom.TelecomManager
import android.view.MotionEvent
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseFragment
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed.NewContactItem
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.FragmentContactBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity.AddEditContactActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity.ContactDetailActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.ContactAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.ContactViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_SEARCH_OFF
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_TYPE
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.RAW_ID
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.changeLanguage
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.checkRunTimePermission
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.hideKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.visible
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.hasPermissions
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
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@AndroidEntryPoint
class ContactFragment : BaseFragment<FragmentContactBinding>() {

    private val contactViewModel: ContactViewModel by activityViewModels()
    private lateinit var contactAdapter: ContactAdapter
    private lateinit var startForResult: ActivityResultLauncher<Intent>
    private lateinit var settingsLauncher: ActivityResultLauncher<Intent>
    private var bottomPadding = 0
    private lateinit var contactLauncher: ActivityResultLauncher<Intent>

    override fun getBindingView() = FragmentContactBinding.inflate(layoutInflater)

    @SuppressLint("ClickableViewAccessibility")
    override fun initData() {
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }

        startForResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                if (it.resultCode == Activity.RESULT_OK) {
                    contactViewModel.getCursorData()
                }
            }

        settingsLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {}

        binding.edtSearch.addTextChangedListener {
            it?.let {
                val searchString = it.toString().trim()
                contactAdapter.filter.filter(searchString)

                Handler(Looper.getMainLooper()).postDelayed({
                    if (binding.edtSearch.text.toString()
                            .isNotEmpty() && contactAdapter.itemCount == 0
                    ) {
                        EventBus.getDefault().post("ContactSNResult")
                        binding.noResultData.visible()
                    } else {
                        EventBus.getDefault().post("ContactSYResult")
                        binding.noResultData.gone()
                    }
                }, 200)
            }
        }

        binding.edtSearch.setOnTouchListener { v, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                contactViewModel.searchModeOn = true
            }
            false
        }

        binding.edtSearch.setOnFocusChangeListener { v, hasFocus ->
            if (hasFocus) {
            } else {
            }
        }



        setupRecyclerView()
        setupAdapter()
        setupScope()
        setupClick()

        contactLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            }
    }

    private fun setupRecyclerView() {
        binding.header.text =
            String.format(getString(R.string.pre_dec), getString(R.string.contact_per))
        binding.apply {
            contactList.layoutManager = LinearLayoutManager(requireContext())
            val fastScroller: FastScroller = createFastScroller(contactList)
            contactList.setOnApplyWindowInsetsListener(
                ScrollingViewOnApplyWindowInsetsListener(contactList, fastScroller)
            )

            bottomPadding = contactList.paddingBottom
            val rootView =
                requireActivity().window.decorView.findViewById<View>(android.R.id.content)
            rootView.viewTreeObserver.addOnGlobalLayoutListener {
                val rect = Rect()
                rootView.getWindowVisibleDisplayFrame(rect)
                val screenHeight = rootView.height
                val keypadHeight = screenHeight - rect.bottom

                if (keypadHeight > screenHeight * 0.15) {
                    contactList.clipToPadding = false
                    contactList.setPadding(
                        contactList.paddingLeft,
                        contactList.paddingTop,
                        contactList.paddingRight,
                        keypadHeight
                    )
                } else {
                    contactList.clipToPadding = true
                    contactList.setPadding(
                        contactList.paddingLeft,
                        contactList.paddingTop,
                        contactList.paddingRight,
                        bottomPadding
                    )
                }
            }
        }
    }

    private fun createFastScroller(recyclerView: RecyclerView): FastScroller {
        return FastScrollerBuilder(recyclerView, 1).setThumbDrawable(
            AppCompatResources.getDrawable(
                requireContext(), R.drawable.afs_thumb_stateful
            )!!
        ).setPopupTextProvider { _, position ->
            contactAdapter.getPositionText(position)
        }.build()
    }

    private fun setupAdapter() {
        contactAdapter = ContactAdapter(mutableListOf(), moreItemCallback = { contact ->
            startActivity(
                Intent(requireContext(), ContactDetailActivity::class.java).putExtra(
                    RAW_ID,
                    contact.contact.rawId
                )
            )
        })
        binding.contactList.adapter = contactAdapter
    }

    private fun setupScope() {
        lifecycleScope.launch {
            combine(
                contactViewModel.showFrequentlyContactList, contactViewModel.allNewContactFullList
            ) { frequentlyList, contactList -> frequentlyList to contactList }.flowWithLifecycle(
                lifecycle,
                Lifecycle.State.STARTED
            )
                .collectLatest { (frequentlyContactedList, contactList) ->
                    if (!contactList.isLoading) {
                        if (contactList.items.isNotEmpty()) {
                            contactViewModel.noDataForContact(true)
                            binding.permissionView.gone()
                            binding.ivAdd.visible()
                            binding.noData.gone()
                            if (!requireActivity().hasPermissions(*CONTACT_PERMISSION)) {
                                binding.sortPermissionView.visible()
                            } else {
                                binding.sortPermissionView.gone()
                            }
                        } else {
                            contactViewModel.noDataForContact(false)
                            if (!requireActivity().hasPermissions(*CONTACT_PERMISSION)) {
                                checkPermission()
                            } else {
                                binding.noData.visible()
                            }
                        }
                        CoroutineScope(Dispatchers.IO).launch {
                            val fullList = contactList.items.filterNot { it.contact.isDeleted == 1 }
                            val favoriteContacts = fullList.filter { it.contact.starred == 1 }

                            val nonFavoriteContacts = fullList.filterNot { it.contact.starred == 1 }
                            val nonFavoriteNonFrequentContacts =
                                if (!SharedPref.showFrequentlyList) {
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
                            val groupedNonFavoriteContacts =
                                nonFavoriteNonFrequentContacts.groupBy {
                                    when {
                                        SharedPref.sortByContact -> it.contact.displayName.firstOrNull()
                                            ?.uppercaseChar() ?: ' '

                                        it.conicalNames?.familyName?.isNotEmpty() == true -> it.conicalNames.familyName?.firstOrNull()
                                            ?.uppercaseChar()
                                            ?: it.contact.displayName.firstOrNull()?.uppercaseChar()
                                            ?: ' '

                                        else -> it.contact.displayName.firstOrNull()
                                            ?.uppercaseChar() ?: ' '
                                    }
                                }.toSortedMap()
                            val contactItems = mutableListOf<NewContactItem>()

                            if (favoriteContacts.isNotEmpty()) {
                                val lang = requireActivity().changeLanguage(SharedPref.language)
                                contactItems.add(NewContactItem.Header(lang.getString(R.string.fav)))

                                favoriteContacts.sortedBy { contact ->
                                    if (SharedPref.sortByContact) {
                                        contact.contact.displayName.firstOrNull()?.uppercaseChar()
                                            ?: ' '
                                    } else {
                                        contact.conicalNames?.familyName?.firstOrNull()
                                            ?.uppercaseChar()
                                            ?: contact.contact.displayName.firstOrNull()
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
                                            contact.contact.displayName.firstOrNull()
                                                ?.uppercaseChar() ?: ' '
                                        } else {
                                            contact.conicalNames?.familyName?.firstOrNull()
                                                ?.uppercaseChar()
                                                ?: contact.contact.displayName.firstOrNull()
                                                    ?.uppercaseChar() ?: ' '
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
                                        contact.contact.displayName.firstOrNull()?.uppercaseChar()
                                            ?: ' '
                                    } else {
                                        contact.conicalNames?.familyName?.firstOrNull()
                                            ?.uppercaseChar()
                                            ?: contact.contact.displayName.firstOrNull()
                                                ?.uppercaseChar() ?: ' '
                                    }
                                }.forEach { contact ->
                                    contactItems.add(NewContactItem.Contact(contact))
                                }
                            }
                            withContext(Dispatchers.Main) {
                                binding.progressBar.gone()
                                contactAdapter.updateList(contactItems)
                            }
                        }
                    } else {
                        if (requireActivity().hasPermissions(*CONTACT_PERMISSION)) {
                            binding.progressBar.visible()
                        }
                    }
                }

        }
    }

    private fun checkPermission() {
        if (requireActivity().hasPermissions(*CONTACT_PERMISSION)) {
            binding.permissionView.gone()
            binding.ivAdd.visible()
        } else {
            binding.permissionView.visible()
            binding.ivAdd.gone()
        }
    }

    private fun setupClick() {
        binding.apply {
            permissionGrant.setOnClickListener {
                requireActivity().checkRunTimePermission(*CONTACT_PERMISSION) { onDone ->
                    if (onDone) {
                        updateCode()
                    }
                }
            }
            allowBtn.setOnClickListener {
                permissionGrant.performClick()
            }
        }

        binding.ivAdd.setOnClickListener {
            if (requireActivity().hasPermissions(*CONTACT_PERMISSION)) {
                val intent = Intent(requireContext(), AddEditContactActivity::class.java)
                intent.putExtra(CONTACT_TYPE, "Add")
                contactLauncher.launch(intent)
            }
        }
    }

    private fun updateCode() {
        binding.progressBar.visible()
        binding.permissionView.gone()
        binding.ivAdd.visible()
        CoroutineScope(Dispatchers.IO).launch {
            contactViewModel.getCursorData()
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onSearchContact(event: String) {
        when (event) {
            CONTACT_SEARCH_OFF -> {
                contactViewModel.searchModeOn = false
                binding.edtSearch.setText("")
                binding.edtSearch.clearFocus()
                binding.noResultData.gone()
                requireContext().hideKeyboard(binding.edtSearch)
            }
        }
    }
}