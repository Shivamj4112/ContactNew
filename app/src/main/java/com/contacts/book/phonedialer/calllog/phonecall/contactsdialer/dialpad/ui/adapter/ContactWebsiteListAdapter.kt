package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.WebsiteEntity
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.AdapterContactWebsitelistBinding

class ContactWebsiteListAdapter(
    private val context: Context,
    private val websiteList: List<WebsiteEntity>,
    private val callBack: (String) -> Unit,
) : RecyclerView.Adapter<ContactWebsiteListAdapter.MyViewHolder>() {

    inner class MyViewHolder(val binding: AdapterContactWebsitelistBinding) :
        ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        return MyViewHolder(
            AdapterContactWebsitelistBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return websiteList.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        holder.binding.apply {
            website.text = websiteList[position].website
        }
        holder.itemView.setOnClickListener {
            callBack.invoke(websiteList[position].website)
        }
    }
}