package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.fragment

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.view.MotionEvent
import android.view.View
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseFragment
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.interfaces.EditEndCallTouchListener
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.FragmentMessagesCallEndBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.ADDRESS
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SMS_BODY
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.hideKeyboard
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@AndroidEntryPoint
class MessagesCallEndFragment : BaseFragment<FragmentMessagesCallEndBinding>() {
    private var phoneNumber: String? = null
    private var mListener: EditEndCallTouchListener? = null
    override fun getBindingView(): FragmentMessagesCallEndBinding =
        FragmentMessagesCallEndBinding.inflate(layoutInflater)

    companion object {
        private const val ARG_PHONE_NUMBER = "PHONE_NUMBER"

        fun newInstance(phoneNumber: String): MessagesCallEndFragment {
            val fragment = MessagesCallEndFragment()
            val args = Bundle()
            args.putString(ARG_PHONE_NUMBER, phoneNumber)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        try {
            if (mListener == null) {
                mListener = context as EditEndCallTouchListener
            }
        } catch (e: ClassCastException) {
            e.printStackTrace()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            phoneNumber = it.getString(ARG_PHONE_NUMBER)
        }
    }

    override fun initData() {
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }
        binding.relMessageFirst.setOnClickListener {
            binding.imgFirstMessage.isSelected = true
            binding.imgSecondMessage.isSelected = false
            binding.imgThirdMessage.isSelected = false
            binding.imgFirstSend.visibility = View.VISIBLE
            binding.imgSecondSend.visibility = View.GONE
            binding.imgThirdSend.visibility = View.GONE
            binding.imgCustomSend.visibility = View.GONE
            try {
                requireContext().hideKeyboard(binding.textMessageAdd)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        binding.relMessageSecond.setOnClickListener {
            binding.imgFirstMessage.isSelected = false
            binding.imgSecondMessage.isSelected = true
            binding.imgThirdMessage.isSelected = false
            binding.imgFirstSend.visibility = View.GONE
            binding.imgSecondSend.visibility = View.VISIBLE
            binding.imgThirdSend.visibility = View.GONE
            binding.imgCustomSend.visibility = View.GONE
            try {
                requireContext().hideKeyboard(binding.textMessageAdd)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        binding.relMessageThird.setOnClickListener {
            binding.imgFirstMessage.isSelected = false
            binding.imgSecondMessage.isSelected = false
            binding.imgThirdMessage.isSelected = true
            binding.imgFirstSend.visibility = View.GONE
            binding.imgSecondSend.visibility = View.GONE
            binding.imgThirdSend.visibility = View.VISIBLE
            binding.imgCustomSend.visibility = View.GONE
            try {
                requireContext().hideKeyboard(binding.textMessageAdd)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        binding.imgFirstSend.setOnClickListener {
            messageContact(phoneNumber.toString(), binding.textQuickMessageText.text.toString())
        }
        binding.imgSecondSend.setOnClickListener {
            messageContact(
                phoneNumber.toString(),
                binding.textQuickMessageTextSecond.text.toString()
            )
        }
        binding.imgThirdSend.setOnClickListener {
            messageContact(
                phoneNumber.toString(),
                binding.textQuickMessageTextThird.text.toString()
            )
        }
        binding.imgCustomSend.setOnClickListener {
            messageContact(phoneNumber.toString(), binding.textMessageAdd.text.toString())
        }
        binding.textMessageAdd.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

            override fun afterTextChanged(p0: Editable?) {
                val mMessageContent = p0.toString().trim()
                if (mMessageContent.isNotEmpty()) {
                    binding.imgCustomSend.visibility = View.VISIBLE
                } else {
                    binding.imgCustomSend.visibility = View.GONE
                }
            }
        })

        binding.textMessageAdd.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                binding.imgFirstSend.visibility = View.GONE
                binding.imgSecondSend.visibility = View.GONE
                binding.imgThirdSend.visibility = View.GONE
                binding.imgFirstMessage.isSelected = false
                binding.imgSecondMessage.isSelected = false
                binding.imgThirdMessage.isSelected = false
                if (!TextUtils.isEmpty(binding.textMessageAdd.text)) {
                    binding.imgCustomSend.visibility = View.VISIBLE
                } else {
                    binding.imgCustomSend.visibility = View.GONE
                }
                if (mListener != null) {
                    mListener!!.callBackOnTouch(true)
                }
            }

            false
        }

        binding.textMessageAdd.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.textMessageAdd.isCursorVisible = true
                binding.textMessageAdd.postDelayed(
                    { binding.textMessageAdd.isCursorVisible = true },
                    300
                )
            } else {
                binding.textMessageAdd.isCursorVisible = false
            }
        }
    }

    private fun messageContact(phoneNumber: String, messageText: String) {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:$phoneNumber")
            putExtra(SMS_BODY, messageText)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        try {
            startActivity(intent)
        } catch (e: Exception) {
            val messageIntent = Intent(Intent.ACTION_SEND)
            messageIntent.type = "text/plain"
            messageIntent.putExtra(Intent.EXTRA_TEXT, messageText)
            messageIntent.putExtra(ADDRESS, phoneNumber)
            messageIntent.putExtra(Intent.EXTRA_PHONE_NUMBER, phoneNumber)
            messageIntent.putExtra(SMS_BODY, messageText)
            messageIntent.data = Uri.parse("smsto:$phoneNumber")
            messageIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK

            val whatsappIntent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://wa.me/$phoneNumber?text=${Uri.encode(messageText)}")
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

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onHideKeypad(event: String) {
        if (event == "hideCallKeypad") {
            requireContext().hideKeyboard(binding.textMessageAdd)
        }
    }
}