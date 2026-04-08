package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.SIMCard
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.PHONE_STATE_PERMISSION
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.hasPermissions
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.telecomManager

fun Context.labelNumberList(): List<String> {
    return listOf(
        getString(R.string.mobile),
        getString(R.string.work),
        getString(R.string.home),
        getString(R.string.main),
        getString(R.string.work_fax),
        getString(R.string.home_fax),
        getString(R.string.pager),
        getString(R.string.other)
    )
}

fun Context.labelEmailList(): List<String> {
    return listOf(
        getString(R.string.home),
        getString(R.string.work),
        getString(R.string.mobile),
        getString(R.string.main),
        getString(R.string.other)
    )
}

fun Context.labelRelationList(): List<String> {
    return listOf(
        getString(R.string.parent),
        getString(R.string.mother),
        getString(R.string.father),
        getString(R.string.brother),
        getString(R.string.sister),
        getString(R.string.spouse),
        getString(R.string.child),
        getString(R.string.friend),
        getString(R.string.relative),
        getString(R.string.domestic_partner),
        getString(R.string.partner),
        getString(R.string.manager),
        getString(R.string.assistant),
        getString(R.string.reference)
    )
}

fun Context.labelAddressList(): List<String> {
    return listOf(
        getString(R.string.home),
        getString(R.string.work),
        getString(R.string.other)
    )
}

fun Context.labelDateList(): List<String> {
    return listOf(
        getString(R.string.birthday),
        getString(R.string.anniversary),
        getString(R.string.other)
    )
}

@SuppressLint("MissingPermission")
fun Context.getAvailableSIMCardLabelsForSimInRecents(): List<SIMCard> {
    val modelSIMAccounts = mutableListOf<SIMCard>()
    try {
        if (!hasPermissions(*PHONE_STATE_PERMISSION)) {
            return emptyList()
        }
        telecomManager.callCapablePhoneAccounts.forEachIndexed { index, account ->
            val phoneAccount = telecomManager.getPhoneAccount(account)
            var label = phoneAccount.label.toString()
            var address = phoneAccount.address.toString()
            if (address.startsWith("tel:") && address.substringAfter("tel:").isNotEmpty()) {
                address = Uri.decode(address.substringAfter("tel:"))
                label += " ($address)"
            }

            val sim = SIMCard(
                index + 1, phoneAccount.accountHandle.id.toString(),
                label, address.substringAfter("tel:")
            )
            modelSIMAccounts.add(sim)
        }
    } catch (ignored: Exception) {
        ignored.printStackTrace()
    }
    return modelSIMAccounts
}