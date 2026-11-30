package com.ayoub.modakharati.data

/** A currency the user can pick for their income. Symbol is shown next to every amount. */
data class Currency(
    val code: String,
    val symbol: String,
    val nameAr: String,
    val nameEn: String
)

val CURRENCIES = listOf(
    Currency("DZD", "دج", "دينار جزائري", "Algerian Dinar"),
    Currency("USD", "$", "دولار أمريكي", "US Dollar"),
    Currency("EUR", "€", "يورو", "Euro"),
    Currency("GBP", "£", "جنيه إسترليني", "British Pound"),
    Currency("SAR", "ر.س", "ريال سعودي", "Saudi Riyal"),
    Currency("AED", "د.إ", "درهم إماراتي", "UAE Dirham"),
    Currency("QAR", "ر.ق", "ريال قطري", "Qatari Riyal"),
    Currency("KWD", "د.ك", "دينار كويتي", "Kuwaiti Dinar"),
    Currency("EGP", "ج.م", "جنيه مصري", "Egyptian Pound"),
    Currency("MAD", "د.م.", "درهم مغربي", "Moroccan Dirham"),
    Currency("TND", "د.ت", "دينار تونسي", "Tunisian Dinar"),
    Currency("LYD", "د.ل", "دينار ليبي", "Libyan Dinar"),
    Currency("TRY", "₺", "ليرة تركية", "Turkish Lira"),
    Currency("JPY", "¥", "ين ياباني", "Japanese Yen"),
    Currency("CNY", "¥", "يوان صيني", "Chinese Yuan"),
    Currency("INR", "₹", "روبية هندية", "Indian Rupee"),
    Currency("CAD", "$", "دولار كندي", "Canadian Dollar"),
    Currency("CHF", "CHF", "فرنك سويسري", "Swiss Franc"),
    Currency("AUD", "$", "دولار أسترالي", "Australian Dollar"),
    Currency("BHD", "د.ب", "دينار بحريني", "Bahraini Dinar"),
    Currency("OMR", "ر.ع.", "ريال عماني", "Omani Rial"),
    Currency("JOD", "د.أ", "دينار أردني", "Jordanian Dinar")
)

fun currencyByCode(code: String): Currency =
    CURRENCIES.firstOrNull { it.code == code } ?: CURRENCIES.first()
