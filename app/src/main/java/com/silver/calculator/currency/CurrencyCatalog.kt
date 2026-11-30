package com.silver.calculator.currency

data class CurrencyInfo(
    val code: String,
    val name: String,
    val symbol: String,
    val country: String
)

object CurrencyCatalog {
    val all: List<CurrencyInfo> = listOf(
        CurrencyInfo("USD", "US Dollar", "$", "United States"),
        CurrencyInfo("EUR", "Euro", "€", "Eurozone / European Union"),
        CurrencyInfo("GBP", "British Pound", "£", "United Kingdom"),
        CurrencyInfo("JPY", "Japanese Yen", "¥", "Japan"),
        CurrencyInfo("CAD", "Canadian Dollar", "CA$", "Canada"),
        CurrencyInfo("AUD", "Australian Dollar", "A$", "Australia"),
        CurrencyInfo("CHF", "Swiss Franc", "CHF", "Switzerland"),
        CurrencyInfo("CNY", "Chinese Yuan", "¥", "China"),
        CurrencyInfo("INR", "Indian Rupee", "₹", "India"),
        CurrencyInfo("NGN", "Nigerian Naira", "₦", "Nigeria"),
        CurrencyInfo("GHS", "Ghanaian Cedi", "₵", "Ghana"),
        CurrencyInfo("ZAR", "South African Rand", "R", "South Africa"),
        CurrencyInfo("KES", "Kenyan Shilling", "KSh", "Kenya"),
        CurrencyInfo("EGP", "Egyptian Pound", "E£", "Egypt"),
        CurrencyInfo("MAD", "Moroccan Dirham", "MAD", "Morocco"),
        CurrencyInfo("ETB", "Ethiopian Birr", "Br", "Ethiopia"),
        CurrencyInfo("TZS", "Tanzanian Shilling", "TSh", "Tanzania"),
        CurrencyInfo("UGX", "Ugandan Shilling", "USh", "Uganda"),
        CurrencyInfo("XOF", "West African CFA Franc", "CFA", "Benin, Senegal, Ivory Coast, Togo"),
        CurrencyInfo("XAF", "Central African CFA Franc", "FCFA", "Cameroon, Gabon, Chad, Congo"),
        CurrencyInfo("RWF", "Rwandan Franc", "RF", "Rwanda"),
        CurrencyInfo("DZD", "Algerian Dinar", "DA", "Algeria"),
        CurrencyInfo("TND", "Tunisian Dinar", "DT", "Tunisia"),
        CurrencyInfo("BWP", "Botswana Pula", "P", "Botswana"),
        CurrencyInfo("MUR", "Mauritian Rupee", "₨", "Mauritius"),
        CurrencyInfo("NAD", "Namibian Dollar", "N$", "Namibia"),
        CurrencyInfo("ZMW", "Zambian Kwacha", "ZK", "Zambia"),
        CurrencyInfo("AED", "UAE Dirham", "د.إ", "United Arab Emirates"),
        CurrencyInfo("SAR", "Saudi Riyal", "﷼", "Saudi Arabia"),
        CurrencyInfo("QAR", "Qatari Riyal", "QR", "Qatar"),
        CurrencyInfo("KWD", "Kuwaiti Dinar", "KD", "Kuwait"),
        CurrencyInfo("BHD", "Bahraini Dinar", "BD", "Bahrain"),
        CurrencyInfo("OMR", "Omani Rial", "OMR", "Oman"),
        CurrencyInfo("JOD", "Jordanian Dinar", "JD", "Jordan"),
        CurrencyInfo("ILS", "Israeli New Shekel", "₪", "Israel"),
        CurrencyInfo("TRY", "Turkish Lira", "₺", "Turkey"),
        CurrencyInfo("KRW", "South Korean Won", "₩", "South Korea"),
        CurrencyInfo("SGD", "Singapore Dollar", "S$", "Singapore"),
        CurrencyInfo("HKD", "Hong Kong Dollar", "HK$", "Hong Kong"),
        CurrencyInfo("TWD", "New Taiwan Dollar", "NT$", "Taiwan"),
        CurrencyInfo("MYR", "Malaysian Ringgit", "RM", "Malaysia"),
        CurrencyInfo("IDR", "Indonesian Rupiah", "Rp", "Indonesia"),
        CurrencyInfo("THB", "Thai Baht", "฿", "Thailand"),
        CurrencyInfo("VND", "Vietnamese Dong", "₫", "Vietnam"),
        CurrencyInfo("PHP", "Philippine Peso", "₱", "Philippines"),
        CurrencyInfo("PKR", "Pakistani Rupee", "₨", "Pakistan"),
        CurrencyInfo("BDT", "Bangladeshi Taka", "৳", "Bangladesh"),
        CurrencyInfo("LKR", "Sri Lankan Rupee", "Rs", "Sri Lanka"),
        CurrencyInfo("NPR", "Nepalese Rupee", "Rs", "Nepal"),
        CurrencyInfo("MMK", "Myanmar Kyat", "K", "Myanmar"),
        CurrencyInfo("KHR", "Cambodian Riel", "៛", "Cambodia"),
        CurrencyInfo("KZT", "Kazakhstani Tenge", "₸", "Kazakhstan"),
        CurrencyInfo("UZS", "Uzbekistani Som", "soʻm", "Uzbekistan"),
        CurrencyInfo("NZD", "New Zealand Dollar", "NZ$", "New Zealand"),
        CurrencyInfo("FJD", "Fijian Dollar", "FJ$", "Fiji"),
        CurrencyInfo("PGK", "Papua New Guinean Kina", "K", "Papua New Guinea"),
        CurrencyInfo("BRL", "Brazilian Real", "R$", "Brazil"),
        CurrencyInfo("MXN", "Mexican Peso", "MX$", "Mexico"),
        CurrencyInfo("ARS", "Argentine Peso", "$", "Argentina"),
        CurrencyInfo("CLP", "Chilean Peso", "CLP$", "Chile"),
        CurrencyInfo("COP", "Colombian Peso", "COL$", "Colombia"),
        CurrencyInfo("PEN", "Peruvian Sol", "S/", "Peru"),
        CurrencyInfo("UYU", "Uruguayan Peso", "\$U", "Uruguay"),
        CurrencyInfo("BOB", "Bolivian Boliviano", "Bs.", "Bolivia"),
        CurrencyInfo("PYG", "Paraguayan Guarani", "₲", "Paraguay"),
        CurrencyInfo("VES", "Venezuelan Bolivar", "Bs.", "Venezuela"),
        CurrencyInfo("CRC", "Costa Rican Colon", "₡", "Costa Rica"),
        CurrencyInfo("DOP", "Dominican Peso", "RD$", "Dominican Republic"),
        CurrencyInfo("GTQ", "Guatemalan Quetzal", "Q", "Guatemala"),
        CurrencyInfo("JMD", "Jamaican Dollar", "J$", "Jamaica"),
        CurrencyInfo("TTD", "Trinidad & Tobago Dollar", "TT$", "Trinidad and Tobago"),
        CurrencyInfo("NOK", "Norwegian Krone", "kr", "Norway"),
        CurrencyInfo("SEK", "Swedish Krona", "kr", "Sweden"),
        CurrencyInfo("DKK", "Danish Krone", "kr", "Denmark"),
        CurrencyInfo("ISK", "Icelandic Krona", "kr", "Iceland"),
        CurrencyInfo("PLN", "Polish Zloty", "zł", "Poland"),
        CurrencyInfo("CZK", "Czech Koruna", "Kč", "Czech Republic"),
        CurrencyInfo("HUF", "Hungarian Forint", "Ft", "Hungary"),
        CurrencyInfo("RON", "Romanian Leu", "lei", "Romania"),
        CurrencyInfo("BGN", "Bulgarian Lev", "лв", "Bulgaria"),
        CurrencyInfo("RSD", "Serbian Dinar", "дин.", "Serbia"),
        CurrencyInfo("UAH", "Ukrainian Hryvnia", "₴", "Ukraine"),
        CurrencyInfo("RUB", "Russian Ruble", "₽", "Russia"),
        CurrencyInfo("GEL", "Georgian Lari", "₾", "Georgia"),
        CurrencyInfo("AMD", "Armenian Dram", "֏", "Armenia"),
        CurrencyInfo("AZN", "Azerbaijani Manat", "₼", "Azerbaijan"),
        CurrencyInfo("BYN", "Belarusian Ruble", "Br", "Belarus"),
        CurrencyInfo("MDL", "Moldovan Leu", "L", "Moldova"),
        CurrencyInfo("ALL", "Albanian Lek", "L", "Albania"),
        CurrencyInfo("MKD", "Macedonian Denar", "ден", "North Macedonia"),
        CurrencyInfo("BAM", "Bosnia Convertible Mark", "KM", "Bosnia and Herzegovina"),
        CurrencyInfo("IQD", "Iraqi Dinar", "ع.د", "Iraq"),
        CurrencyInfo("IRR", "Iranian Rial", "﷼", "Iran"),
        CurrencyInfo("LBP", "Lebanese Pound", "ل.ل", "Lebanon"),
        CurrencyInfo("AFN", "Afghan Afghani", "؋", "Afghanistan"),
        CurrencyInfo("MNT", "Mongolian Tugrik", "₮", "Mongolia"),
        CurrencyInfo("AOA", "Angolan Kwanza", "Kz", "Angola"),
        CurrencyInfo("MZN", "Mozambican Metical", "MT", "Mozambique"),
        CurrencyInfo("MGA", "Malagasy Ariary", "Ar", "Madagascar"),
        CurrencyInfo("SCR", "Seychellois Rupee", "₨", "Seychelles"),
        CurrencyInfo("BBD", "Barbadian Dollar", "Bds$", "Barbados"),
        CurrencyInfo("BSD", "Bahamian Dollar", "B$", "Bahamas"),
        CurrencyInfo("BZD", "Belize Dollar", "BZ$", "Belize"),
        CurrencyInfo("HNL", "Honduran Lempira", "L", "Honduras"),
        CurrencyInfo("NIO", "Nicaraguan Cordoba", "C$", "Nicaragua"),
        CurrencyInfo("PAB", "Panamanian Balboa", "B/.", "Panama"),
        CurrencyInfo("GYD", "Guyanese Dollar", "G$", "Guyana"),
        CurrencyInfo("SRD", "Surinamese Dollar", "$", "Suriname"),
        CurrencyInfo("BND", "Brunei Dollar", "B$", "Brunei"),
        CurrencyInfo("LAK", "Lao Kip", "₭", "Laos"),
        CurrencyInfo("MVR", "Maldivian Rufiyaa", "Rf", "Maldives"),
        CurrencyInfo("BTN", "Bhutanese Ngultrum", "Nu.", "Bhutan"),
        CurrencyInfo("KGS", "Kyrgyzstani Som", "с", "Kyrgyzstan"),
        CurrencyInfo("TJS", "Tajikistani Somoni", "SM", "Tajikistan"),
        CurrencyInfo("TMT", "Turkmenistani Manat", "m", "Turkmenistan")
    )

    private val byCode: Map<String, CurrencyInfo> = all.associateBy { it.code }

    fun findByCode(code: String): CurrencyInfo? = byCode[code.uppercase()]

    fun search(query: String, availableCodes: Set<String>? = null): List<CurrencyInfo> {
        val baseList = if (availableCodes.isNullOrEmpty()) {
            all
        } else {
            val known = all.filter { it.code in availableCodes }
            val extraCodes = (availableCodes - byCode.keys).sorted().map {
                CurrencyInfo(it, it, it, "International")
            }
            known + extraCodes
        }

        val q = query.trim().lowercase()
        if (q.isEmpty()) return baseList

        return baseList.filter { item ->
            item.code.lowercase().contains(q) ||
                item.name.lowercase().contains(q) ||
                item.country.lowercase().contains(q)
        }
    }
}
