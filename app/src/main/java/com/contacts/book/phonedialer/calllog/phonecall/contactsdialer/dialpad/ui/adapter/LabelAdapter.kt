package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.LabelAdapterBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.visible

class LabelAdapter(
    private val context: Context,
    private val label: String,
    private val labelList: List<String>,
    private val callback: (String) -> Unit,
) : RecyclerView.Adapter<LabelAdapter.ViewHolder>() {
    inner class ViewHolder(val binding: LabelAdapterBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            LabelAdapterBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return labelList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (label == labelList[position]) {
            holder.binding.check.visible()
        } else {
            holder.binding.check.gone()
        }
        holder.binding.labelTxt.text = labelList[position]
        holder.itemView.setOnClickListener {
            callback.invoke(labelList[position])
        }
    }
}