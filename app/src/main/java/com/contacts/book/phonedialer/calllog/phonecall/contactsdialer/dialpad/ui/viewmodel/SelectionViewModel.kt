package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.AddressModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactDetailModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.EmailModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.EventModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NewContactDetail
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.NumberModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.RelationModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.WebsiteModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed.RecentItem
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SelectionViewModel @Inject constructor() : ViewModel() {

    //For language Activity
    var langPos = -1

    var selectedList: MutableSet<NewContactDetail> = mutableSetOf()
    var blockSelectedList: MutableSet<String> = mutableSetOf()

    //For RecentSelectViewActivity
    var selectedListForRecent: MutableSet<RecentItem.Recent> = mutableSetOf()
    var blockSelectedListForRecent: MutableSet<String> = mutableSetOf()

    //For RecycleBinActivity
    var selectedListForRecycler: MutableSet<ContactDetailModel> = mutableSetOf()

    //For Contact Fragment
    var selectedListForContact: MutableSet<NewContactDetail> = mutableSetOf()
    var checkBoxVisibleForContactFrag = false

    //For Recent Fragment
    var selectedListForRecentFrag: MutableList<String> = mutableListOf()
    var recentIdListForRecentFrag: MutableSet<RecentItem.Recent> = mutableSetOf()
    var checkBoxVisibleForRecentFrag = false

    //For Add Contact
    var numberArray = arrayListOf<NumberModel>()
    var emailArray = arrayListOf<EmailModel>()
    var websiteArray = arrayListOf<WebsiteModel>()
    var eventArray = arrayListOf<EventModel>()
    var relationArray = arrayListOf<RelationModel>()
    var addressArray = arrayListOf<AddressModel>()
    var firstName = ""
    var middleName = ""
    var lastName = ""
    var displayName = ""

    //For Search Contact Activity
    var selectedListForContactSearch: MutableSet<NewContactDetail> = mutableSetOf()
    var checkBoxVisibleForContactSearch = false

    //For Search Recent Activity
    var selectedListForRecentSearch: MutableList<String> = mutableListOf()
    var recentIdListForRecentSearch: MutableSet<RecentItem.Recent> = mutableSetOf()
    var checkBoxVisibleForRecentSearch = false

}