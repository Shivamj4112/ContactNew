package com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.extension

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.provider.ContactsContract

import android.util.Patterns
import androidx.annotation.RequiresApi
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.ContactApp
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.R
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.ContactDetailModel
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.anum.AddressType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.anum.EmailType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.anum.EventType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.anum.PhoneNumberType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.data.model.anum.RelationType
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.SharedPref
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.changeLanguage
import com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad.utils.t9Map
import io.michaelrocks.libphonenumber.android.PhoneNumberUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale

val phoneInstance: PhoneNumberUtil by lazy {
    PhoneNumberUtil.createInstance(ContactApp.getAppClass())
}

fun String.removeSymbol(): String {
    return this.replace(" ", "")
        .replace("-", "")
        .replace("(", "").replace(")", "")
}

fun String.removeCountryCode(): String {
    return try {
        val phoneNumber = phoneInstance.parse(this, null)
        var nationalNumber =
            phoneInstance.getNationalSignificantNumber(phoneNumber).replace(" ", "")
                .replace("-", "")
                .replace("(", "").replace(")", "")
        if (nationalNumber.startsWith("0")) {
            nationalNumber = nationalNumber.substring(1)
        }
        nationalNumber
    } catch (e: Exception) {
        var cleanedNumber = this.replace(" ", "").replace("-", "").replace("(", "").replace(")", "")
        if (cleanedNumber.startsWith("0")) {
            cleanedNumber = cleanedNumber.substring(1)
        }
        cleanedNumber
    }
}

fun convertToT9Query(query: String): List<String> {
    val possibleCombinations = mutableListOf<String>()
    fun generateCombinations(prefix: String, remaining: String) {
        if (remaining.isEmpty()) {
            if (prefix.isNotEmpty()) {
                possibleCombinations.add(prefix)
            }
            return
        }
        val letters = t9Map[remaining[0]]
        if (letters != null) {
            for (letter in letters) {
                generateCombinations(prefix + letter, remaining.substring(1))
            }
        } else {
            generateCombinations(prefix, remaining.substring(1))
        }
    }
    generateCombinations("", query)
    return possibleCombinations
}

fun String.convertAnyLanguageNumberLabelToEnglish(): String {
    if (this == "لا التسمية" || this == "Kein Etikett" || this == "Sin etiqueta" || this == "Pas de label" || this == "लेबल नहीं" || this == "Tanpa Label" || this == "ラベルなし" || this == "라벨 없음" || this == "Sem rótulo" || this == "Без марки" || this == "Etiket yok" || this == "Không nhãn hiệu" || this == "无标签") {
        return "No label"
    }

    if (this == "متحرك" || this == "Handy, Mobiltelefon" || this == "Móvil" || this == "Mobile" || this == "गतिमान" || this == "Seluler" || this == "携帯" || this == "이동하는" || this == "Móvel" || this == "мобильный" || this == "Mobil" || this == "Điện thoại di động" || this == "移动的") {
        return "Mobile"
    }

    if (this == "عمل" || this == "Arbeiten" || this == "Trabajar" || this == "Travail" || this == "काम" || this == "Bekerja" || this == "仕事" || this == "일하다" || this == "Trabalhar" || this == "Работа" || this == "İş" || this == "Công việc" || this == "工作") {
        return "Work"
    }

    if (this == "بيت" || this == "Heim" || this == "Hogar" || this == "Maison" || this == "घर" || this == "Rumah" || this == "家" || this == "집" || this == "Lar" || this == "Дом" || this == "Ev" || this == "Trang chủ") {
        return "Home"
    }

    if (this == "رئيسي" || this == "Hauptsächlich" || this == "Principal" || this == "मुख्य" || this == "Utama" || this == "主要" || this == "기본" || this == "Основной" || this == "Ana" || this == "Chủ yếu" || this == "主要的") {
        return "Main"
    }

    if (this == "فاكس العمل" || this == "Arbeitsfax" || this == "Fax de trabajo" || this == "Télécopieur de travail" || this == "फैक्स कार्य करें" || this == "Faks kerja" || this == "仕事用ファクス" || this == "직장 팩스" || this == "Fax de trabalho" || this == "Рабочий факс" || this == "İş faksı" || this == "Fax cơ quan" || this == "工作传真") {
        return "Work fax"
    }

    if (this == "فاكس المنزل" || this == "Fax zu Hause" || this == "Fax a domicilio" || this == "Télécopie à domicile" || this == "होम फैक्स" || this == "Faks rumah" || this == "ホームファクス" || this == "집 팩스" || this == "Fax doméstico" || this == "Домашний факс" || this == "Ev faksı" || this == "Fax tại nhà" || this == "家庭传真") {
        return "Home fax"
    }

    if (this == "بيجر" || this == "Pager" || this == "Buscapersonas" || this == "Téléavertisseur" || this == "पेजर" || this == "ページャ" || this == "휴대용 소형 무선 호출기" || this == "Пейджер" || this == "Çağrı cihazı" || this == "Máy nhắn tin" || this == "寻呼机") {
        return "Pager"
    }

    if (this == "آخر" || this == "Andere" || this == "Otro" || this == "Autre" || this == "अन्य" || this == "Lainnya" || this == "他の" || this == "다른" || this == "Outro" || this == "Другой" || this == "Diğer" || this == "Khác" || this == "其他") {
        return "Other"
    }
    return this
}

