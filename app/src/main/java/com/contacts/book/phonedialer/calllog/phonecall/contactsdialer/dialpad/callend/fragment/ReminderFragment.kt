package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.fragment

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.base.BaseFragment
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.ReminderViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.adapter.RemindersAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.FragmentReminderBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.interfaces.EditEndCallTouchListener
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.model.CallReminders
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.RAW_ID
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.REMINDER_CONTENT
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.deleteReminder2
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.hideKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.removeCountryCode
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.receiver.ReminderReceiver
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.reminderViews.WPDatePickerAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.reminderViews.WPHoursPickerAdapter2
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.reminderViews.WPMinutesPickerAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@AndroidEntryPoint
class ReminderFragment : BaseFragment<FragmentReminderBinding>() {
    private val viewModel: ReminderViewModel by viewModels()
    private lateinit var remindersAdapter: RemindersAdapter
    private lateinit var hourAdapter: WPHoursPickerAdapter2
    private lateinit var minuteAdapter: WPMinutesPickerAdapter
    private lateinit var dateAdapter: WPDatePickerAdapter
    private var reminderContent = ""
    private var dateNumber = ""
    private var minuteNumber = ""
    private var hourNumber = ""
    private var mListener: EditEndCallTouchListener? = null

    private var phoneNumber: String? = null
    override fun getBindingView(): FragmentReminderBinding =
        FragmentReminderBinding.inflate(layoutInflater)

    companion object {
        private const val ARG_PHONE_NUMBER = "PHONE_NUMBER"

        fun newInstance(phoneNumber: String): ReminderFragment {
            val fragment = ReminderFragment()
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
        hourAdapter = WPHoursPickerAdapter2()
        minuteAdapter = WPMinutesPickerAdapter()
        dateAdapter = WPDatePickerAdapter()
        binding.datePicker.setAdapter(dateAdapter)
        binding.hourPicker.setAdapter(hourAdapter)
        binding.minutesPicker.setAdapter(minuteAdapter)
        setAdapter()

        binding.etCustomMessage.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                if (mListener != null) {
                    mListener!!.callBackOnTouch(true)
                }
            }
            false
        }
        clickListeners()
    }

    private fun visibleView() {
        dateAdapter.setCurrentDate(binding.datePicker)
        hourAdapter.setCurrentHour(binding.hourPicker)
        minuteAdapter.setCurrentMin(binding.minutesPicker)
        binding.etCustomMessage.text.clear()
        binding.clListAndFabLayout.visibility = View.GONE
        binding.clSetAndSaveReminderLayout.visibility = View.VISIBLE
    }

    private fun setAdapter() {
        remindersAdapter = RemindersAdapter(requireActivity(), mutableListOf()) {
            requireActivity().deleteReminder2(it)
            viewModel.deleteReminder(it.id)

            Toast.makeText(
                requireContext(),
                getString(R.string.reminder_deleted),
                Toast.LENGTH_SHORT
            ).show()
        }
        binding.rcvReminders.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        binding.rcvReminders.adapter = remindersAdapter

        CoroutineScope(Dispatchers.IO).launch {
            viewModel.getReminder(phoneNumber?.removeCountryCode()?.removePrefix("0") ?: "-1")
                .collectLatest { callReminder ->
                    CoroutineScope(Dispatchers.Main).launch {
                        showRecyclerView(callReminder)
                        remindersAdapter.updaterList(callReminder)
                    }
                }
        }
    }

    private fun showRecyclerView(it: List<CallReminders>) {
        if (it.isEmpty()) {
            binding.tvNoReminderText.visibility = View.VISIBLE
            binding.rcvReminders.visibility = View.GONE
        } else {
            binding.tvNoReminderText.visibility = View.GONE
            binding.rcvReminders.visibility = View.VISIBLE
        }
    }

    @SuppressLint("ScheduleExactAlarm", "DefaultLocale", "SuspiciousIndentation")
    private fun scheduleReminder(
        context: Context,
        timeInMillis: Long,
        reminderContent: String,
    ) {
        var reminderId = 0L
        val reminder = CallReminders(
            reminderTitle = reminderContent,
            reminderTime = timeInMillis,
            number = phoneNumber?.removeCountryCode()?.removePrefix("0") ?: "-1"
        )

        CoroutineScope(Dispatchers.IO).launch {
            reminderId = viewModel.insertReminder(reminder)

            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val intent = Intent(context, ReminderReceiver::class.java).apply {
                putExtra(REMINDER_CONTENT, reminderContent)
                putExtra(RAW_ID, reminderId.toInt())
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                reminderId.toInt(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent)
        }

        binding.clListAndFabLayout.visibility = View.VISIBLE
        binding.clSetAndSaveReminderLayout.visibility = View.GONE
        Toast.makeText(context, R.string.reminder_success_toast, Toast.LENGTH_SHORT).show()
    }

    private fun clickListeners() {
        binding.apply {
            etCustomMessage.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

                override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

                override fun afterTextChanged(p0: Editable?) {
                    reminderContent = p0.toString().trim()
                }
            })
            ivSetReminderFAB.setOnClickListener {
                visibleView()
            }

            tvCancelReminderTextBtn.setOnClickListener {
                try {
                    requireContext().hideKeyboard(binding.etCustomMessage)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                clListAndFabLayout.visibility = View.VISIBLE
                clSetAndSaveReminderLayout.visibility = View.GONE
            }

            tvSaveReminderTextBtn.setOnClickListener {
                try {
                    requireContext().hideKeyboard(binding.etCustomMessage)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                val hourPos = binding.hourPicker.getPositionValue()
                val minutePos = binding.minutesPicker.getPositionValue()
                val datePos = binding.datePicker.getPositionValue()
                hourNumber = hourAdapter.getValue(requireContext(), hourPos)
                minuteNumber = minuteAdapter.getValue(requireContext(), minutePos)
                dateNumber = dateAdapter.getValue(requireContext(), datePos)

                val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
                val calendar = Calendar.getInstance(Locale.getDefault())

                try {
                    val selectedDate = dateFormat.parse(dateNumber)
                    calendar.time = selectedDate as Date
                    calendar.set(Calendar.HOUR_OF_DAY, hourNumber.toInt())
                    calendar.set(Calendar.MINUTE, minuteNumber.toInt())
                    calendar.set(Calendar.SECOND, 0)
                } catch (e: Exception) {
                    return@setOnClickListener
                }
                if (calendar.timeInMillis < System.currentTimeMillis()) {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.please_select_a_future_date_and_time),
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                if (reminderContent.isNotEmpty()) {
                    scheduleReminder(requireContext(), calendar.timeInMillis, reminderContent)
                } else {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.fill_the_content_of_the_reminder),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onHideKeypad(event: String) {
        if (event == "hideCallKeypad") {
            requireContext().hideKeyboard(binding.etCustomMessage)
        }
    }
}