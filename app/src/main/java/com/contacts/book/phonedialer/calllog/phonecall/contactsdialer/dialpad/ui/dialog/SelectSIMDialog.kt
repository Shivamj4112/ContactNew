package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.dialog

import android.app.AlertDialog
import android.content.Context
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.telecom.PhoneAccountHandle
import android.view.LayoutInflater
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.DialogSelectSimBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter.SIMAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.config
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.getAvailableSIMCardLabels
import kotlin.properties.Delegates

class SelectSIMDialog(
    private val context: Context,
    private val phoneNumber: String,
    val onDismiss: () -> Unit = {},
    val callback: (handle: PhoneAccountHandle?) -> Unit,
) : AlertDialog(context) {
    private var mDialogSelectSimBinding: DialogSelectSimBinding by Delegates.notNull()
    private lateinit var mSIMListAdapter: SIMAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mDialogSelectSimBinding = DialogSelectSimBinding.inflate(LayoutInflater.from(context))
        mDialogSelectSimBinding.root.background = null
        window?.setBackgroundDrawable(
            ColorDrawable(
                ContextCompat.getColor(context, R.color.transparent)
            )
        )

        setContentView(mDialogSelectSimBinding.root)
        mSIMListAdapter = SIMAdapter(context.getAvailableSIMCardLabels()) { simAccount ->
            selectedSIM(simAccount.handle)
        }
        mDialogSelectSimBinding.selectSimRadioGroup.apply {
            layoutManager = GridLayoutManager(context, 1)
            adapter = mSIMListAdapter
        }

        mDialogSelectSimBinding.selectSimRemember.setOnClickListener {
            mDialogSelectSimBinding.selectSimRemember.isSelected =
                !mDialogSelectSimBinding.selectSimRemember.isSelected
        }
        setOnDismissListener {
            onDismiss()
        }
    }

    private fun selectedSIM(handle: PhoneAccountHandle) {
        if (mDialogSelectSimBinding.selectSimRemember.isSelected) {
            context.config.saveCustomSIM(phoneNumber, handle)
        }
        callback(handle)
        dismiss()
    }
}