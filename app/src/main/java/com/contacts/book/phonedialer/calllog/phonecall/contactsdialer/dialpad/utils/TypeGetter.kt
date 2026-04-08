package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils

import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.anum.AddressType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.anum.EmailType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.anum.EventType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.anum.PhoneNumberType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.anum.RelationType

fun getOriginalType(phoneNumberType: PhoneNumberType): Int {
    return when (phoneNumberType) {
        PhoneNumberType.HOME -> 1
        PhoneNumberType.MOBILE -> 2
        PhoneNumberType.WORK -> 3
        PhoneNumberType.WORK_FAX -> 4
        PhoneNumberType.HOME_FAX -> 5
        PhoneNumberType.PAGER -> 6
        PhoneNumberType.OTHER -> 7
        PhoneNumberType.NO_LABEL -> 0
        PhoneNumberType.MAIN -> 12
        else -> 2
    }
}

fun getOriginalTypeEnum(i: Int): PhoneNumberType {
    return when (i) {
        0 -> PhoneNumberType.NO_LABEL
        1 -> PhoneNumberType.HOME
        2 -> PhoneNumberType.MOBILE
        3 -> PhoneNumberType.WORK
        4 -> PhoneNumberType.WORK_FAX
        5 -> PhoneNumberType.HOME_FAX
        6 -> PhoneNumberType.PAGER
        7 -> PhoneNumberType.OTHER
        12 -> PhoneNumberType.MAIN
        else -> PhoneNumberType.OTHER
    }
}

fun getOriginalTypeEmailEnum(i: Int): EmailType {
    return when (i) {
        1 -> EmailType.HOME
        2 -> EmailType.WORK
        3 -> EmailType.OTHER
        4 -> EmailType.MOBILE
        else -> EmailType.OTHER
    }
}

fun getOriginalEmailType(emailType: EmailType): Int {
    return when (emailType) {
        EmailType.HOME -> 1
        EmailType.WORK -> 2
        EmailType.OTHER -> 3
        EmailType.MOBILE -> 4
        else -> 3
    }
}

fun getOriginalRelationType(relationType: RelationType): Int {
    return when (relationType) {
        RelationType.PARENT -> 9
        RelationType.MOTHER -> 8
        RelationType.FATHER -> 5
        RelationType.BROTHER -> 2
        RelationType.SISTER -> 13
        RelationType.SPOUSE -> 14
        RelationType.CHILD -> 3
        RelationType.FRIEND -> 6
        RelationType.RELATIVE -> 12
        RelationType.DOMESTIC_PARTNER -> 4
        RelationType.PARTNER -> 10
        RelationType.MANAGER -> 7
        RelationType.ASSISTANT -> 1
        RelationType.REFERENCE -> 11
    }
}

fun getOriginalTypeRelationEnum(i: Int): RelationType {
    return when (i) {
        1 -> RelationType.ASSISTANT
        2 -> RelationType.BROTHER
        3 -> RelationType.CHILD
        4 -> RelationType.DOMESTIC_PARTNER
        5 -> RelationType.FATHER
        6 -> RelationType.FRIEND
        7 -> RelationType.MANAGER
        8 -> RelationType.MOTHER
        9 -> RelationType.PARENT
        10 -> RelationType.PARTNER
        11 -> RelationType.REFERENCE
        12 -> RelationType.RELATIVE
        13 -> RelationType.SISTER
        14 -> RelationType.SPOUSE
        else -> RelationType.RELATIVE
    }
}

fun getOriginalAddressType(addressType: AddressType): Int {
    return when (addressType) {
        AddressType.HOME -> 1
        AddressType.WORK -> 2
        AddressType.OTHER -> 3
    }
}

fun getOriginalTypeAddressEnum(i: Int): AddressType {
    return when (i) {
        1 -> AddressType.HOME
        2 -> AddressType.WORK
        3 -> AddressType.OTHER
        else -> AddressType.OTHER
    }
}

fun getOriginalEventType(eventType: EventType): Int {
    return when (eventType) {
        EventType.ANNIVERSARY -> 1
        EventType.OTHER -> 2
        EventType.BIRTH_DAY -> 3
    }
}

fun getOriginalTypeEvent(i: Int): EventType {
    return when (i) {
        1 -> EventType.ANNIVERSARY
        2 -> EventType.OTHER
        3 -> EventType.BIRTH_DAY
        else -> EventType.OTHER
    }
}