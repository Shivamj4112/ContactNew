package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.AddressModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.AdapterAddContactAddressItemBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.PopupContactNumberTypeBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertAnyLanguageEmailLabelToEnglish
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertEnglishLabelToAnyLanguage
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getPopup3
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.hideKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.labelAddressList
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.showKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.toAddressType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.visible
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalAddressType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalTypeAddressEnum

class AddContactAddressAdapter(
    private val context: AppCompatActivity,
    private var addressList: ArrayList<AddressModel>,
    private val removeCallBack: (Int) -> Unit,
) : RecyclerView.Adapter<AddContactAddressAdapter.ViewHolder>() {
    private var isFocus: Boolean = false

    inner class ViewHolder(val binding: AdapterAddContactAddressItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        var textWatcher1: TextWatcher? = null
        var textWatcher2: TextWatcher? = null
        var textWatcher3: TextWatcher? = null
        var textWatcher4: TextWatcher? = null
        var textWatcher5: TextWatcher? = null
        var textWatcher6: TextWatcher? = null
        var textWatcher7: TextWatcher? = null
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            AdapterAddContactAddressItemBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        @SuppressLint("RecyclerView") position: Int,
    ) {
        holder.binding.apply {
            if (position == addressList.size - 1) {
                viewLine.gone()
            } else {
                viewLine.visible()
            }
            addressLabel.setOnClickListener {
                context.hideKeyboard(streetEdit)
                context.hideKeyboard(poBoxEdit)
                context.hideKeyboard(neighborhoodEdit)
                context.hideKeyboard(cityEdit)
                context.hideKeyboard(stateEdit)
                context.hideKeyboard(postcodeEdit)
                context.hideKeyboard(countryEdit)
                openLabelPopup(it, addressList[position].label) { label ->
                    addressLabel.text = label
                    addressList[position].label = label
                    addressList[position].type =
                        getOriginalAddressType((label.convertAnyLanguageEmailLabelToEnglish()).toAddressType())
                }
            }
            addressSpinner.setOnClickListener {
                addressLabel.performClick()
            }
            if (isFocus && position == addressList.size - 1) {
                Handler(Looper.getMainLooper()).postDelayed({
                    streetEdit.setSelection(streetEdit.text.trim().toString().length)
                    context.showKeyboard(streetEdit)
                }, 100)
                isFocus = false
            }

            streetEdit.removeTextChangedListener(holder.textWatcher1)
            poBoxEdit.removeTextChangedListener(holder.textWatcher2)
            neighborhoodEdit.removeTextChangedListener(holder.textWatcher3)
            cityEdit.removeTextChangedListener(holder.textWatcher4)
            stateEdit.removeTextChangedListener(holder.textWatcher5)
            postcodeEdit.removeTextChangedListener(holder.textWatcher6)
            countryEdit.removeTextChangedListener(holder.textWatcher7)

            addressLabel.text =
                convertEnglishLabelToAnyLanguage(
                    context,
                    getOriginalTypeAddressEnum(addressList[position].type).type
                )
            streetEdit.setText(addressList[position].street)
            poBoxEdit.setText(addressList[position].poBox)
            neighborhoodEdit.setText(addressList[position].neigherhood)
            cityEdit.setText(addressList[position].city)
            stateEdit.setText(addressList[position].state)
            postcodeEdit.setText(addressList[position].postcode)
            countryEdit.setText(addressList[position].country)

            addressList[position].type =
                getOriginalAddressType((addressList[position].label.convertAnyLanguageEmailLabelToEnglish()).toAddressType())

            holder.textWatcher1 = object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?, start: Int, count: Int, after: Int,
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(editable: Editable?) {
                    editable?.let {
                        addressList[position].street = editable.toString()
                    }
                }
            }
            holder.textWatcher2 = object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?, start: Int, count: Int, after: Int,
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(editable: Editable?) {
                    editable?.let {
                        addressList[position].poBox = editable.toString()
                    }
                }
            }
            holder.textWatcher3 = object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?, start: Int, count: Int, after: Int,
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(editable: Editable?) {
                    editable?.let {
                        addressList[position].neigherhood = editable.toString()
                    }
                }
            }
            holder.textWatcher4 = object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?, start: Int, count: Int, after: Int,
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(editable: Editable?) {
                    editable?.let {
                        addressList[position].city = editable.toString()
                    }
                }
            }
            holder.textWatcher5 = object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?, start: Int, count: Int, after: Int,
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(editable: Editable?) {
                    editable?.let {
                        addressList[position].state = editable.toString()
                    }
                }
            }
            holder.textWatcher6 = object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?, start: Int, count: Int, after: Int,
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(editable: Editable?) {
                    editable?.let {
                        addressList[position].postcode = editable.toString()
                    }
                }
            }
            holder.textWatcher7 = object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?, start: Int, count: Int, after: Int,
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(editable: Editable?) {
                    editable?.let {
                        addressList[position].country = editable.toString()
                    }
                }
            }

            streetEdit.addTextChangedListener(holder.textWatcher1)
            poBoxEdit.addTextChangedListener(holder.textWatcher2)
            neighborhoodEdit.addTextChangedListener(holder.textWatcher3)
            cityEdit.addTextChangedListener(holder.textWatcher4)
            stateEdit.addTextChangedListener(holder.textWatcher5)
            postcodeEdit.addTextChangedListener(holder.textWatcher6)
            countryEdit.addTextChangedListener(holder.textWatcher7)

            addressMoreSpinner.isSelected = true
            addressMoreSpinner.setOnClickListener {
                if (!poBoxEdit.isVisible) {
                    addressMoreSpinner.isSelected = false
                    poBoxEdit.visible()
                    viewLine2.visible()
                    neighborhoodEdit.visible()
                    viewLine3.visible()
                } else {
                    addressMoreSpinner.isSelected = true
                    poBoxEdit.gone()
                    viewLine2.gone()
                    neighborhoodEdit.gone()
                    viewLine3.gone()
                }
            }

            removeAddress.setOnClickListener {
                if (position == addressList.size - 1) {
                    context.hideKeyboard(streetEdit)
                    context.hideKeyboard(poBoxEdit)
                    context.hideKeyboard(neighborhoodEdit)
                    context.hideKeyboard(cityEdit)
                    context.hideKeyboard(stateEdit)
                    context.hideKeyboard(postcodeEdit)
                    context.hideKeyboard(countryEdit)
                }
                removeCallBack.invoke(position)
            }
        }
    }

    fun getAddressList(): ArrayList<AddressModel> {
        val address = arrayListOf<AddressModel>()
        for (i in addressList) {
            if (i.street != "" || i.poBox != "" || i.neigherhood != "" || i.city != "" || i.state != "" || i.postcode != "" || i.country != "") {
                address.add(i)
            }
        }
        return address
    }

    override fun getItemCount(): Int {
        return addressList.size
    }

    fun updateList(addressLists: ArrayList<AddressModel>) {
        addressList = addressLists
        isFocus = true
        notifyDataSetChanged()
    }

    private fun openLabelPopup(view: View, label: String, callback: (String) -> Unit) {
        val popupBinding = PopupContactNumberTypeBinding.inflate(LayoutInflater.from(context))
        val popupWindow = context.getPopup3(popupBinding.root, view)

        popupBinding.NumberLabelList.layoutManager = LinearLayoutManager(context)
        val labelAdapter = LabelAdapter(context, label, context.labelAddressList()) {
            popupWindow.dismiss()
            callback.invoke(it)
        }
        popupBinding.NumberLabelList.adapter = labelAdapter
    }
}