fun convertEnglishLabelToAnyLanguage(context: Context, input: String): String {
    if (input == "No label" || input == "") {
        return context.resources.getString(R.string.no_label)
    }
    if (input == "Mobile") {
        return context.resources.getString(R.string.mobile)
    }
    if (input == "Work") {
        return context.resources.getString(R.string.work)
    }
    if (input == "Home") {
        return context.resources.getString(R.string.home)
    }
    if (input == "Main") {
        return context.resources.getString(R.string.main)
    }
    if (input == "Work fax") {
        return context.resources.getString(R.string.work_fax)
    }
    if (input == "Home fax") {
        return context.resources.getString(R.string.home_fax)
    }
    if (input == "Pager") {
        return context.resources.getString(R.string.pager)
    }
    if (input == "Other") {
        return context.resources.getString(R.string.other)
    }
    if (input == "Birthday") {
        return context.resources.getString(R.string.birthday)
    }
    if (input == "Anniversary") {
        return context.resources.getString(R.string.anniversary)
    }
    if (input == "Parent") {
        return context.resources.getString(R.string.parent)
    }
    if (input == "Mother") {
        return context.resources.getString(R.string.mother)
    }
    if (input == "Father") {
        return context.resources.getString(R.string.father)
    }
    if (input == "Brother") {
        return context.resources.getString(R.string.brother)
    }
    if (input == "Sister") {
        return context.resources.getString(R.string.sister)
    }
    if (input == "Spouse") {
        return context.resources.getString(R.string.spouse)
    }
    if (input == "Child") {
        return context.resources.getString(R.string.child)
    }
    if (input == "Friend") {
        return context.resources.getString(R.string.friend)
    }
    if (input == "Relative") {
        return context.resources.getString(R.string.relative)
    }
    if (input == "Domestic partner") {
        return context.resources.getString(R.string.domestic_partner)
    }
    if (input == "Partner") {
        return context.resources.getString(R.string.partner)
    }
    if (input == "Manager") {
        return context.resources.getString(R.string.manager)
    }
    if (input == "Assistant") {
        return context.resources.getString(R.string.assistant)
    }
    if (input == "Reference") {
        return context.resources.getString(R.string.reference)
    }
    return input
}

