package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.SIMAccount
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.RadioButtonBinding

class SIMAdapter(
    private val simList: List<SIMAccount>,
    private val callback: (SIMAccount) -> Unit,
) : RecyclerView.Adapter<SIMAdapter.ViewHolder>() {
    private var selectedSIM = -1

    inner class ViewHolder(val binding: RadioButtonBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            RadioButtonBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return simList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        holder.binding.tvSIMName.text = "${position + 1} - ${simList[position].label}"
        holder.binding.dialogRadioButton.isSelected = (selectedSIM == position)
        holder.itemView.setOnClickListener {
            if (selectedSIM != position) {
                val previousSelected = selectedSIM
                selectedSIM = position
                notifyItemChanged(previousSelected)
                notifyItemChanged(selectedSIM)
            } else {
                holder.binding.dialogRadioButton.isSelected =
                    !holder.binding.dialogRadioButton.isSelected
            }
            callback.invoke(simList[selectedSIM])
        }
    }
}