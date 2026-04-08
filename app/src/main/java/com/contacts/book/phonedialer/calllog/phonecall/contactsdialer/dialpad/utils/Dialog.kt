package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.DialogAddQuickResponseBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.DialogPermissionBinding
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.databinding.DialogSortByBinding

fun Context.showPermissionDialog(type: String, callBack: () -> Unit) {
    val dialog = Dialog(this)
    val dialogBinding = DialogPermissionBinding.inflate(LayoutInflater.from(this))
    dialog.setContentView(dialogBinding.root)
    val window = dialog.window
    window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
    window?.setLayout(
        ViewGroup.LayoutParams.WRAP_CONTENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )
    dialog.setCancelable(true)
    dialogBinding.dec.text = String.format(getString(R.string.pre_dec), type)
    dialogBinding.cancel.setOnClickListener {
        dialog.dismiss()
    }
    dialogBinding.grant.setOnClickListener {
        dialog.dismiss()
        callBack.invoke()
    }
    dialog.show()
}

fun Context.showSortByDialog(
    onAction: (Int) -> Unit
) {
    val langContext = changeLanguage(SharedPref.language)
    val dialog = Dialog(this)
    val dialogBinding = DialogSortByBinding.inflate(LayoutInflater.from(this))
    dialog.setContentView(dialogBinding.root)
    val window = dialog.window
    window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
    val width = (resources.displayMetrics.widthPixels * 0.85).toInt()
    window?.setLayout(
        width,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )
    dialog.setCancelable(true)

    dialogBinding.firstName.text = langContext.getString(R.string.firstName)
    dialogBinding.lastName.text = langContext.getString(R.string.lastName)

    dialogBinding.ivFirstCheck.isVisible = SharedPref.sortByContact
    dialogBinding.ivLastCheck.isVisible = !SharedPref.sortByContact

    dialogBinding.llFirstName.setOnClickListener {
        onAction(0)
        dialog.dismiss()
    }
    dialogBinding.llLastName.setOnClickListener {
        onAction(1)
        dialog.dismiss()
    }

    dialog.show()
}

fun Context.showNameFormatDialog(
    onAction: (Int) -> Unit
) {
    val langContext = changeLanguage(SharedPref.language)
    val dialog = Dialog(this)
    val dialogBinding = DialogSortByBinding.inflate(LayoutInflater.from(this))
    dialog.setContentView(dialogBinding.root)
    val window = dialog.window
    window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
    val width = (resources.displayMetrics.widthPixels * 0.85).toInt()
    window?.setLayout(
        width,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )
    dialog.setCancelable(true)

    dialogBinding.firstName.text = langContext.getString(R.string.first_last)
    dialogBinding.lastName.text = langContext.getString(R.string.last_first)

    dialogBinding.ivFirstCheck.isVisible = SharedPref.nameFormat
    dialogBinding.ivLastCheck.isVisible = !SharedPref.nameFormat

    dialogBinding.llFirstName.setOnClickListener {
        onAction(0)
        dialog.dismiss()
    }
    dialogBinding.llLastName.setOnClickListener {
        onAction(1)
        dialog.dismiss()
    }

    dialog.show()
}

fun Context.showQuickAddDialog(callBack: (String) -> Unit) {
    val langContext = changeLanguage(SharedPref.language)
    val dialog = Dialog(this)
    val dialogBinding = DialogAddQuickResponseBinding.inflate(LayoutInflater.from(this))
    dialog.setContentView(dialogBinding.root)
    val window = dialog.window
    window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
    val width = (resources.displayMetrics.widthPixels * 0.85).toInt()
    window?.setLayout(
        width,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )
    dialog.setCancelable(true)
    dialogBinding.cancel.setOnClickListener {
        dialog.dismiss()
    }
    dialogBinding.btnAdd.setOnClickListener {
        val text = dialogBinding.messageEdit.text?.trim().toString()
        if (text.isNotEmpty()) {
            dialog.dismiss()
            callBack.invoke(text)
        } else {
            Toast.makeText(this, langContext.getString(R.string.filed_can_not_be_empty), Toast.LENGTH_SHORT).show()
        }
    }
    dialog.show()
}