fun callConvertEnglishLabelToAnyLanguage(context: Context, input: String): String {
    if (input == "No label") {
        return ""
    }
    if (input == "Mobile") {
        return context.resources.getString(R.string.mobile)
    }
    if (input == "Work") {
        return context.resources.getString(R.string.work)
    }
    if (input == "Home") {
        return context.resources.getString(R.string.home)
    }
    if (input == "Main") {
        return context.resources.getString(R.string.main)
    }
    if (input == "Work fax") {
        return context.resources.getString(R.string.work_fax)
    }
    if (input == "Home fax") {
        return context.resources.getString(R.string.home_fax)
    }
    if (input == "Pager") {
        return context.resources.getString(R.string.pager)
    }
    if (input == "Other") {
        return context.resources.getString(R.string.other)
    }
    if (input == "Birthday") {
        return context.resources.getString(R.string.birthday)
    }
    if (input == "Anniversary") {
        return context.resources.getString(R.string.anniversary)
    }
    if (input == "Parent") {
        return context.resources.getString(R.string.parent)
    }
    if (input == "Mother") {
        return context.resources.getString(R.string.mother)
    }
    if (input == "Father") {
        return context.resources.getString(R.string.father)
    }
    if (input == "Brother") {
        return context.resources.getString(R.string.brother)
    }
    if (input == "Sister") {
        return context.resources.getString(R.string.sister)
    }
    if (input == "Spouse") {
        return context.resources.getString(R.string.spouse)
    }
    if (input == "Child") {
        return context.resources.getString(R.string.child)
    }
    if (input == "Friend") {
        return context.resources.getString(R.string.friend)
    }
    if (input == "Relative") {
        return context.resources.getString(R.string.relative)
    }
    if (input == "Domestic partner") {
        return context.resources.getString(R.string.domestic_partner)
    }
    if (input == "Partner") {
        return context.resources.getString(R.string.partner)
    }
    if (input == "Manager") {
        return context.resources.getString(R.string.manager)
    }
    if (input == "Assistant") {
        return context.resources.getString(R.string.assistant)
    }
    if (input == "Reference") {
        return context.resources.getString(R.string.reference)
    }
    return input
}

fun String.convertAnyLanguageEmailLabelToEnglish(): String {
    if (this == "متحرك" || this == "Handy, Mobiltelefon" || this == "Móvil" || this == "Mobile" || this == "गतिमान" || this == "Seluler" || this == "携帯" || this == "이동하는" || this == "Móvel" || this == "мобильный" || this == "Mobil" || this == "Điện thoại di động" || this == "移动的") {
        return "Mobile"
    }

    if (this == "عمل" || this == "Arbeiten" || this == "Trabajar" || this == "Travail" || this == "काम" || this == "Bekerja" || this == "仕事" || this == "일하다" || this == "Trabalhar" || this == "Работа" || this == "İş" || this == "Công việc" || this == "工作") {
        return "Work"
    }

    if (this == "بيت" || this == "Heim" || this == "Hogar" || this == "Maison" || this == "घर" || this == "Rumah" || this == "家" || this == "집" || this == "Lar" || this == "Дом" || this == "Ev" || this == "Trang chủ") {
        return "Home"
    }

    if (this == "رئيسي" || this == "Hauptsächlich" || this == "Principal" || this == "मुख्य" || this == "Utama" || this == "主要" || this == "기본" || this == "Основной" || this == "Ana" || this == "Chủ yếu" || this == "主要的") {
        return "Main"
    }

    if (this == "آخر" || this == "Andere" || this == "Otro" || this == "Autre" || this == "अन्य" || this == "Lainnya" || this == "他の" || this == "다른" || this == "Outro" || this == "Другой" || this == "Diğer" || this == "Khác" || this == "其他") {
        return "Other"
    }
    return this
}

