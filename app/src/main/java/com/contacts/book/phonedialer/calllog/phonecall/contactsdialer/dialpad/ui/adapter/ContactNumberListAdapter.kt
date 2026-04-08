package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NumberModelNew
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.AdapterContactNumberlistBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertEnglishLabelToAnyLanguage
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.visible
import com.example.contact.utils.isBlockContactNumber

class ContactNumberListAdapter(
    private val context: Context,
    private val numberModel: List<NumberModelNew>,
    private val callBack: (NumberModelNew, Int) -> Unit,
    private val pressBack: (String, Long, View) -> Unit,
) : RecyclerView.Adapter<ContactNumberListAdapter.MyViewHolder>() {

    inner class MyViewHolder(val binding: AdapterContactNumberlistBinding) :
        ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        return MyViewHolder(
            AdapterContactNumberlistBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return numberModel.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        holder.binding.apply {
            if (context.isBlockContactNumber(numberModel[position].number)) {
                blockNoIcon.visible()
            } else {
                blockNoIcon.gone()
            }
            number.text = numberModel[position].number
            label.text = convertEnglishLabelToAnyLanguage(
                context, numberModel[position].labelText
            )
            callBtn.setOnClickListener {
                callBack.invoke(numberModel[position], 1)
            }
            msgBtn.setOnClickListener {
                callBack.invoke(numberModel[position], 2)
            }
            videoCall.setOnClickListener {
                callBack.invoke(numberModel[position], 3)
            }
        }
        holder.itemView.setOnLongClickListener {
            pressBack.invoke(
                numberModel[position].number,
                numberModel[position].id,
                holder.binding.label
            )
            true
        }
    }
}