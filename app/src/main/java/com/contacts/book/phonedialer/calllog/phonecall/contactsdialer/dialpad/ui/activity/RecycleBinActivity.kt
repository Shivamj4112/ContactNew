package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Handler
import android.os.Looper
import android.speech.RecognizerIntent
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactDetailModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ProgressBarProgress
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed.ContactItem
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivityRecycleBinBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.BottomsheetDialogRecyclerDeleteBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.BottomsheetDialogRecyclerFilterBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.PopupRecyclerBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.RecyclerAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.RecycleBinViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.SelectionViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.CONTACT_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.checkRunTimePermission
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getDateHeading
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getPopup
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.hideKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.showKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.hasPermissions
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.invisible
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isChangeMy
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.showPermissionDialog
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.visible
import com.google.android.material.bottomsheet.BottomSheetDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import me.zhanghai.android.fastscroll.FastScroller
import me.zhanghai.android.fastscroll.FastScrollerBuilder
import me.zhanghai.android.fastscroll.ScrollingViewOnApplyWindowInsetsListener
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager
import java.util.Locale

@AndroidEntryPoint
class RecycleBinActivity : BaseBindActivity<ActivityRecycleBinBinding>() {

    private val recycleViewModel: RecycleBinViewModel by viewModels()
    private val selectionViewModel: SelectionViewModel by viewModels()
    private lateinit var recyclerAdapter: RecyclerAdapter
    private lateinit var speakLauncher: ActivityResultLauncher<Intent>

    override fun getViewBinding() = ActivityRecycleBinBinding.inflate(layoutInflater)

