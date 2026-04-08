package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.LanguageModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ItemLanguageBinding

class LanguageAdapter(
    private val languageOptions: ArrayList<LanguageModel>,
    private var selectedPosition: Int,
    private var callBack: (Int) -> Unit,
) : RecyclerView.Adapter<LanguageAdapter.LanguageViewHolder>() {

    inner class LanguageViewHolder(val binding: ItemLanguageBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LanguageViewHolder {
        return LanguageViewHolder(
            ItemLanguageBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return languageOptions.size
    }

    override fun onBindViewHolder(
        holder: LanguageViewHolder, position: Int,
    ) {
        holder.binding.txtLangName.text = languageOptions[position].name
        holder.binding.ivLang.setImageResource(languageOptions[position].icon)
        holder.itemView.setOnClickListener {
            selectedPosition = position
            callBack.invoke(selectedPosition)
            notifyDataSetChanged()
        }

        holder.binding.ivCheck.isVisible = selectedPosition == position
    }

    fun getSelectedLanguage(): String {
        return languageOptions[selectedPosition].code
    }
}