fun String.convertAnyLanguageRelationLabelToEnglish(): String {
    if (this == "Parent" || this == "الوالد" ||
        this == "Elternteil" || this == "Padre" ||
        this == "Parente" || this == "माता-पिता" ||
        this == "Induk" || this == "親" ||
        this == "조상" || this == "Pai" ||
        this == "Родитель" || this == "Ebeveyn" ||
        this == "cha mẹ" || this == "家长"
    ) {
        return "Parent"
    }
    if (this == "Mother" || this == "الأم" ||
        this == "Mutter" || this == "Madre" ||
        this == "Mère" || this == "माँ" ||
        this == "Ibu" || this == "母親" ||
        this == "어머니" || this == "Mãe" ||
        this == "Мать" || this == "Anne" ||
        this == "Mẹ" || this == "母亲"
    ) {
        return "Mother"
    }
    if (this == "Father" || this == "أب" ||
        this == "Vater" || this == "Père" || this == "पिता" ||
        this == "Ayah" || this == "父親" ||
        this == "아버지" || this == "Отец" ||
        this == "Bố" || this == "父亲"
    ) {
        return "Father"
    }
    if (this == "Brother" || this == "أخ" ||
        this == "Bruder" || this == "Hermano" ||
        this == "Frère" || this == "भाई" ||
        this == "Saudara laki-laki" || this == "兄弟" ||
        this == "형제" || this == "Irmão" ||
        this == "Брат" || this == "Erkek kardeş" ||
        this == "Anh trai"
    ) {
        return "Brother"
    }
    if (this == "Sister" || this == "أخت" ||
        this == "Schwester" || this == "Hermana" ||
        this == "Sœur" || this == "बहन" ||
        this == "Saudari" || this == "妹" ||
        this == "자매" || this == "Irmã" ||
        this == "Сестра" || this == "Kız kardeş" ||
        this == "Em gái" || this == "姐姐"
    ) {
        return "Sister"
    }
    if (this == "Spouse" || this == "زوج" ||
        this == "Ehepartner" || this == "Cónyuge" ||
        this == "Conjoint" || this == "जीवनसाथी" ||
        this == "Pasangan" || this == "配偶者" ||
        this == "배우자" || this == "Cônjuge" ||
        this == "Супруг" || this == "Eş" ||
        this == "Vợ chồng" || this == "配偶"
    ) {
        return "Spouse"
    }
    if (this == "Child" || this == "طفل" ||
        this == "Kind" || this == "Niño" ||
        this == "Enfant" || this == "बच्चा" ||
        this == "Anak" || this == "子供" ||
        this == "어린이" || this == "Criança" ||
        this == "Ребенок" || this == "Çocuk" ||
        this == "Đứa trẻ" || this == "孩子"
    ) {
        return "Child"
    }
    if (this == "Friend" || this == "صديق" ||
        this == "Freund" || this == "amigo" ||
        this == "Ami" || this == "दोस्त" ||
        this == "Teman" || this == "友達" ||
        this == "친구" || this == "Amigo" ||
        this == "Друг" || this == "Arkadaş" ||
        this == "Bạn bè" || this == "朋友"
    ) {
        return "Friend"
    }
    if (this == "Relative" || this == "نسبي" ||
        this == "Relativ" || this == "Relatif" || this == "रिश्तेदार" ||
        this == "相対的" || this == "상대적인" || this == "Relativo" ||
        this == "Родственник" || this == "Akraba" ||
        this == "Liên quan đến" || this == "相对的"
    ) {
        return "Relative"
    }
    if (this == "Domestic partner" || this == "الشريك المحلي" ||
        this == "Lebenspartner" || this == "pareja de hecho" ||
        this == "Partenaire domestique" || this == "घरेलू साथी" ||
        this == "Mitra domestik" || this == "国内パートナー" ||
        this == "국내 파트너" || this == "Parceiro doméstico" ||
        this == "Внутренний партнер" || this == "Yerli ortak" ||
        this == "Đối tác trong nước" || this == "国内合作伙伴"
    ) {
        return "Domestic partner"
    }
    if (this == "Partner" || this == "شريك" ||
        this == "Pareja" || this == "Partenaire" || this == "साथी" ||
        this == "Mitra" || this == "パートナー" ||
        this == "파트너" || this == "Parceiro" ||
        this == "Партнер" || this == "Ortak" ||
        this == "Cộng sự" || this == "伙伴"
    ) {
        return "Partner"
    }
    if (this == "Manager" || this == "مدير" ||
        this == "Gerente" || this == "Directeur" || this == "प्रबंधक" ||
        this == "Manajer" || this == "マネージャー" ||
        this == "관리자" || this == "Менеджер" || this == "Müdür" ||
        this == "Giám đốc" || this == "经理"
    ) {
        return "Manager"
    }
    if (this == "Assistant" || this == "مساعد" ||
        this == "Assistent" || this == "Asistente" ||
        this == "सहायक" || this == "Asisten" ||
        this == "アシスタント" || this == "어시스턴트" ||
        this == "Assistente" || this == "Ассистент" ||
        this == "Asistan" || this == "Trợ lý" || this == "助手"
    ) {
        return "Assistant"
    }
    if (this == "Reference" || this == "مرجع" ||
        this == "Referenz" || this == "Referencia" ||
        this == "Référence" || this == "संदर्भ" ||
        this == "Referensi" || this == "参照" ||
        this == "참조" || this == "Referência" ||
        this == "Ссылка" || this == "Referans" ||
        this == "Thẩm quyền giải quyết" || this == "参考"
    ) {
        return "Reference"
    }
    return this
}

