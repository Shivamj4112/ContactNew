package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.app.role.RoleManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.telecom.TelecomManager
import android.text.Editable
import android.text.TextWatcher
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivityRecentSelectViewBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.RecentSelectMiniAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.SelectRecentAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.ContactViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.SelectionViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.hideKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.showKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isDefaultDialer
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.showPermissionDialog
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.visible
import com.example.contact.utils.blockContactNumber
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.zhanghai.android.fastscroll.FastScroller
import me.zhanghai.android.fastscroll.FastScrollerBuilder
import me.zhanghai.android.fastscroll.ScrollingViewOnApplyWindowInsetsListener
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager

@AndroidEntryPoint
class RecentSelectViewActivity : BaseBindActivity<ActivityRecentSelectViewBinding>() {
    private val contactViewModel: ContactViewModel by viewModels()
    private val selectionViewModel: SelectionViewModel by viewModels()
    private lateinit var recentSelectAdapter: SelectRecentAdapter
    private lateinit var recentSelectMiniAdapter: RecentSelectMiniAdapter

    private lateinit var contactLauncher: ActivityResultLauncher<Intent>

    override fun getViewBinding() = ActivityRecentSelectViewBinding.inflate(layoutInflater)

    override fun initData() {
        setupRecyclerView()
        setupAdapter()
        setupEditText()
        setupScope()
        setupClick()
    }

    private fun setupClick() {
        contactLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            }

        binding.ivBack.setOnClickListener {
            onBackPressed()
        }

        binding.doneBtn.setOnClickListener {
            if (isDefaultDialer()) {
                for (i in selectionViewModel.selectedListForRecent) {
                    selectionViewModel.blockSelectedListForRecent.add(i.recent.phoneNumber)
                }
                blockContactNumber(selectionViewModel.blockSelectedListForRecent) {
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
                    val rm: RoleManager =
                        getSystemService(ROLE_SERVICE) as RoleManager
                    if (rm.isRoleAvailable(RoleManager.ROLE_DIALER) && !rm.isRoleHeld(RoleManager.ROLE_DIALER)) {
                        val intent = rm.createRequestRoleIntent(RoleManager.ROLE_DIALER)
                        contactLauncher.launch(intent)
                    }
                } else {
                    contactLauncher.launch(Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).apply {
                        putExtra(
                            TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME,
                            packageName
                        )
                    })
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun setupRecyclerView() {
        binding.selectedList.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.recentList.layoutManager = LinearLayoutManager(this)
        val fastScroller: FastScroller = createFastScroller(binding.recentList)
        binding.recentList.setOnApplyWindowInsetsListener(
            ScrollingViewOnApplyWindowInsetsListener(binding.recentList, fastScroller)
        )

        binding.searchEdit.setOnTouchListener { _, _ ->
            binding.recentList.stopScroll()
            binding.searchEdit.requestFocus()
            binding.searchEdit.showKeyboard()
            true
        }
    }

    private fun createFastScroller(recyclerView: RecyclerView): FastScroller {
        return FastScrollerBuilder(recyclerView, 1)
            .setThumbDrawable(
                AppCompatResources.getDrawable(
                    this,
                    R.drawable.afs_thumb_stateful
                )!!
            ).setPopupTextProvider { _, position ->
                recentSelectAdapter.getPositionText(position)
            }.build()
    }

    private fun setupEditText() {
        binding.searchEdit.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                recentSelectAdapter.filter.filter(s)
                if (s.toString().isEmpty()) {
                    binding.closeBtn.gone()
                } else {
                    binding.closeBtn.visible()
                }

                Handler(Looper.getMainLooper()).postDelayed({
                    if (binding.searchEdit.text.toString().isNotEmpty()
                        && recentSelectAdapter.itemCount == 0
                    ) {
                        binding.noResultData.visible()
                    } else {
                        binding.noResultData.gone()
                    }
                }, 200)
            }

            override fun afterTextChanged(s: Editable?) {}
        })
        binding.searchEdit.requestFocus()
        binding.searchEdit.isFocusable = true
        binding.searchEdit.isFocusableInTouchMode = true
        binding.searchEdit.isCursorVisible = true
        Handler(Looper.getMainLooper()).postDelayed({
            showKeyboard(binding.searchEdit)
        }, 500)

        binding.recentList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                if (dy > 0) {
                    hideKeyboard()
                }
            }
        })
    }

    private fun setupAdapter() {
        recentSelectMiniAdapter = RecentSelectMiniAdapter(this) {
            recentSelectAdapter.removeItemFromList(it)
        }
        recentSelectAdapter = SelectRecentAdapter(
            this,
            mutableListOf(),
            selectedListCallback = { recentIdList, type ->
                selectionViewModel.selectedListForRecent = recentIdList
                if (selectionViewModel.selectedListForRecent.isNotEmpty()) {
                    binding.selectedList.visible()
                    binding.doneBtn.visible()
                    binding.txtSetting.text =
                        String.format(
                            getString(R.string.maxSelect),
                            selectionViewModel.selectedListForRecent.size
                        )
                } else {
                    binding.selectedList.gone()
                    binding.doneBtn.gone()
                    binding.txtSetting.text = getString(R.string.recent)
                }
                recentSelectMiniAdapter.updateList(recentIdList.toList())
                if (type != 2) {
                    binding.selectedList.scrollToPosition(recentIdList.size - 1)
                }
            }
        )
        binding.recentList.adapter = recentSelectAdapter
        binding.selectedList.adapter = recentSelectMiniAdapter
    }

    private fun setupScope() {
        lifecycleScope.launch {
            contactViewModel.allRecentList.collect { recentList ->
                withContext(Dispatchers.Main) {
                    if (!recentList.isLoading) {
                        if (recentList.items.isEmpty()) {
                            binding.noData.visible()
                        } else {
                            binding.noData.gone()
                        }
                    }
                    recentSelectAdapter.updateList(recentList.items)
                    if (selectionViewModel.selectedListForRecent.isNotEmpty()) {
                        recentSelectAdapter.updateSelection(selectionViewModel.selectedListForRecent)
                    }
                }
            }
        }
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