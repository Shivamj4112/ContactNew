package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.content.res.AppCompatResources
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.RecentEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ListCallLogsCallEndBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getDateHeading

class AdapterCallLogsCallEndSection(
    val context: Context,
    private var listCall: List<RecentEntity>,
    private val callBack: (String) -> Unit,
) : RecyclerView.Adapter<AdapterCallLogsCallEndSection.ViewHolder>() {

    inner class ViewHolder(val binding: ListCallLogsCallEndBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ListCallLogsCallEndBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return listCall.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val items = listCall[position]
        holder.binding.apply {
            when (items.callType) {
                1 -> {
                    callTypeIcon.setImageDrawable(
                        AppCompatResources.getDrawable(
                            context,
                            R.drawable.ic_incoming
                        )
                    )
                    callTiming.text =
                        if (items.getCallDuration(context) == "")
                            context.getString(R.string.did_not_connect)
                        else
                            String.format(
                                context.getString(R.string.incoming_call),
                                items.getCallDuration(context)
                            )
                }

                2 -> {
                    callTypeIcon.setImageDrawable(
                        AppCompatResources.getDrawable(
                            context,
                            R.drawable.ic_outgoing
                        )
                    )
                    callTiming.text =
                        if (items.getCallDuration(context) == "")
                            context.getString(R.string.did_not_connect)
                        else
                            String.format(
                                context.getString(R.string.outgoing_call),
                                items.getCallDuration(context)
                            )
                }

                3 -> {
                    callTypeIcon.setImageDrawable(
                        AppCompatResources.getDrawable(
                            context,
                            R.drawable.ic_misseed_call
                        )
                    )
                    callTiming.text = context.getString(R.string.did_not_connect)
                }

                5 -> {
                    callTypeIcon.setImageDrawable(
                        AppCompatResources.getDrawable(
                            context,
                            R.drawable.ic_incoming
                        )
                    )
                    callTiming.text = context.getString(R.string.did_not_connect)
                }

                else -> {
                    callTypeIcon.setImageDrawable(
                        AppCompatResources.getDrawable(
                            context,
                            R.drawable.block_call_icon
                        )
                    )
                    callTiming.text = context.getString(R.string.did_not_connect)
                }
            }
            txtDisplayName.text = String.format(
                context.getString(
                    R.string.number_format,
                    items.name.ifEmpty { items.phoneNumber })
            )
            txtTiming.text =
                "${context.getDateHeading(items.callDate)}\n${items.getTimeValue()}"
            clInner.setOnClickListener {
                callBack.invoke(items.phoneNumber)
            }
        }
    }

    fun updateList(list: List<RecentEntity>) {
        this.listCall = list
        notifyDataSetChanged()
    }
}