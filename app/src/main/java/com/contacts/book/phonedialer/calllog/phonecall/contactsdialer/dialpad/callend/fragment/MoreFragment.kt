package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.fragment

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseFragment
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.FragmentMoreBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.activity.RecentListActivity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.ADDRESS
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.FULL_NUMBER
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.NORMAL_NUMBER
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SMS_BODY
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.removeCountryCode
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.isCallEnd
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MoreFragment : BaseFragment<FragmentMoreBinding>() {
    private var phoneNumber: String? = null
    override fun getBindingView(): FragmentMoreBinding = FragmentMoreBinding.inflate(layoutInflater)

    override fun initData() {
        clickListeners()
    }

    companion object {
        private const val ARG_PHONE_NUMBER = "PHONE_NUMBER"

        fun newInstance(phoneNumber: String): MoreFragment {
            val fragment = MoreFragment()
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

    private fun clickListeners() {
        binding.relContact.setOnClickListener {
            isCallEnd = true
            makeAppOpen(phoneNumber.toString())
        }

        binding.relCalendar.setOnClickListener {
            try {
                val intent = Intent(Intent.ACTION_MAIN)
                intent.addCategory(Intent.CATEGORY_APP_CALENDAR)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        binding.relMail.setOnClickListener {
            openGmailCompose()
        }

        binding.relMessage.setOnClickListener {
            messageContact(phoneNumber.toString())
        }
    }

    private fun openGmailCompose() {
        val intent = Intent(Intent.ACTION_SENDTO)
        intent.data = Uri.parse("mailto:")
        intent.putExtra(Intent.EXTRA_SUBJECT, "")
        intent.putExtra(Intent.EXTRA_TEXT, "")
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        try {
            startActivity(Intent.createChooser(intent, "Send Email"))
        } catch (e: java.lang.Exception) {
            Toast.makeText(
                requireActivity(),
                getString(R.string.no_email_app_found), Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun makeAppOpen(phoneNumber: String) {
        try {
            val intent = Intent(requireActivity(), RecentListActivity::class.java)
            intent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_CLEAR_TASK
            intent.putExtra(FULL_NUMBER, phoneNumber)
            intent.putExtra(NORMAL_NUMBER, phoneNumber.removeCountryCode())
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            requireActivity().finish()
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    private fun messageContact(phoneNumber: String) {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:$phoneNumber")
            putExtra(SMS_BODY, "Hi")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            val messageIntent = Intent(Intent.ACTION_SEND)
            messageIntent.type = "text/plain"
            messageIntent.putExtra(Intent.EXTRA_TEXT, "Hi")
            messageIntent.putExtra(ADDRESS, phoneNumber)
            messageIntent.putExtra(Intent.EXTRA_PHONE_NUMBER, phoneNumber)
            messageIntent.putExtra(SMS_BODY, "Hi")
            messageIntent.data = Uri.parse("smsto:$phoneNumber")
            messageIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK

            val whatsappIntent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://wa.me/$phoneNumber?text=${Uri.encode("Hi")}")
            }

            val chooser = Intent.createChooser(messageIntent, "Send Message via")
            chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(whatsappIntent))

            try {
                startActivity(chooser)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}