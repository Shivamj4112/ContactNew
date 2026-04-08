package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.SpeedDialEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.AdapterSpeedDialBinding

class SpeedDialAdapter(
    private val context: Context,
    private var speedList: List<SpeedDialEntity>,
    private val removeCallBack: (SpeedDialEntity) -> Unit,
) : RecyclerView.Adapter<SpeedDialAdapter.SpeedDialViewHolder>() {

    inner class SpeedDialViewHolder(val binding: AdapterSpeedDialBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SpeedDialViewHolder {
        return SpeedDialViewHolder(
            AdapterSpeedDialBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return speedList.size
    }

    override fun onBindViewHolder(holder: SpeedDialViewHolder, position: Int) {
        holder.binding.speedDialNo.text = speedList[position].speedDialNo.toString()
        holder.binding.userName.text = speedList[position].displayName
        holder.binding.userN0.text = String.format(context.getString(R.string.number_format, speedList[position].number))

        holder.binding.remove.setOnClickListener {
            removeCallBack.invoke(speedList[position])
        }
    }

    fun submitList(list: List<SpeedDialEntity>) {
        speedList = list
        notifyDataSetChanged()
    }
}