fun String.convertAnyLanguageEventLabelToEnglish(): String {
    if (this == "عيد ميلاد" || this == "Geburtstag" || this == "Cumpleaños" || this == "Anniversaire" || this == "जन्मदिन" || this == "Hari ulang tahun" || this == "誕生日" || this == "생일" || this == "Aniversário" || this == "День рождения" || this == "Doğum günü" || this == "Sinh nhật" || this == "生日") {
        return "Birthday"
    }

    if (this == "عيد" || this == "Jubiläum" || this == "Aniversario" || this == "सालगिरह" || this == "Peringatan tahunan" || this == "記念日" || this == "기념일" || this == "Годовщина" || this == "Yıl dönümü" || this == "Dịp kỉ niệm" || this == "周年纪念日") {
        return "Anniversary"
    }

    if (this == "آخر" || this == "Andere" || this == "Otro" || this == "Autre" || this == "अन्य" || this == "Lainnya" || this == "他の" || this == "다른" || this == "Outro" || this == "Другой" || this == "Diğer" || this == "Khác" || this == "其他") {
        return "Other"
    }
    return this
}

fun String.toPhoneNumberType(): PhoneNumberType {
    return PhoneNumberType.entries.find { it.phoneType == this } ?: PhoneNumberType.OTHER
}

fun String.toEmailType(): EmailType {
    return EmailType.entries.find { it.type == this } ?: EmailType.OTHER
}

fun String.toRelationType(): RelationType {
    return RelationType.entries.find { it.type == this } ?: RelationType.RELATIVE
}

fun String.toAddressType(): AddressType {
    return AddressType.entries.find { it.type == this } ?: AddressType.OTHER
}

fun String.toEventType(): EventType {
    return EventType.entries.find { it.eventType == this } ?: EventType.BIRTH_DAY
}

fun ContactDetailModel.getAccName(): String {
    return if (numbers.isEmpty()) "Phone storage"
    else if (numbers.any { it.isPrimary == 1 }) {
        numbers.first { it.isPrimary == 1 }.accountName
    } else if (numbers.first().accountType.contains("phone", ignoreCase = true)
        || numbers.first().accountType.contains("local", ignoreCase = true)
    ) "Phone storage"
    else numbers.first().accountName
}

private val dateFormatterCache = mutableMapOf<String, SimpleDateFormat>()
private val formatterLock = Any()
fun getFormattedDate1(callDate: Long): String {
    val pattern = "dd MMMM yyyy"
    val locale = Locale.getDefault()
    val cacheKey = "${pattern}_${locale}"
    val dateFormat = synchronized(formatterLock) {
        dateFormatterCache.getOrPut(cacheKey) {
            SimpleDateFormat(pattern, locale)
        }
    }

    return synchronized(dateFormat) {
        try {
            dateFormat.format(Date(callDate))
        } catch (e: Exception) {
            "Unknown Date"
        }
    }
}


private val dateTimeFormattersCache = mutableMapOf<String, DateTimeFormatter>()

@RequiresApi(Build.VERSION_CODES.O)
fun Context.getDateHeading(callDate: Long): String {
    if (callDate <= 0) return "Unknown Date"

    val lang = changeLanguage(SharedPref.language)
    val currentDate = LocalDate.now()
    val inputDate = Instant.ofEpochMilli(callDate).atZone(ZoneId.systemDefault()).toLocalDate()

    return when {
        inputDate == currentDate -> lang.getString(R.string.today)
        inputDate.plusDays(1) == currentDate -> lang.getString(R.string.yesterday)
        inputDate.year == currentDate.year -> {
            getDateTimeFormatter("EEEE, dd MMMM", SharedPref.language).format(inputDate)
        }

        else -> {
            getDateTimeFormatter("EEEE, dd MMMM, yyyy", SharedPref.language).format(inputDate)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
private fun getDateTimeFormatter(pattern: String, language: String): DateTimeFormatter {
    val cacheKey = "$pattern-$language"
    return dateTimeFormattersCache.getOrPut(cacheKey) {
        DateTimeFormatter.ofPattern(pattern, Locale(language)).withLocale(Locale(language))
    }
}

fun Context.getCallDate(callDate: Long): String {
    val currentDate: Calendar = Calendar.getInstance()

    val lang = changeLanguage(SharedPref.language)
    val dateFormat = SimpleDateFormat("dd MMMM", Locale.getDefault())
    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

    val inputCalendar = Calendar.getInstance().apply {
        timeInMillis = callDate
    }

    return when {
        isSameDay(inputCalendar, currentDate) -> timeFormat.format(inputCalendar.time)

        isYesterday(
            inputCalendar, currentDate
        ) -> "${lang.getString(R.string.yesterday)}\n${timeFormat.format(inputCalendar.time)}"

        else -> dateFormat.format(inputCalendar.time)
    }
}

fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH) &&
            cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH)
}

