package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Handler
import android.os.Looper
import androidx.activity.viewModels
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed.RecentItem
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivityHistoryBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.BottomsheetDialogRecyclerDeleteBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.HistoryAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.ContactViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.FULL_NUMBER
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.LOG_PERMISSION_GRANTED
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.NORMAL_NUMBER
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.checkRunTimePermission
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.hasPermissions
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.showPermissionDialog
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.visible
import com.google.android.material.bottomsheet.BottomSheetDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager

@AndroidEntryPoint
class HistoryActivity : BaseBindActivity<ActivityHistoryBinding>() {
    private val contactViewModel: ContactViewModel by viewModels()

    private var selectedList: MutableSet<RecentItem.Recent> = mutableSetOf()
    private var selectedListForDelete: ArrayList<String> = arrayListOf()
    private lateinit var recentWithoutGroupAdapter: HistoryAdapter
    var number: ArrayList<String> = arrayListOf()
    private var normNumber: ArrayList<String> = arrayListOf()

    override fun getViewBinding(): ActivityHistoryBinding =
        ActivityHistoryBinding.inflate(layoutInflater)

    override fun initData() {
        binding.rvHistory.layoutManager = LinearLayoutManager(this)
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
                        String.format(getString(R.string.item_selected), selectList.size)
                    if (!binding.bottomBar.isVisible)
                        binding.bottomBar.visible()
                } else {
                    binding.selectedTxt.text = getString(R.string.select_items)
                    binding.bottomBar.gone()
                }
            })
        binding.rvHistory.adapter = recentWithoutGroupAdapter

        number = intent.getStringArrayListExtra(FULL_NUMBER) ?: arrayListOf()
        normNumber = intent.getStringArrayListExtra(NORMAL_NUMBER) ?: arrayListOf()

        setupScope(normNumber)
        setupClick()
    }

    private fun showToolBottomBar(isShow: Boolean) {
        if (isShow) {
            binding.subToolbar.visible()
            binding.bottomBar.visible()
        } else {
            binding.checkBoxSelector.isSelected = false
            binding.subToolbar.gone()
            binding.bottomBar.gone()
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
                        binding.ivDelete.gone()
                        binding.noHistoryView.visible()
                    } else {
                        binding.noHistoryView.gone()
                        binding.ivDelete.visible()
                    }
                    recentWithoutGroupAdapter.updateList(it.items)
                }
            }
        }
    }

    override fun onBackPressed() {
        if (binding.subToolbar.isVisible) {
            showToolBottomBar(false)
            recentWithoutGroupAdapter.setAllSelection(
                selection = false, checkBoxVisibility = false
            )
        } else {
            finish()
        }
    }


    private fun setupClick() {
        binding.ivBack.setOnClickListener {
            onBackPressed()
        }

        binding.checkBoxSelector.setOnClickListener {
            binding.checkBoxSelector.isSelected = !binding.checkBoxSelector.isSelected
            if (binding.checkBoxSelector.isSelected) {
                recentWithoutGroupAdapter.setAllSelection(
                    selection = true, checkBoxVisibility = true
                )
            } else {
                recentWithoutGroupAdapter.setAllSelection(
                    selection = false, checkBoxVisibility = true
                )
            }
        }

        binding.ivDelete.setOnClickListener {
            binding.checkBoxSelector.isSelected = false
            showToolBottomBar(true)
            recentWithoutGroupAdapter.setAllSelection(
                selection = false, checkBoxVisibility = true
            )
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
            showToolBottomBar(false)
            recentWithoutGroupAdapter.setAllSelection(
                selection = false, checkBoxVisibility = false
            )
        }
        deleteBinding.cancelBtn.setOnClickListener {
            deleteDialog.dismiss()
        }
        deleteDialog.show()
    }

    override fun networkStateChanged(state: NetworkChangeReceiver.NetworkState?) {
        super.networkStateChanged(state)
        if (state == NetworkChangeReceiver.NetworkState.CONNECTED && !AdsUtility.config.stopAllAd && AdsUtility.config.showHistoryBanner) {
            historyBannerAd(AdsUtility.config.adMob.historyBannerId){}
        } else {
            binding.adContainer.gone()
        }
    }

    override fun onResume() {
        super.onResume()
        AppOpenManager.submitMainActivityName(this)
    }
}