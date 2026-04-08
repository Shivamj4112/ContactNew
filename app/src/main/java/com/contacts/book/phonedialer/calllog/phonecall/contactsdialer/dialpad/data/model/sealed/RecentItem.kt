package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed

import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.RecentEntity


sealed class RecentItem {
    data class Header(val date: String) : RecentItem()
    data class Recent(val recent: RecentEntity, val count: Int, val callIds: List<String>) :
        RecentItem()
}