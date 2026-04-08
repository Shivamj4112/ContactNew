package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model

class EmailModel(var type: Int, var email: String, var label: String)
class NumberModel(var type: Int, var number: String, var label: String, var isDefault: Int)
class EventModel(var type: Int, var eventDate: String, var label: String)
class RelationModel(var type: Int, var relation: String, var label: String)
class WorkInfoModel(var title: String, var department: String, var company: String)
class AddressModel(
    var type: Int, var street: String,
    var poBox: String, var neigherhood: String,
    var city: String, var state: String,
    var postcode: String, var country: String, var label: String,
)

class WebsiteModel(var website: String)