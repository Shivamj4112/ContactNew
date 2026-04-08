package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed

import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NewContactDetail


sealed class NewContactItem {
    data class Header(val letter: String) : NewContactItem()
    data class Contact(val contact: NewContactDetail) : NewContactItem()
}