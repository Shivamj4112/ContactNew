package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.WebsiteModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.AdapterAddContactWebsiteItemBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.hideKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.showKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.visible

class AddContactWebsiteAdapter(
    private val context: AppCompatActivity,
    private var websiteList: ArrayList<WebsiteModel>,
    private val removeCallBack: (Int) -> Unit,
) : RecyclerView.Adapter<AddContactWebsiteAdapter.ViewHolder>() {
    private var isFocus: Boolean = false

    inner class ViewHolder(val binding: AdapterAddContactWebsiteItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        var textWatcher: TextWatcher? = null
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            AdapterAddContactWebsiteItemBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }


    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        holder.binding.apply {
            if (position == websiteList.size - 1) {
                viewLine.gone()
            } else {
                viewLine.visible()
            }
            if (isFocus && position == websiteList.size - 1) {
                context.showKeyboard(websiteEdit)
                Handler(Looper.getMainLooper()).postDelayed({
                    websiteEdit.setSelection(websiteEdit.text?.trim().toString().length)
                    context.showKeyboard(websiteEdit)
                }, 100)
                isFocus = false
            }

            websiteEdit.removeTextChangedListener(holder.textWatcher)

            websiteEdit.setText(websiteList[position].website)

            holder.textWatcher = object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?, start: Int, count: Int, after: Int,
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(editable: Editable?) {
                    editable?.let {
                        websiteList[position].website = it.toString()
                    }
                }
            }

            websiteEdit.addTextChangedListener(holder.textWatcher)

            removeWebsite.setOnClickListener {
                if (websiteList.size == 1) {
                    context.hideKeyboard(websiteEdit)
                }
                removeCallBack.invoke(position)
            }
        }
    }

    fun getWebsiteList(): ArrayList<WebsiteModel> {
        val website = arrayListOf<WebsiteModel>()
        for (i in websiteList) {
            if (i.website != "") {
                website.add(i)
            }
        }
        return website
    }

    override fun getItemCount(): Int {
        return websiteList.size
    }

    fun updateList(websiteLists: ArrayList<WebsiteModel>) {
        websiteList = websiteLists
        isFocus = true
        notifyDataSetChanged()
    }
}