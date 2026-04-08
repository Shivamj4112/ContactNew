package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model

import androidx.annotation.Keep

@Keep
data class ContactAddEditModel1(
    var contactId: Long,
    var rawId: Long? = -1,
    var accountType: String,
    var accountName: String,
    var displayName: String,
    var displayAlternativeName: String,
    var photoUri: String,
    var starred: Int,
    var givenName: String,
    var familyName: String,
    var middleName: String,
    val eventList: MutableList<EventModel> = mutableListOf(),
    var note: String,
    val emailList: MutableList<EmailModel> = mutableListOf(),
    val websiteList: MutableList<WebsiteModel> = mutableListOf(),
    val numberList: MutableList<NumberModel> = mutableListOf(),
    val relationList: MutableList<RelationModel> = mutableListOf(),
    val addressList: MutableList<AddressModel> = mutableListOf(),
    var workInfo: WorkInfoModel? = null,
)