package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.fragment.ListFragmentCallEnd
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.fragment.MessagesCallEndFragment
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.fragment.MoreFragment
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.callend.fragment.ReminderFragment

class ViewPagerAdapter(fragmentActivity: FragmentActivity, mNumber: String) :
    FragmentStateAdapter(fragmentActivity) {
    override fun getItemCount(): Int = 4

    companion object {
        var storedNumber: String? = null
    }

    init {
        storedNumber = mNumber
    }

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> ListFragmentCallEnd.newInstance(storedNumber.toString())
            1 -> MessagesCallEndFragment.newInstance(storedNumber.toString())
            2 -> ReminderFragment.newInstance(storedNumber.toString())
            3 -> MoreFragment.newInstance(storedNumber.toString())
            else -> MoreFragment.newInstance(storedNumber.toString())
        }
    }
}