fun isYesterday(cal1: Calendar, cal2: Calendar): Boolean {
    cal2.add(Calendar.DAY_OF_MONTH, -1)
    return isSameDay(cal1, cal2)
}

fun Context.getQuickMessage(msg: String): String {
    return when (msg) {
        "Please text me." -> getString(R.string.msg1)
        "Can you call back later?" -> getString(R.string.msg2)
        "I'll call you back." -> getString(R.string.msg3)
        else -> msg
    }
}

fun String.isValidEmail(): Boolean {
    return Patterns.EMAIL_ADDRESS.matcher(this).matches()
}

fun colorArray(): Array<String> {
    return arrayOf("gradiant_1", "gradiant_2", "gradiant_3", "gradiant_4", "gradiant_5")
}

//fun iconArray(): Array<Int> {
//    return arrayOf(
//        R.drawable.gradiant_1, R.drawable.gradiant_2,
//        R.drawable.gradiant_3, R.drawable.gradiant_4, R.drawable.gradiant_5
//    )
//}

//fun buttonArray(): ArrayList<Triple<Int, Int, Int>> {
//    return arrayListOf(
//        Triple(0, R.drawable.button_2_style, -1),
//        Triple(1, R.drawable.new_ic_call_accept, R.drawable.ic_call_end),
//        Triple(2, R.drawable.button_3_1_g_style, R.drawable.button_3_1_r_style),
//        Triple(3, R.drawable.button_3_2_g_style, R.drawable.button_3_2_r_style),
//        Triple(4, R.drawable.button_3_3_g_style, R.drawable.button_3_3_r_style),
//        Triple(5, R.drawable.button_3_4_g_style, R.drawable.button_3_4_r_style),
//        Triple(6, R.drawable.button_3_5_g_style, R.drawable.button_3_5_r_style),
//        Triple(7, R.drawable.button_3_6_g_style, R.drawable.button_3_6_r_style),
//        Triple(8, R.drawable.button_3_7_g_style, R.drawable.button_3_7_r_style),
//        Triple(9, R.drawable.button_3_8_g_style, R.drawable.button_3_8_r_style),
//        Triple(10, R.drawable.button_3_9_g_style, R.drawable.button_3_9_r_style),
//        Triple(11, R.drawable.button_3_10_g_style, R.drawable.button_3_10_r_style),
//        Triple(12, R.drawable.button_3_11_g_style, R.drawable.button_3_11_r_style),
//        Triple(13, R.drawable.button_3_12_g_style, R.drawable.button_3_12_r_style),
//        Triple(14, R.drawable.button_3_13_g_style, R.drawable.button_3_13_r_style),
//        Triple(15, R.drawable.button_3_14_g_style, R.drawable.button_3_14_r_style),
//        Triple(16, R.drawable.button_3_15_g_style, R.drawable.button_3_15_r_style),
//        Triple(17, R.drawable.button_3_16_g_style, R.drawable.button_3_16_r_style),
//        Triple(18, R.drawable.button_3_17_g_style, R.drawable.button_3_17_r_style),
//        Triple(19, R.drawable.button_3_18_g_style, R.drawable.button_3_18_r_style),
//    )
//}

//fun Context.bgArray(): ArrayList<Pair<String, String>> {
//    return arrayListOf(
//        Pair("bg1", getString(R.string.bg1)),
//        Pair("bg2", getString(R.string.bg2)),
//        Pair("bg3", getString(R.string.bg3)),
//        Pair("bg4", getString(R.string.bg4)),
//        Pair("bg5", getString(R.string.bg5)),
//        Pair("bg6", getString(R.string.bg6)),
//        Pair("bg7", getString(R.string.bg7)),
//        Pair("bg8", getString(R.string.bg8)),
//        Pair("bg9", getString(R.string.bg9)),
//        Pair("bg10", getString(R.string.bg10)),
//        Pair("bg11", getString(R.string.bg11)),
//        Pair("bg12", getString(R.string.bg12)),
//        Pair("bg13", getString(R.string.bg13)),
//    )
//}

