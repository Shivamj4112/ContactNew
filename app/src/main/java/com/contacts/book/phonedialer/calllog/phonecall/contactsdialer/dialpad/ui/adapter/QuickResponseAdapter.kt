package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.QuickResponseModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ItemQuickResponseBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getQuickResponse

class QuickResponseAdapter(
    private val context: Context,
    private val type: Int,
    private var list: List<QuickResponseModel>,
    private val removeCallback: (QuickResponseModel) -> Unit,
    private var callBack: (QuickResponseModel) -> Unit,
) : RecyclerView.Adapter<QuickResponseAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemQuickResponseBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemQuickResponseBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        holder.binding.quickMsg.text = context.getQuickResponse(item.message)
        holder.binding.remove.setOnClickListener {
            removeCallback.invoke(item)
        }
        if (type == 0) {
            holder.binding.remove.visibility = View.VISIBLE
        } else {
            holder.binding.remove.visibility = View.GONE
        }

        holder.itemView.setOnClickListener {
            callBack.invoke(item)
        }
    }

    fun submitList(list: List<QuickResponseModel>) {
        this.list = list
        notifyDataSetChanged()
    }
}