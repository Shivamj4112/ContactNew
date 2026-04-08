package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.fragment

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Dialog
import android.app.role.RoleManager
import android.content.Intent
import android.graphics.Color
import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.telecom.TelecomManager
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.TextView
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
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.RecentState
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.UpdateCallFilter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.anum.CallType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.BottomsheetDialogCalllogFilterBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.FragmentRecentBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity.DailPadActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity.RecentListActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.RecentAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.ContactViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.EXTRA_PKG
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.FULL_NUMBER
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.LOG_PERMISSION_GRANTED
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.NORMAL_NUMBER
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.NOTIFICATION_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.RECENT_SEARCH_OFF
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.checkRunTimePermission
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.hideKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.hasPermissions
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isDefaultDialer
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isXiomi
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.visible
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.xiomiBackgroundStartAllowed
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.xiomiShowOnLockScreenAllowed
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.zhanghai.android.fastscroll.FastScroller
import me.zhanghai.android.fastscroll.FastScrollerBuilder
import me.zhanghai.android.fastscroll.ScrollingViewOnApplyWindowInsetsListener
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@AndroidEntryPoint
open class RecentFragment : BaseFragment<FragmentRecentBinding>() {

    private val contactViewModel: ContactViewModel by activityViewModels()
    private lateinit var recentAdapter: RecentAdapter
    private lateinit var contactLauncher: ActivityResultLauncher<Intent>
    private lateinit var startForResult: ActivityResultLauncher<Intent>
    private lateinit var launcher: ActivityResultLauncher<Intent>
    private lateinit var settingsLauncher: ActivityResultLauncher<Intent>

    lateinit var dialog: Dialog
    private var recentItemText = ""
    private var bottomPadding = 0

    override fun getBindingView() = FragmentRecentBinding.inflate(layoutInflater)