fun videoArray(): ArrayList<Pair<String, String>> {
    return arrayListOf(
        Pair("c1.mp4", "https://candlestick.b-cdn.net/Contact/c1.mp4"),
        Pair("c2.mp4", "https://candlestick.b-cdn.net/Contact/c2.mp4"),
        Pair("c3.mp4", "https://candlestick.b-cdn.net/Contact/c3.mp4"),
        Pair("c21.mp4", "https://candlestick.b-cdn.net/Contact/c21.mp4"),
        Pair("c5.mp4", "https://candlestick.b-cdn.net/Contact/c5.mp4"),
        Pair("c6.mp4", "https://candlestick.b-cdn.net/Contact/c6.mp4"),
        Pair("c7.mp4", "https://candlestick.b-cdn.net/Contact/c7.mp4"),
        Pair("c8.mp4", "https://candlestick.b-cdn.net/Contact/c8.mp4"),
        Pair("c9.mp4", "https://candlestick.b-cdn.net/Contact/c9.mp4"),
        Pair("c10.mp4", "https://candlestick.b-cdn.net/Contact/c10.mp4"),
        Pair("c11.mp4", "https://candlestick.b-cdn.net/Contact/c11.mp4"),
        Pair("c12.mp4", "https://candlestick.b-cdn.net/Contact/c12.mp4"),
        Pair("c13.mp4", "https://candlestick.b-cdn.net/Contact/c13.mp4"),
        Pair("c14.mp4", "https://candlestick.b-cdn.net/Contact/c14.mp4"),
        Pair("c15.mp4", "https://candlestick.b-cdn.net/Contact/c15.mp4"),
        Pair("c16.mp4", "https://candlestick.b-cdn.net/Contact/c16.mp4"),
        Pair("c22.mp4", "https://candlestick.b-cdn.net/Contact/c22.mp4"),
        Pair("c18.mp4", "https://candlestick.b-cdn.net/Contact/c18.mp4"),
        Pair("c19.mp4", "https://candlestick.b-cdn.net/Contact/c19.mp4"),
        Pair("c20.mp4", "https://candlestick.b-cdn.net/Contact/c20.mp4")
    )
}

fun getTextDark(key: String): Boolean {
    if (key == "c1.mp4" || key == "c2.mp4" || key == "c21.mp4" || key == "c6.mp4" || key == "c11.mp4" || key == "c13.mp4" || key == "c14.mp4") {
        return true
    }
    return false
}

fun Context.downloadVideo(url: String, fileName: String, onDownloadComplete: (File?) -> Unit) {
    CoroutineScope(Dispatchers.IO).launch {
        try {
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.connect()

            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val inputStream = connection.inputStream

                val file = File(dataDir, fileName)
                val outputStream = FileOutputStream(file)

                val buffer = ByteArray(1024)
                var len: Int
                while (inputStream.read(buffer).also { len = it } != -1) {
                    outputStream.write(buffer, 0, len)
                }

                outputStream.close()
                inputStream.close()

                withContext(Dispatchers.Main) {
                    onDownloadComplete(file)
                }
            } else {
                withContext(Dispatchers.Main) {
                    onDownloadComplete(null)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            withContext(Dispatchers.Main) {
                onDownloadComplete(null)
            }
        }
    }
}

//fun Context.getBgName(key: String): String? {
//    return bgArray().find { it.first == key }?.second
//}

@SuppressLint("Range")
fun Context.getCountryCode(phoneNumber: String): String? {
    val cursor = contentResolver.query(
        ContactsContract.Data.CONTENT_URI,
        arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
        "${ContactsContract.Data.MIMETYPE} = ? AND ${ContactsContract.CommonDataKinds.Phone.NUMBER} LIKE ?",
        arrayOf("vnd.android.cursor.item/vnd.com.whatsapp.profile", "%$phoneNumber%"),
        null
    )

    cursor?.use {
        if (it.moveToFirst()) {
            return it.getString(it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER))
        }
    }
    return phoneNumber
}