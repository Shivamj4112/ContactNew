package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity

import android.widget.Toast
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseBindActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.QuickResponseModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ActivityQuickResponseBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.QuickResponseAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.QuickResponseViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.showQuickAddDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import plugin.adsdk.extras.NetworkChangeReceiver
import plugin.adsdk.service.AdsUtility
import plugin.adsdk.service.AppOpenManager

@AndroidEntryPoint
class QuickResponseActivity : BaseBindActivity<ActivityQuickResponseBinding>() {

    private val contactViewModel: QuickResponseViewModel by viewModels()
    private lateinit var adapter: QuickResponseAdapter
    private var messageList: Int = 0

    override fun getViewBinding() = ActivityQuickResponseBinding.inflate(layoutInflater)

    override fun initData() {
        setupRecyclerView()
        setupScope()

        binding.ivAdd.setOnClickListener {
            showQuickAddDialog {
                if (messageList >= 6) {
                    Toast.makeText(this, getString(R.string.msg_limit), Toast.LENGTH_SHORT).show()
                } else {
                    ++messageList
                    contactViewModel.insertQuickMsg(
                        QuickResponseModel(
                            message = it
                        )
                    )
                }
            }
        }
        binding.ivBack.setOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        binding.rvResponse.layoutManager = LinearLayoutManager(this)
        adapter = QuickResponseAdapter(
            context = this,
            type = 0,
            list = mutableListOf(),
            callBack = {},
            removeCallback = {
                --messageList
                contactViewModel.deleteQuickMessage(it.id)
            }
        )
        binding.rvResponse.adapter = adapter
    }

    private fun setupScope() {
        lifecycleScope.launch {
            contactViewModel.allQuickMessage.collectLatest {
                messageList = it.size
                adapter.submitList(it)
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
}