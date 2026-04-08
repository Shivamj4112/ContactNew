package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.fragment.ContactFragment
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.fragment.RecentFragment

class MainViewPagerAdapter(fragmentManager: FragmentManager, lifecycle: Lifecycle) :
    FragmentStateAdapter(fragmentManager, lifecycle) {

    override fun getItemCount(): Int {
        return 2
    }

     override fun createFragment(position: Int): Fragment {
         return when (position) {
             0 -> RecentFragment()
             1 -> ContactFragment()
             else -> ContactFragment()
         }
     }
}