    override fun initData() {
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }
        speakLauncher =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
                if (result.resultCode == RESULT_OK) {
                    val results =
                        result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                    val spokenText = results?.get(0) ?: ""
                    binding.searchTxt.setText(spokenText)
                }
            }

        setupRecycleView()
        setupScope()
        setupClick()
        setupEditText()
        binding.mainConstraint.isClickable = true
        binding.mainConstraint.isFocusable = true
    }

    private fun setupScope() {
        lifecycleScope.launch {
            recycleViewModel.allDeleteContactFullList.collectLatest { list ->
                if (list.isEmpty()) {
                    binding.noData.visible()
                    binding.editOption.gone()
                    binding.moreBtn.gone()
                    binding.searchTxt.clearFocus()
                    binding.searchTxt.setText("")
                    hideKeyboard(binding.searchTxt)
                    binding.searchBar.gone()
                } else {
                    binding.noData.gone()
                    binding.editOption.visible()
                    binding.moreBtn.visible()
                }
                CoroutineScope(Dispatchers.IO).launch {
                    if (::recyclerAdapter.isInitialized) {
                        val contactItems = mutableListOf<ContactItem>()
                        if (SharedPref.showSortRecyclerList == "Name") {
                            val groupedContacts = list.groupBy {
                                it.contact.displayName.first().uppercaseChar()
                            }.toSortedMap()

                            groupedContacts.forEach { (letter, contacts) ->
                                contactItems.add(ContactItem.Header(letter.toString()))
                                contacts.sortedBy { it.contact.displayName }.forEach { contact ->
                                    contactItems.add(ContactItem.Contact(contact))
                                }
                            }
                        } else {
                            val groupedContacts = list.groupBy {
                                getDateHeading(it.contact.deleteDate ?: 0L)
                            }.toSortedMap()

                            groupedContacts.forEach { (letter, contacts) ->
                                contactItems.add(ContactItem.Header(letter.toString()))
                                contacts.sortedBy { getDateHeading(it.contact.deleteDate ?: 0L) }
                                    .forEach { contact ->
                                        contactItems.add(ContactItem.Contact(contact))
                                    }
                            }
                        }
                        CoroutineScope(Dispatchers.Main).launch {
                            recyclerAdapter.updateList(contactItems)
                            binding.itemCount.text =
                                String.format(
                                    getString(R.string.small_contacts),
                                    recyclerAdapter.getRecentListSize().toString()
                                )
                            if (selectionViewModel.selectedListForRecycler.isNotEmpty()) {
                                recyclerAdapter.updateSelection(selectionViewModel.selectedListForRecycler)
                                showToolBottomBar(true)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun setupRecycleView() {
        binding.recyclerView.layoutManager = LinearLayoutManager(this)

        recyclerAdapter = RecyclerAdapter(this, mutableListOf(), longPress = {
            showToolBottomBar(true)
        }, itemClick = {
            startActivity(
                Intent(this, RestoreContactActivity::class.java)
                    .putExtra("id", it.contact.contact.rawId)
            )
        }, selectedListCallback = { recyclerItems ->
            selectionViewModel.selectedListForRecycler = recyclerItems
            binding.checkBoxSelector.isSelected =
                selectionViewModel.selectedListForRecycler.size == recyclerAdapter.getRecentListSize()
            if (selectionViewModel.selectedListForRecycler.size > 0) {
                binding.selectedTxt.text =
                    String.format(
                        getString(R.string.item_selected),
                        selectionViewModel.selectedListForRecycler.size.toString()
                    )
                if (!binding.bottomView.isVisible)
                    binding.bottomView.visible()
            } else {
                binding.selectedTxt.text = getString(R.string.select_contact)
                binding.bottomView.gone()
            }
        })
        binding.recyclerView.adapter = recyclerAdapter
    }

    private fun setupClick() {
        binding.moreBtn.setOnClickListener {
            openMorePopup()
        }
        binding.ivBack.setOnClickListener {
            onBackPressed()
        }

        binding.checkBoxSelector.setOnClickListener {
            binding.checkBoxSelector.isSelected = !binding.checkBoxSelector.isSelected
            if (binding.checkBoxSelector.isSelected) {
                recyclerAdapter.setAllSelection(selection = true, checkBoxVisibility = true)
            } else {
                recyclerAdapter.setAllSelection(selection = false, checkBoxVisibility = true)
            }
        }

        binding.editOption.setOnClickListener {
            showToolBottomBar(true)
            recyclerAdapter.setAllSelection(selection = false, checkBoxVisibility = true)
        }

        binding.secondSearchOption.setOnClickListener {
            binding.searchBar.visible()
            binding.secondSearchOption.gone()
            binding.searchTxt.isFocusable = true
            binding.searchTxt.isFocusableInTouchMode = true
            binding.searchTxt.isCursorVisible = true
            Handler(Looper.getMainLooper()).postDelayed({
                showKeyboard(binding.searchTxt)
            }, 100)
        }

        binding.restoreClick.setOnClickListener {
            if (!hasPermissions(*CONTACT_PERMISSION)) {
                showPermissionDialog(getString(R.string.contact_per)) {
                    checkRunTimePermission(*CONTACT_PERMISSION) {}
                }
            } else {
                if (selectionViewModel.selectedListForRecycler.isNotEmpty()) {
                    val finalSelectedList = mutableListOf<ContactDetailModel>()
                    finalSelectedList.addAll(selectionViewModel.selectedListForRecycler)
                    CoroutineScope(Dispatchers.IO).launch {
                        recycleViewModel.restoreContact(finalSelectedList.toList())
                    }
                }
                updateView()
            }
        }
        binding.deleteClick.setOnClickListener {
            initContactDeleteDialog()
        }

        binding.mic.setOnClickListener {
            promptSpeechInput()
        }

    }

    override fun onBackPressed() {
        if (!binding.searchBar.isVisible && !binding.subToolbar.isVisible) {
            finish()
        } else {
            if (binding.searchBar.isVisible) {
                binding.searchTxt.setText("")
                binding.searchTxt.clearFocus()
                binding.searchTxt.hideKeyboard()
                binding.searchBar.gone()
                binding.secondSearchOption.visible()
                binding.noResultData.gone()
            }
            if (binding.subToolbar.isVisible) {
                updateView()
            }
        }
    }

    private fun updateView() {
        showToolBottomBar(false)
        recyclerAdapter.setAllSelection(selection = false, checkBoxVisibility = false)
    }

    private fun promptSpeechInput() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.speak_now))

        try {
            speakLauncher.launch(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, getString(R.string.speech_not_supported), Toast.LENGTH_SHORT)
                .show()
        }
    }

    private fun setupEditText() {
        binding.searchTxt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val searchString = s.toString()
                if (searchString.isNotEmpty()) {
                    binding.closeBtn.visible()
                    binding.mic.invisible()
                } else {
                    binding.closeBtn.gone()
                    binding.mic.visible()
                }
                recyclerAdapter.filter.filter(s)

                Handler(Looper.getMainLooper()).postDelayed({
                    if (binding.searchTxt.text.toString()
                            .isNotEmpty() && recyclerAdapter.itemCount == 0
                    ) {
                        binding.noResultData.visible()
                    } else {
                        binding.noResultData.gone()
                    }
                }, 200)
            }

            override fun afterTextChanged(s: Editable?) {}
        })
        binding.closeBtn.setOnClickListener {
            binding.searchTxt.setText("")
            binding.noResultData.gone()
        }
    }

    private fun showToolBottomBar(isShow: Boolean) {
        if (isShow) {
            binding.subToolbar.visible()
            binding.bottomView.visible()
        } else {
            binding.subToolbar.gone()
            binding.bottomView.gone()
        }
    }

    private fun openMorePopup() {
        val popupBinding = PopupRecyclerBinding.inflate(layoutInflater)
        val popupWindow = getPopup(popupBinding.root, binding.moreBtn)

        if (recyclerAdapter.getRecentListSize() > 0) {
            popupBinding.optionEmpty.visible()
        } else {
            popupBinding.optionEmpty.gone()
        }

        popupBinding.optionSearch.setOnClickListener {
            popupWindow.dismiss()
            binding.searchBar.visible()
            binding.secondSearchOption.gone()
            binding.searchTxt.isFocusable = true
            binding.searchTxt.isFocusableInTouchMode = true
            binding.searchTxt.isCursorVisible = true
            Handler(Looper.getMainLooper()).postDelayed({
                showKeyboard(binding.searchTxt)
            }, 100)
        }

        popupBinding.optionSort.setOnClickListener {
            popupWindow.dismiss()
            initFilterDialog()
        }

        popupBinding.optionEmpty.setOnClickListener {
            popupWindow.dismiss()
            initDeleteDialog()
        }
    }

    private fun initFilterDialog() {
        val filterDialog = BottomSheetDialog(this)
        val filterBinding = BottomsheetDialogRecyclerFilterBinding.inflate(layoutInflater)
        filterDialog.setContentView(filterBinding.root)
        filterDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        filterDialog.setCancelable(true)

        filterBinding.nameCheck.isSelected = false
        filterBinding.dateCheck.isSelected = false

        when (SharedPref.showSortRecyclerList) {
            "Name" -> filterBinding.nameCheck.isSelected = true
            "Date" -> filterBinding.dateCheck.isSelected = true
        }

        filterBinding.nameFilter.setOnClickListener {
            filterBinding.nameCheck.isSelected = true
            filterBinding.dateCheck.isSelected = false
        }
        filterBinding.dateFilter.setOnClickListener {
            filterBinding.nameCheck.isSelected = false
            filterBinding.dateCheck.isSelected = true
        }
        filterBinding.okBtn.setOnClickListener {
            SharedPref.showSortRecyclerList = if (filterBinding.nameCheck.isSelected) "Name" else "Date"
            filterDialog.dismiss()
            setupScope()
        }
        filterBinding.cancelBtn.setOnClickListener {
            filterDialog.dismiss()
        }
        filterDialog.show()
    }

    private fun initDeleteDialog() {
        val deleteDialog = BottomSheetDialog(this, R.style.BottomSheetDialog)
        val deleteBinding = BottomsheetDialogRecyclerDeleteBinding.inflate(layoutInflater)
        deleteDialog.setContentView(deleteBinding.root)
        deleteDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        deleteDialog.setCancelable(true)

        deleteBinding.title.text =
            String.format(getString(R.string.delete_title), recyclerAdapter.getRecentListSize().toString())
        deleteBinding.okBtn.setOnClickListener {
            deleteDialog.dismiss()
            recycleViewModel.deleteAllRecyclerBin()
        }
        deleteBinding.cancelBtn.setOnClickListener {
            deleteDialog.dismiss()
        }
        deleteDialog.show()
    }

    private fun initContactDeleteDialog() {
        val deleteDialog = BottomSheetDialog(this)
        val deleteBinding = BottomsheetDialogRecyclerDeleteBinding.inflate(layoutInflater)
        deleteDialog.setContentView(deleteBinding.root)
        deleteDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        deleteDialog.setCancelable(true)

        deleteBinding.title.text =
            String.format(
                getString(R.string.delete_title),
                selectionViewModel.selectedListForRecycler.size.toString()
            )
        deleteBinding.okBtn.setOnClickListener {
            deleteDialog.dismiss()
            val selectedList = selectionViewModel.selectedListForRecycler
            recycleViewModel.deleteContact(selectedList.map { it.contact.contactId }.toList())
            updateView()
        }
        deleteBinding.cancelBtn.setOnClickListener {
            deleteDialog.dismiss()
        }
        deleteDialog.show()
    }

    private fun updateRestoreView(totalSize: Int, successSize: Int) {
        if (totalSize == successSize) {
            recycleViewModel.getCursorData()
            isChangeMy = false
            if (!RecycleBinActivity().isFinishing) {
                binding.dialogView.gone()
            }
        } else {
            if (!RecycleBinActivity().isFinishing) {
                if (!binding.dialogView.isVisible) {
                    binding.dialogView.visible()
                }
                val progressPercentage = (successSize.toFloat() / totalSize.toFloat()) * 100
                if (!isFinishing) {
                    binding.progressBar.progress = progressPercentage.toInt()
                    binding.progressTPer.text = "${progressPercentage.toInt()}%"
                    binding.gotIt.setOnClickListener {
                        finish()
                    }
                }
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onUpdateRestoreView(event: ProgressBarProgress) {
        updateRestoreView(totalSize = event.totalSize, successSize = event.successSize)
    }

    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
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