    override fun initData() {
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }
        setupLauncher()
        setupRecyclerView()
        setupAdapter()
        setupScope()
        setupClick()
        if (requireContext().isDefaultDialer()) {
            setXiomiCall()
        } else if (SharedPref.defaultPopup && contactViewModel.myPos == 1) {
            setPhoneDefault()
        }
    }

    private fun setupRecyclerView() {
        binding.recentList.layoutManager = LinearLayoutManager(requireContext())

        val fastScroller: FastScroller = createFastScroller(binding.recentList)
        binding.recentList.setOnApplyWindowInsetsListener(
            ScrollingViewOnApplyWindowInsetsListener(
                binding.recentList, fastScroller
            )
        )

        binding.apply {
            bottomPadding = recentList.paddingBottom
            val rootView =
                requireActivity().window.decorView.findViewById<View>(android.R.id.content)
            rootView.viewTreeObserver.addOnGlobalLayoutListener {
                val rect = Rect()
                rootView.getWindowVisibleDisplayFrame(rect)
                val screenHeight = rootView.height
                val keypadHeight = screenHeight - rect.bottom

                if (keypadHeight > screenHeight * 0.15) {
                    recentList.clipToPadding = false
                    recentList.setPadding(
                        recentList.paddingLeft, recentList.paddingTop,
                        recentList.paddingRight, keypadHeight
                    )
                } else {
                    recentList.clipToPadding = true
                    recentList.setPadding(
                        recentList.paddingLeft, recentList.paddingTop,
                        recentList.paddingRight, bottomPadding
                    )
                }
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupClick() {
        binding.apply {
            permissionGrant.setOnClickListener {
                if (!requireContext().isDefaultDialer()) {
                    setPhoneDefault()
                } else {
                    requireContext().checkRunTimePermission(*LOG_PERMISSION_GRANTED) { onDone ->
                        if (onDone) {
                            binding.progressBar.visible()
                            permissionView.gone()
                            CoroutineScope(Dispatchers.IO).launch {
                                contactViewModel.getCursorData()
                            }
                            requireContext().checkRunTimePermission(*NOTIFICATION_PERMISSION) {}
                        }
                    }
                }
            }
            allowBtn.setOnClickListener {
                permissionGrant.performClick()
            }

            edtSearch.addTextChangedListener {
                it?.let {
                    val searchString = it.toString().trim()
                    recentAdapter.filter.filter(searchString)

                    Handler(Looper.getMainLooper()).postDelayed({
                        if (binding.edtSearch.text.toString().isNotEmpty()
                            && recentAdapter.itemCount == 0
                        ) {
                            EventBus.getDefault().post("RecentSNResult")
                            binding.noResultData.visible()
                        } else {
                            EventBus.getDefault().post("RecentSYResult")
                            binding.noResultData.gone()
                        }
                    }, 200)
                }
            }

            edtSearch.setOnTouchListener { v, event ->
                if (event.action == MotionEvent.ACTION_DOWN) {
                    contactViewModel.searchModeOn = true
                    binding.llFilter.gone()
                }
                false
            }

            llFilter.setOnClickListener {
                if (requireActivity().hasPermissions(*LOG_PERMISSION_GRANTED)) {
                    initFilterDialog()
                }
            }

            ivDial.setOnClickListener {
                startActivity(Intent(requireContext(), DailPadActivity::class.java))
            }

        }
    }

    private fun setupAdapter() {
        recentAdapter = RecentAdapter(
            requireContext(),
            mutableListOf(),
            moreItemCallback = { recent ->
                contactLauncher.launch(
                    Intent(requireContext(), RecentListActivity::class.java)
                        .putExtra(FULL_NUMBER, recent.recent.phoneNumber)
                        .putExtra(NORMAL_NUMBER, recent.recent.normalizeNumber)
                )
            }
        )
        binding.recentList.adapter = recentAdapter
    }

    private fun setupLauncher() {
        settingsLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {}

        startForResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == Activity.RESULT_OK) {
                    contactViewModel.getCursorData()
                    SharedPref.defaultPopup = true
                    binding.sortPermissionView.gone()
                    setXiomiCall()
                }
            }

        contactLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == AppCompatActivity.RESULT_OK) {
                    updateCallLogFlow()
                }
            }

        launcher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                if (requireContext().xiomiShowOnLockScreenAllowed() &&
                    requireContext().xiomiBackgroundStartAllowed()
                ) {
                    if (::dialog.isInitialized) {
                        try {
                            if (dialog.isShowing) {
                                dialog.dismiss()
                            }
                        } catch (e: WindowManager.BadTokenException) {
                            e.printStackTrace()
                        }
                    }
                }
            }
    }

    private fun setXiomiCall() {
        if (isXiomi()) {
            if (!requireContext().xiomiShowOnLockScreenAllowed() || !requireContext().xiomiBackgroundStartAllowed()) {
                openXiomiPermissionDialog {
                    val intent = Intent("miui.intent.action.APP_PERM_EDITOR")
                    intent.setClassName(
                        "com.miui.securitycenter",
                        "com.miui.permcenter.permissions.PermissionsEditorActivity"
                    )
                    intent.putExtra(EXTRA_PKG, requireContext().packageName)
                    launcher.launch(intent)
                }
            }
        }
    }

    private fun openXiomiPermissionDialog(callBack: () -> Unit) {
        dialog = Dialog(requireContext())
        val view = layoutInflater.inflate(R.layout.xiomi_permission_dialog, null)
        dialog.setContentView(view)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.setCancelable(false)
        val tvOkay = view.findViewById<TextView>(R.id.tv_okay)
        tvOkay.setOnClickListener { callBack.invoke() }
        dialog.show()
    }


    private fun createFastScroller(recyclerView: RecyclerView): FastScroller {
        return FastScrollerBuilder(recyclerView, 2)
            .setThumbDrawable(
                AppCompatResources.getDrawable(requireContext(), R.drawable.afs_thumb_stateful)!!
            ).setPopupTextProvider { _, position ->
                recentItemText = recentAdapter.getPositionText(position)
                return@setPopupTextProvider recentItemText
            }.build()
    }

    private fun setupScope() {
        updateCallLogFlow()
    }

    private fun updateCallLogFlow() {
        lifecycleScope.launch {
            contactViewModel.filterCallLog.flowWithLifecycle(lifecycle, Lifecycle.State.STARTED)
                .collectLatest {
                    CoroutineScope(Dispatchers.IO).launch {
                        contactViewModel.getFilteredRecentFlow(it.callType)
                            .collectLatest { recentList ->
                                withContext(Dispatchers.Main) {
                                    updateAdapterData(recentList, it.callType)
                                }
                            }
                    }
                }
        }
    }

    private fun updateAdapterData(recentList: RecentState, callType: CallType) {
        if (contactViewModel.callType == callType) {
            CoroutineScope(Dispatchers.Main).launch {
                if (!recentList.isLoading) {
                    binding.progressBar.gone()
                    if (recentList.items.isNotEmpty()) {
                        binding.noData.gone()
                        binding.permissionView.gone()
                        if (!requireContext().hasPermissions(*LOG_PERMISSION_GRANTED)
                            || !requireContext().hasPermissions(*NOTIFICATION_PERMISSION)
                            || !requireContext().isDefaultDialer()
                        ) {
                            binding.sortPermissionView.visible()
                        } else {
                            binding.sortPermissionView.gone()
                        }
                    } else {
                        if (!requireContext().hasPermissions(*LOG_PERMISSION_GRANTED)) {
                            checkPermission()
                        } else {
                            binding.noData.visible()
                        }
                    }
                    recentAdapter.updateList(recentList.items)
                    recentAdapter.notifyDataSetChanged()
                    if (recentList.items.isEmpty()) {
                        contactViewModel.noDataForRecent(false)
                    } else {
                        contactViewModel.noDataForRecent(true)
                    }
                } else {
                    if (requireContext().hasPermissions(*LOG_PERMISSION_GRANTED)) {
                        binding.progressBar.visible()
                    }
                }
            }
        }
    }

    private fun checkPermission() {
        if (!requireContext().isDefaultDialer()) {
            binding.txt1.text = getString(R.string.recent_permission)
            binding.permissionGrant.text = getString(R.string.give_access_recent)
        } else {
            binding.txt1.text = getString(R.string.call_log_permission)
            binding.permissionGrant.text = getString(R.string.allow_permission)
        }
        if (requireContext().hasPermissions(*LOG_PERMISSION_GRANTED)) {
            binding.permissionView.gone()
        } else {
            binding.permissionView.visible()
        }
    }

    private fun setPhoneDefault() {
        if (requireContext().getSystemService(TelecomManager::class.java).defaultDialerPackage != requireContext().packageName) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val rm: RoleManager =
                        requireContext().getSystemService(AppCompatActivity.ROLE_SERVICE) as RoleManager
                    if (rm.isRoleAvailable(RoleManager.ROLE_DIALER) && !rm.isRoleHeld(RoleManager.ROLE_DIALER)) {
                        val intent = rm.createRequestRoleIntent(RoleManager.ROLE_DIALER)
                        startForResult.launch(intent)
                    }
                } else {
                    startForResult.launch(Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).apply {
                        putExtra(
                            TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME,
                            requireContext().packageName
                        )
                    })
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    private fun initFilterDialog() {
        val filterDialog = BottomSheetDialog(requireContext(), R.style.BottomSheetDialog)
        val inflater = LayoutInflater.from(requireContext())
        val filterBinding = BottomsheetDialogCalllogFilterBinding.inflate(inflater, null, false)
        filterDialog.setContentView(filterBinding.root)
        filterDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        filterDialog.setCancelable(true)

        filterBinding.allCallsCheck.isSelected = false
        filterBinding.allMissedCheck.isSelected = false
        filterBinding.allRejectCheck.isSelected = false
        filterBinding.allOutgoingCheck.isSelected = false
        filterBinding.allIncomingCheck.isSelected = false

        when (contactViewModel.callType) {
            CallType.ALL -> filterBinding.allCallsCheck.isSelected = true
            CallType.MISSED -> filterBinding.allMissedCheck.isSelected = true
            CallType.REJECTED -> filterBinding.allRejectCheck.isSelected = true
            CallType.OUTGOING -> filterBinding.allOutgoingCheck.isSelected = true
            CallType.INCOMING -> filterBinding.allIncomingCheck.isSelected = true
        }

        filterBinding.allCallsFilter.setOnClickListener {
            filterBinding.allCallsCheck.isSelected = true
            filterBinding.allMissedCheck.isSelected = false
            filterBinding.allRejectCheck.isSelected = false
            filterBinding.allOutgoingCheck.isSelected = false
            filterBinding.allIncomingCheck.isSelected = false
        }
        filterBinding.missedCallsFilter.setOnClickListener {
            filterBinding.allCallsCheck.isSelected = false
            filterBinding.allMissedCheck.isSelected = true
            filterBinding.allRejectCheck.isSelected = false
            filterBinding.allOutgoingCheck.isSelected = false
            filterBinding.allIncomingCheck.isSelected = false
        }
        filterBinding.rejectCallsFilter.setOnClickListener {
            filterBinding.allCallsCheck.isSelected = false
            filterBinding.allMissedCheck.isSelected = false
            filterBinding.allRejectCheck.isSelected = true
            filterBinding.allOutgoingCheck.isSelected = false
            filterBinding.allIncomingCheck.isSelected = false
        }
        filterBinding.outgoingCallsFilter.setOnClickListener {
            filterBinding.allCallsCheck.isSelected = false
            filterBinding.allMissedCheck.isSelected = false
            filterBinding.allRejectCheck.isSelected = false
            filterBinding.allOutgoingCheck.isSelected = true
            filterBinding.allIncomingCheck.isSelected = false
        }
        filterBinding.incomingCallsFilter.setOnClickListener {
            filterBinding.allCallsCheck.isSelected = false
            filterBinding.allMissedCheck.isSelected = false
            filterBinding.allRejectCheck.isSelected = false
            filterBinding.allOutgoingCheck.isSelected = false
            filterBinding.allIncomingCheck.isSelected = true
        }
        filterBinding.cancelBtn.setOnClickListener {
            filterDialog.dismiss()
        }

        filterBinding.okBtn.setOnClickListener {
            if (filterBinding.allCallsCheck.isSelected) {
                contactViewModel.setFilterCallLog(
                    UpdateCallFilter(
                        CallType.ALL,
                        SharedPref.showBlockList
                    )
                )
                binding.txtFilterType.text = getString(R.string.all_calls)
            } else if (filterBinding.allMissedCheck.isSelected) {
                contactViewModel.setFilterCallLog(
                    UpdateCallFilter(
                        CallType.MISSED,
                        SharedPref.showBlockList
                    )
                )
                binding.txtFilterType.text = getString(R.string.missed_calls)
            } else if (filterBinding.allRejectCheck.isSelected) {
                contactViewModel.setFilterCallLog(
                    UpdateCallFilter(
                        CallType.REJECTED,
                        SharedPref.showBlockList
                    )
                )
                binding.txtFilterType.text = getString(R.string.reject_calls)
            } else if (filterBinding.allOutgoingCheck.isSelected) {
                contactViewModel.setFilterCallLog(
                    UpdateCallFilter(
                        CallType.OUTGOING,
                        SharedPref.showBlockList
                    )
                )
                binding.txtFilterType.text = getString(R.string.outgoing_calls)
            } else if (filterBinding.allIncomingCheck.isSelected) {
                contactViewModel.setFilterCallLog(
                    UpdateCallFilter(
                        CallType.INCOMING,
                        SharedPref.showBlockList
                    )
                )
                binding.txtFilterType.text = getString(R.string.incoming_calls)
            }
            filterDialog.dismiss()
        }
        filterDialog.show()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onSearchContact(event: String) {
        when (event) {
            RECENT_SEARCH_OFF -> {
                contactViewModel.searchModeOn = false
                binding.llFilter.visible()
                binding.edtSearch.setText("")
                binding.edtSearch.clearFocus()
                binding.noResultData.gone()
                requireContext().hideKeyboard(binding.edtSearch)
            }
        }
    }
}