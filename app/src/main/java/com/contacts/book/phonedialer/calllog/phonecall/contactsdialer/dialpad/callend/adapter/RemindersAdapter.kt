package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.model.CallReminders
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ItemReminderLayoutBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertToTime
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.visible

class RemindersAdapter(
    private val context: Context,
    private var listContact: List<CallReminders>,
    var callback: (CallReminders) -> Unit,
) : RecyclerView.Adapter<RemindersAdapter.ReminderViewHolder>() {

    inner class ReminderViewHolder(val binding: ItemReminderLayoutBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReminderViewHolder {
        return ReminderViewHolder(
            ItemReminderLayoutBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return listContact.size
    }

    override fun onBindViewHolder(holder: ReminderViewHolder, position: Int) {
        val item = listContact[position]
        if (position == listContact.size - 1) {
            holder.binding.dividerView.gone()
        } else {
            holder.binding.dividerView.visible()
        }
        holder.binding.tvReminderContentText.text = item.reminderTitle.takeIf {
            it.isNotEmpty()
        } ?: context.getString(R.string.reminder_to_call)

        holder.binding.tvReminderTimeText.text = item.reminderTime.convertToTime("HH:mm")
        holder.binding.tvReminderDateText.text = item.reminderTime.convertToTime("dd-MM-yyyy")

        holder.binding.ivDeleteReminderIcon.setOnClickListener {
            callback.invoke(item)
        }
    }

    fun updaterList(list: List<CallReminders>) {
        listContact = list
        notifyDataSetChanged()
    }
}