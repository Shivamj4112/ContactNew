package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed

import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactDetailModel


sealed class ContactItem {
    data class Header(val letter: String) : ContactItem()
    data class Contact(val contact: ContactDetailModel) : ContactItem()
}