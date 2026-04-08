package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.accounts.Account
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.ItemContactAccountBinding

class AccountAdapter(
    private val context: Context,
    private val accountList: List<Account>,
    private val callback: (Account) -> Unit,
) : RecyclerView.Adapter<AccountAdapter.ViewHolder>() {
    inner class ViewHolder(val binding: ItemContactAccountBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            ItemContactAccountBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return accountList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.accTitle.text = accountList[position].name
        holder.binding.accIcon.setImageResource(
            if (accountList[position].type == "com.google") {
                R.drawable.ic_google
            } else R.drawable.ic_phone
        )
        holder.itemView.setOnClickListener {
            callback.invoke(accountList[position])
        }
    }
}