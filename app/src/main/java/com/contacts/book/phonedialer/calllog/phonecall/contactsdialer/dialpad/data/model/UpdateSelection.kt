package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model

import androidx.annotation.Keep
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.anum.CallType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.sealed.RecentItem

@Keep
class UpdateSelection(var selectAll: Boolean, var count: Int)

@Keep
class ToolbarCount(
    var close: Boolean,
    var selectAll: Boolean,
)

@Keep
class UpdateCallFilter(var callType: CallType, var withBlock: Boolean)

@Keep
class ShowKeypadBottomBar(var show: Int, var showAddBtn: Boolean)

@Keep
data class RecentState(val items: List<RecentItem> = emptyList(), val isLoading: Boolean = true)

@Keep
data class ContactState(val items: List<ContactDetailModel> = emptyList(), val isLoading: Boolean = true)

@Keep
data class NewContactState(val items: List<NewContactDetail> = emptyList(), val isLoading: Boolean = true)

@Keep
data class ContactDetailState(val items: ContactDetailModel? = null, val isLoading: Boolean = true)

@Keep
data class RecycleState(val items: List<ContactDetailModel> = emptyList(), val isLoading: Boolean = true)

@Keep
data class ProgressBarProgress(var totalSize: Int = -1, var successSize: Int = -1)

@Keep
data class DeleteRecent(var isDelete: Boolean)
