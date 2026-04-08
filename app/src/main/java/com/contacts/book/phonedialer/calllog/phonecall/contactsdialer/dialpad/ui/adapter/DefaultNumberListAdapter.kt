package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NumberModelNew
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.AdapterDefaultNumberlistBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertEnglishLabelToAnyLanguage
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.visible

class DefaultNumberListAdapter(
    private val context: Context,
    private val numberModel: List<NumberModelNew>,
    private val callBack: (NumberModelNew) -> Unit,
) : RecyclerView.Adapter<DefaultNumberListAdapter.MyViewHolder>() {
    private var isPrimaryPosition = -1

    inner class MyViewHolder(val binding: AdapterDefaultNumberlistBinding) :
        ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        return MyViewHolder(
            AdapterDefaultNumberlistBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return numberModel.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        holder.binding.apply {
            number.text = String.format(
                context.getString(
                    R.string.number_format,
                    numberModel[holder.bindingAdapterPosition].number
                )
            )
            label.text = convertEnglishLabelToAnyLanguage(
                context, numberModel[holder.bindingAdapterPosition].labelText
            )
            isPrimaryPosition =
                if (numberModel[holder.bindingAdapterPosition].isPrimary == 1) holder.bindingAdapterPosition else -1
            if (isPrimaryPosition == holder.bindingAdapterPosition) {
                checkButton.visible()
            } else {
                checkButton.gone()
            }
        }
        holder.itemView.setOnClickListener {
            isPrimaryPosition = holder.bindingAdapterPosition
            callBack.invoke(numberModel[holder.bindingAdapterPosition])
            notifyDataSetChanged()
        }
    }
}