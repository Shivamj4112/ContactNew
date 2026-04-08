package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NumberModelNew
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.AdapterContactWhatsapplistBinding

class WhatsAppListAdapter(
    private val context: Context,
    private val numberList: List<NumberModelNew>,
    private val clickOnWhatsApp: (NumberModelNew) -> Unit,
) : RecyclerView.Adapter<WhatsAppListAdapter.MyViewHolder>() {

    inner class MyViewHolder(val binding: AdapterContactWhatsapplistBinding) :
        ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        return MyViewHolder(
            AdapterContactWhatsapplistBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return numberList.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        holder.binding.apply {
            number.text =
                String.format(
                    context.getString(R.string.whats_msg_to),
                    "\u202A${numberList[position].number}"
                )
            root.setOnClickListener {
                clickOnWhatsApp(numberList[position])
            }
        }
    }
}