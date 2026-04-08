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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.RelationModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.AdapterAddContactRelationItemBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.PopupContactNumberTypeBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertAnyLanguageRelationLabelToEnglish
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.convertEnglishLabelToAnyLanguage
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.getPopup3
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.gone
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.hideKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.labelRelationList
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.showKeyboard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.toRelationType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension.visible
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalRelationType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getOriginalTypeRelationEnum

class AddContactRelationAdapter(
    private val context: AppCompatActivity,
    private var relationList: ArrayList<RelationModel>,
    private val removeCallBack: (Int) -> Unit,
) : RecyclerView.Adapter<AddContactRelationAdapter.ViewHolder>() {
    private var isFocus: Boolean = false

    inner class ViewHolder(val binding: AdapterAddContactRelationItemBinding) :
        RecyclerView.ViewHolder(binding.root) {
        var textWatcher: TextWatcher? = null
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            AdapterAddContactRelationItemBinding.inflate(
                LayoutInflater.from(context), parent, false
            )
        )
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        @SuppressLint("RecyclerView") position: Int,
    ) {
        holder.binding.apply {
            if (position == relationList.size - 1) {
                viewLine.gone()
            } else {
                viewLine.visible()
            }
            relationLabel.setOnClickListener {
                context.hideKeyboard(relationEdit)
                openLabelPopup(it, relationList[position].label) { label ->
                    relationLabel.text = label
                    relationList[position].label = label
                    relationList[position].type =
                        getOriginalRelationType((label.convertAnyLanguageRelationLabelToEnglish()).toRelationType())
                }
            }
            relationSpinner.setOnClickListener {
                relationLabel.performClick()
            }
            if (isFocus && position == relationList.size - 1) {
                Handler(Looper.getMainLooper()).postDelayed({
                    relationEdit.setSelection(relationEdit.text.trim().toString().length)
                    context.showKeyboard(relationEdit)
                }, 100)
                isFocus = false
            }

            relationEdit.removeTextChangedListener(holder.textWatcher)

            relationLabel.text =
                convertEnglishLabelToAnyLanguage(
                    context,
                    getOriginalTypeRelationEnum(relationList[position].type).type
                )
            relationEdit.setText(relationList[position].relation)
            relationList[position].type =
                getOriginalRelationType((relationList[position].label.convertAnyLanguageRelationLabelToEnglish()).toRelationType())

            holder.textWatcher = object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?, start: Int, count: Int, after: Int,
                ) {
                }

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

                override fun afterTextChanged(editable: Editable?) {
                    editable?.let {
                        relationList[position].relation = editable.toString()
                    }
                }
            }

            relationEdit.addTextChangedListener(holder.textWatcher)

            removeRelation.setOnClickListener {
                if (position == relationList.size - 1) {
                    context.hideKeyboard(relationEdit)
                }
                removeCallBack.invoke(position)
            }
        }
    }

    fun getRelationList(): ArrayList<RelationModel> {
        val relation = arrayListOf<RelationModel>()
        for (i in relationList) {
            if (i.relation != "") {
                relation.add(i)
            }
        }
        return relation
    }

    override fun getItemCount(): Int {
        return relationList.size
    }

    fun updateList(relationLists: ArrayList<RelationModel>) {
        relationList = relationLists
        isFocus = true
        notifyDataSetChanged()
    }

    private fun openLabelPopup(view: View, label: String, callback: (String) -> Unit) {
        val popupBinding = PopupContactNumberTypeBinding.inflate(LayoutInflater.from(context))
        val popupWindow = context.getPopup3(popupBinding.root, view)

        popupBinding.NumberLabelList.layoutManager = LinearLayoutManager(context)
        val labelAdapter = LabelAdapter(context, label, context.labelRelationList()) {
            popupWindow.dismiss()
            callback.invoke(it)
        }
        popupBinding.NumberLabelList.adapter = labelAdapter
    }
}