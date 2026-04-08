package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.service

import android.bluetooth.BluetoothAdapter
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class BluetoothStateReceiver(
    private val onBluetoothStateChanged: (Boolean) -> Unit,
) : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == BluetoothAdapter.ACTION_STATE_CHANGED) {
            when (intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)) {
                BluetoothAdapter.STATE_ON -> {
                    onBluetoothStateChanged(true)
                }

                BluetoothAdapter.STATE_OFF -> {
                    onBluetoothStateChanged(false)
                }
            }
        }
    }
}