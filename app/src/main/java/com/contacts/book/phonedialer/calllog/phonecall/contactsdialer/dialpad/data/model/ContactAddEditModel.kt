package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model

import androidx.annotation.Keep

@Keep
data class ContactAddEditModel(
    val contactId: Long,
    var rawId: Long? = -1,
    val accountType: String,
    val accountName: String,
    val displayName: String,
    val displayAlternativeName: String,
    val colorType: String? = "gradiant_1",
    val photoUri: String,
    val starred: Int,
    val givenName: String,
    val familyName: String,
    val middleName: String,
    val eventList: List<EventModel>,
    val note: String,
    val emailList: List<EmailModel>,
    val websiteList: List<WebsiteModel>,
    val numberList: List<NumberModel>,
    val relationList: List<RelationModel>,
    val workInfoList: WorkInfoModel,
    val addressList: List<AddressModel>
)