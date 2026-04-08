package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.fragment

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseFragment
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.adapter.AdapterCallLogsCallEndSection
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.FragmentListCallEndBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity.RecentListActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel.ContactViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.FULL_NUMBER
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.NORMAL_NUMBER
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.removeCountryCode
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.visible
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isCallEnd
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ListFragmentCallEnd : BaseFragment<FragmentListCallEndBinding>() {
    private val viewModel: ContactViewModel by viewModels()
    private lateinit var adapterCallLogsCallEnd: AdapterCallLogsCallEndSection
    private var phoneNumber: String? = null

    override fun getBindingView(): FragmentListCallEndBinding =
        FragmentListCallEndBinding.inflate(layoutInflater)

    companion object {
        private const val ARG_PHONE_NUMBER = "PHONE_NUMBER"

        fun newInstance(phoneNumber: String): ListFragmentCallEnd {
            val fragment = ListFragmentCallEnd()
            val args = Bundle()
            args.putString(ARG_PHONE_NUMBER, phoneNumber)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            phoneNumber = it.getString(ARG_PHONE_NUMBER)
        }
    }

    override fun initData() {
        fillAdapter()
    }

    private fun fillAdapter() {
        binding.recetPerticulerList.layoutManager = LinearLayoutManager(requireContext())
        adapterCallLogsCallEnd = AdapterCallLogsCallEndSection(requireContext(), mutableListOf()) {
            openAppFromEnd(it)
        }
        binding.recetPerticulerList.adapter = adapterCallLogsCallEnd

        lifecycleScope.launch {
            viewModel.getCallEndHistory.collectLatest { queryResult ->
                val limitedList = queryResult.take(10)
                if (limitedList.isEmpty()) {
                    binding.noData.visible()
                } else {
                    binding.noData.gone()
                }
                adapterCallLogsCallEnd.updateList(limitedList)
            }
        }
    }

    private fun openAppFromEnd(callNumber: String) {
        try {
            isCallEnd = true
            val intent = Intent(requireActivity(), RecentListActivity::class.java)
            intent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_CLEAR_TASK
            intent.putExtra(FULL_NUMBER, callNumber)
            intent.putExtra(NORMAL_NUMBER, callNumber.removeCountryCode())
            startActivity(intent)
            requireActivity().finish()
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }
}