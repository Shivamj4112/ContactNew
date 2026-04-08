package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.app.DatePickerDialog
import android.content.DialogInterface
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.EventModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.AdapterAddContactEventItemBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.PopupContactNumberTypeBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertAnyLanguageEventLabelToEnglish
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertEnglishLabelToAnyLanguage
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getPopup3
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.labelDateList
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.toEventType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.visible
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.formatEventDate
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalEventType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalTypeEvent
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddContactEventAdapter(
    private val context: AppCompatActivity,
    private var eventList: ArrayList<EventModel>,
    private val removeCallBack: (Int) -> Unit,
) : RecyclerView.Adapter<AddContactEventAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: AdapterAddContactEventItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            AdapterAddContactEventItemBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.apply {
            if (position == eventList.size - 1) {
                viewLine.gone()
            } else {
                viewLine.visible()
            }
            eventLabel.setOnClickListener {
                openLabelPopup(it, eventList[position].label) { label ->
                    eventLabel.text = label
                    eventList[position].label = label
                    eventList[position].type =
                        getOriginalEventType((label.convertAnyLanguageEventLabelToEnglish()).toEventType())
                }
            }
            eventSpinner.setOnClickListener {
                eventLabel.performClick()
            }
            dateView.setOnClickListener {
                showDatePicker(eventList[position].eventDate) {
                    eventList[position].eventDate = it
                    eventDate.text = formatEventDate(it)
                }
            }
            removeNumber.setOnClickListener {
                removeCallBack.invoke(position)
            }
            eventLabel.text = convertEnglishLabelToAnyLanguage(
                context, getOriginalTypeEvent(eventList[position].type).eventType
            )
            if (eventList[position].eventDate != "") {
                eventDate.text = formatEventDate(eventList[position].eventDate)
            } else {
                eventDate.text = ""
            }
            eventList[position].type =
                getOriginalEventType((eventList[position].label.convertAnyLanguageEventLabelToEnglish()).toEventType())

        }
    }

    fun getEventList(): ArrayList<EventModel> {
        val event = arrayListOf<EventModel>()
        for (i in eventList) {
            if (i.eventDate != "") {
                event.add(i)
            }
        }
        return event
    }

    override fun getItemCount(): Int {
        return eventList.size
    }

    fun updateList(eventLists: ArrayList<EventModel>) {
        eventList = eventLists
        notifyDataSetChanged()
    }

    private fun openLabelPopup(view: View, label: String, callback: (String) -> Unit) {
        val popupBinding = PopupContactNumberTypeBinding.inflate(LayoutInflater.from(context))
        val popupWindow = context.getPopup3(popupBinding.root, view)
        popupBinding.NumberLabelList.layoutManager = LinearLayoutManager(context)
        val labelAdapter = LabelAdapter(context, label, context.labelDateList()) {
            popupWindow.dismiss()
            callback.invoke(it)
        }
        popupBinding.NumberLabelList.adapter = labelAdapter

    }

    private fun showDatePicker(date: String, callBack: (String) -> Unit) {
        val today: Calendar
        if (date.isEmpty()) {
            today = Calendar.getInstance()
        } else {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = sdf.parse(date)
            today = Calendar.getInstance()
            today.time = date!!
        }

        val datePickerDialog = DatePickerDialog(
            ContextThemeWrapper(context, R.style.CustomDatePickerDialogTheme),
            { _, _, _, _ -> },
            today.get(Calendar.YEAR),
            today.get(Calendar.MONTH),
            today.get(Calendar.DAY_OF_MONTH)
        )

        datePickerDialog.setButton(
            DialogInterface.BUTTON_POSITIVE,
            context.getString(R.string.ok)
        ) { _, _ ->
            val year = datePickerDialog.datePicker.year
            val month = datePickerDialog.datePicker.month
            val dayOfMonth = datePickerDialog.datePicker.dayOfMonth

            val sb = StringBuilder()
            sb.append(year)
            sb.append('-')
            sb.append(month + 1)
            sb.append('-')
            sb.append(dayOfMonth)

            callBack.invoke(sb.toString())
        }

        datePickerDialog.setButton(
            DialogInterface.BUTTON_NEGATIVE,
            context.getString(R.string.cancel)
        ) { _, _ ->
            datePickerDialog.dismiss()
        }

        datePickerDialog.setCancelable(false)

        datePickerDialog.setOnCancelListener {
            datePickerDialog.dismiss()
        }

        datePickerDialog.show()
    }
}