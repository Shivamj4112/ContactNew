package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.content.Context
import android.telecom.Call
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.database.ContactDatabase
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ItemConferenceBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.CallManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.getCallContact
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service.helper.hasCapability

class ConferenceCallsAdapter(
    var context: Context,
    var data: ArrayList<Call>,
    private var isDark: Boolean,
) : RecyclerView.Adapter<ConferenceCallsAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemConferenceBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemConferenceBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return data.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val call = data[position]
        getCallContact(
            context, call, ContactDatabase.getDatabase(context).contactDao()
        ) { callContact ->
            holder.itemView.post {
                holder.binding.apply {
                    callNameTxt.text = callContact.name.ifEmpty {
                        context.getString(
                            R.string.unknown_caller
                        )
                    }
                    callTimeTxt.text = String.format(context.getString(R.string.number_format, callContact.number))
                    if (isDark) {
                        callNameTxt.setTextColor(context.getColor(R.color.white))
                        callTimeTxt.setTextColor(context.getColor(R.color.white))
                        dropTxt.setTextColor(context.getColor(R.color.white))
                    } else {
                        callNameTxt.setTextColor(context.getColor(R.color.black))
                        callTimeTxt.setTextColor(context.getColor(R.color.black))
                        dropTxt.setTextColor(context.getColor(R.color.black))
                    }
                    try {
                        Glide.with(context).load(callContact.photoUri).error(R.drawable.ic_profile_with_back)
                            .placeholder(R.drawable.ic_profile_with_back).into(ivCallProfile)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    val canDisconnect =
                        call.hasCapability(Call.Details.CAPABILITY_DISCONNECT_FROM_CONFERENCE)
                    dropCallView.isEnabled = canDisconnect
                    dropCallView.alpha = if (canDisconnect) 1.0f else 0.3f
                    dropCallView.setOnClickListener {
                        call.disconnect()
                        CallManager.onCallRemoved(call)
                        data.removeAt(position)
                        notifyItemRemoved(position)
                    }
                }
            }
        }
    }
}