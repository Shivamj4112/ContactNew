package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NumberModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.AdapterAddContactNumberItemBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.PopupContactNumberTypeBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertAnyLanguageNumberLabelToEnglish
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertEnglishLabelToAnyLanguage
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getPopup3
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.hideKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.labelNumberList
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.showKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.toPhoneNumberType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.visible
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalType

class AddContactNumberAdapter(
    private val context: AppCompatActivity,
    private var numberList: ArrayList<NumberModel>,
    private val removeCallBack: (Int) -> Unit,
    private val nextCallBack: () -> Unit,
) : RecyclerView.Adapter<AddContactNumberAdapter.ViewHolder>() {
    private var isFocus: Boolean = false

    inner class ViewHolder(val binding: AdapterAddContactNumberItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        var textWatcher: TextWatcher? = null
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            AdapterAddContactNumberItemBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        holder.binding.apply {
            if (position == numberList.size - 1) {
                viewLine.gone()
            } else {
                viewLine.visible()
            }
            numberLabel.setOnClickListener {
                context.hideKeyboard(numberEdit)
                openLabelPopup(it, numberList[position].label) { label ->
                    numberLabel.text = label
                    numberList[position].label = label
                    numberList[position].type =
                        getOriginalType((label.convertAnyLanguageNumberLabelToEnglish()).toPhoneNumberType())
                }
            }
            numberSpinner.setOnClickListener {
                numberLabel.performClick()
            }
            if (holder.bindingAdapterPosition == numberList.size - 1) {
                Handler(Looper.getMainLooper()).postDelayed({
                    numberEdit.setSelection(numberEdit.text.trim().toString().length)
                    context.showKeyboard(numberEdit)
                }, 100)
            }

            numberEdit.removeTextChangedListener(holder.textWatcher)

            numberLabel.text = convertEnglishLabelToAnyLanguage(context, numberList[position].label)
            numberEdit.setText(numberList[position].number)

            numberList[position].type =
                getOriginalType((numberList[position].label.convertAnyLanguageNumberLabelToEnglish()).toPhoneNumberType())

            holder.textWatcher = object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?, start: Int, count: Int, after: Int,
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(editable: Editable?) {
                    editable?.let {
                        numberList[position].number = editable.toString()
                    }
                }
            }

            numberEdit.addTextChangedListener(holder.textWatcher)

            numberEdit.setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_NEXT) {
                    if (position == numberList.size - 1) {
                        context.hideKeyboard(numberEdit)
                        nextCallBack.invoke()
                        return@setOnEditorActionListener false
                    } else {
                        return@setOnEditorActionListener false
                    }
                }
                false
            }
            removeNumber.setOnClickListener {
                if (position == numberList.size - 1) {
                    context.hideKeyboard(numberEdit)
                }
                removeCallBack.invoke(position)
            }
        }
    }

    fun getNumberList(): ArrayList<NumberModel> {
        val number = arrayListOf<NumberModel>()
        for (i in numberList) {
            if (i.number != "") {
                number.add(i)
            }
        }
        return number
    }

    override fun getItemCount(): Int {
        return numberList.size
    }

    fun updateList(numberLists: ArrayList<NumberModel>) {
        numberList = numberLists
        isFocus = true
        notifyDataSetChanged()
    }


    private fun openLabelPopup(view: View, label: String, callback: (String) -> Unit) {
        val popupBinding = PopupContactNumberTypeBinding.inflate(LayoutInflater.from(context))
        val popupWindow = context.getPopup3(popupBinding.root, view)
        popupBinding.NumberLabelList.layoutManager = LinearLayoutManager(context)
        val labelAdapter = LabelAdapter(context, label, context.labelNumberList()) {
            popupWindow.dismiss()
            callback.invoke(it)
        }
        popupBinding.NumberLabelList.adapter = labelAdapter
    }
}