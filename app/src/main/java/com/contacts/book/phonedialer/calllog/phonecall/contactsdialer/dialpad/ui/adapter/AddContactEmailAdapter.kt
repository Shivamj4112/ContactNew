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
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.EmailModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.AdapterAddContactEmailItemBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.PopupContactNumberTypeBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertAnyLanguageEmailLabelToEnglish
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertEnglishLabelToAnyLanguage
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getPopup3
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.hideKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.labelEmailList
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.showKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.toEmailType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.visible
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalEmailType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalTypeEmailEnum

class AddContactEmailAdapter(
    private val context: AppCompatActivity,
    private var emailList: ArrayList<EmailModel>,
    private val removeCallBack: (Int) -> Unit,
    private val nextCallBack: () -> Unit,
) : RecyclerView.Adapter<AddContactEmailAdapter.ViewHolder>() {
    private var isFocus: Boolean = false

    inner class ViewHolder(val binding: AdapterAddContactEmailItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        var textWatcher: TextWatcher? = null
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            AdapterAddContactEmailItemBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        holder.binding.apply {
            if (position == emailList.size - 1) {
                viewLine.gone()
            } else {
                viewLine.visible()
            }
            emailLabel.setOnClickListener {
                context.hideKeyboard(emailEdit)
                openLabelPopup(it, emailList[position].label) { label ->
                    emailLabel.text = label
                    emailList[position].label = label
                    emailList[position].type =
                        getOriginalEmailType((label.convertAnyLanguageEmailLabelToEnglish()).toEmailType())
                }
            }
            emailSpinner.setOnClickListener {
                emailLabel.performClick()
            }
            if (isFocus && position == emailList.size - 1) {
                Handler(Looper.getMainLooper()).postDelayed({
                    emailEdit.setSelection(emailEdit.text.trim().toString().length)
                    context.showKeyboard(emailEdit)
                }, 100)
                isFocus = false
            }

            emailEdit.removeTextChangedListener(holder.textWatcher)

            emailLabel.text =
                convertEnglishLabelToAnyLanguage(
                    context,
                    getOriginalTypeEmailEnum(emailList[position].type).type
                )
            emailEdit.setText(emailList[position].email)
            emailList[position].type =
                getOriginalEmailType((emailList[position].label.convertAnyLanguageEmailLabelToEnglish()).toEmailType())

            holder.textWatcher = object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?, start: Int, count: Int, after: Int,
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(editable: Editable?) {
                    editable?.let {
                        emailList[position].email = editable.toString()
                    }
                }
            }

            emailEdit.addTextChangedListener(holder.textWatcher)

            emailEdit.setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_NEXT) {
                    if (position == emailList.size - 1) {
                        nextCallBack.invoke()
                        return@setOnEditorActionListener false
                    } else {
                        return@setOnEditorActionListener false
                    }
                }
                false
            }

            removeEmail.setOnClickListener {
                if (position == emailList.size - 1) {
                    context.hideKeyboard(emailEdit)
                }
                removeCallBack.invoke(position)
            }
        }
    }

    fun getEmailList(): ArrayList<EmailModel> {
        val email = arrayListOf<EmailModel>()
        for (i in emailList) {
            if (i.email != "") {
                email.add(i)
            }
        }
        return email
    }

    override fun getItemCount(): Int {
        return emailList.size
    }

    fun updateList(emailLists: ArrayList<EmailModel>) {
        emailList = emailLists
        isFocus = true
        notifyDataSetChanged()

    }

    private fun openLabelPopup(view: View, label: String, callback: (String) -> Unit) {
        val popupBinding = PopupContactNumberTypeBinding.inflate(LayoutInflater.from(context))
        val popupWindow = context.getPopup3(popupBinding.root, view)

        popupBinding.NumberLabelList.layoutManager = LinearLayoutManager(context)
        val labelAdapter = LabelAdapter(context, label, context.labelEmailList()) {
            popupWindow.dismiss()
            callback.invoke(it)
        }
        popupBinding.NumberLabelList.adapter = labelAdapter
    }
}