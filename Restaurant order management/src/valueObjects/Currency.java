package valueObjects;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public enum Currency {

    EUR("EUR", "Euro", "€", new String[]{"EU","DE","FR","ES","IT","NL","PT","BE","IE","AT","GR","FI","CY","LU","SI","MT","SK","EE","LV","LT"}, 1.00),
    USD("USD", "US Dollar", "$", new String[]{"US","EC","SV","PA"}, 1.07),
    GBP("GBP", "British Pound", "£", new String[]{"GB"}, 0.85),
    CHF("CHF", "Swiss Franc", "CHF", new String[]{"CH","LI"}, 0.96),
    CAD("CAD", "Canadian Dollar", "$", new String[]{"CA"}, 1.47),
    AUD("AUD", "Australian Dollar", "$", new String[]{"AU"}, 1.62),
    NZD("NZD", "New Zealand Dollar", "$", new String[]{"NZ"}, 1.73),
    JPY("JPY", "Japanese Yen", "¥", new String[]{"JP"}, 161.0),
    CNY("CNY", "Chinese Yuan", "¥", new String[]{"CN"}, 7.78),
    HKD("HKD", "Hong Kong Dollar", "$", new String[]{"HK"}, 8.36),
    SGD("SGD", "Singapore Dollar", "$", new String[]{"SG"}, 1.46),
    KRW("KRW", "South Korean Won", "₩", new String[]{"KR"}, 1452.0),
    INR("INR", "Indian Rupee", "₹", new String[]{"IN"}, 89.6),
    MXN("MXN", "Mexican Peso", "$", new String[]{"MX"}, 19.8),
    BRL("BRL", "Brazilian Real", "R$", new String[]{"BR"}, 6.07),
    ARS("ARS", "Argentine Peso", "$", new String[]{"AR"}, 996.0),
    CLP("CLP", "Chilean Peso", "$", new String[]{"CL"}, 1034.0),
    COP("COP", "Colombian Peso", "$", new String[]{"CO"}, 4590.0),
    PEN("PEN", "Peruvian Sol", "S/", new String[]{"PE"}, 4.10),
    UYU("UYU", "Uruguayan Peso", "$U", new String[]{"UY"}, 45.2),
    BOB("BOB", "Bolivian Boliviano", "Bs.", new String[]{"BO"}, 7.38),
    DOP("DOP", "Dominican Peso", "RD$", new String[]{"DO"}, 63.1),
    PYG("PYG", "Paraguayan Guarani", "₲", new String[]{"PY"}, 8145.0),
    CZK("CZK", "Czech Koruna", "Kč", new String[]{"CZ"}, 25.4),
    PLN("PLN", "Polish Zloty", "zł", new String[]{"PL"}, 4.38),
    HUF("HUF", "Hungarian Forint", "Ft", new String[]{"HU"}, 390.0),
    RON("RON", "Romanian Leu", "lei", new String[]{"RO"}, 4.97),
    BGN("BGN", "Bulgarian Lev", "лв", new String[]{"BG"}, 1.96),
    SEK("SEK", "Swedish Krona", "kr", new String[]{"SE"}, 11.4),
    NOK("NOK", "Norwegian Krone", "kr", new String[]{"NO"}, 11.8),
    DKK("DKK", "Danish Krone", "kr", new String[]{"DK"}, 7.46),
    ISK("ISK", "Icelandic Krona", "kr", new String[]{"IS"}, 150.0),
    TRY("TRY", "Turkish Lira", "₺", new String[]{"TR"}, 35.6),
    AED("AED", "UAE Dirham", "د.إ", new String[]{"AE"}, 3.94),
    SAR("SAR", "Saudi Riyal", "﷼", new String[]{"SA"}, 4.01),
    QAR("QAR", "Qatari Riyal", "﷼", new String[]{"QA"}, 3.91),
    KWD("KWD", "Kuwaiti Dinar", "د.ك", new String[]{"KW"}, 0.33),
    BHD("BHD", "Bahraini Dinar", "ب.د", new String[]{"BH"}, 0.40),
    OMR("OMR", "Omani Rial", "﷼", new String[]{"OM"}, 0.41),
    ILS("ILS", "Israeli Shekel", "₪", new String[]{"IL"}, 4.07),
    EGP("EGP", "Egyptian Pound", "£", new String[]{"EG"}, 52.5),
    ZAR("ZAR", "South African Rand", "R", new String[]{"ZA"}, 19.6),
    MAD("MAD", "Moroccan Dirham", "د.م.", new String[]{"MA"}, 10.8),
    TND("TND", "Tunisian Dinar", "د.ت", new String[]{"TN"}, 3.34),
    NGN("NGN", "Nigerian Naira", "₦", new String[]{"NG"}, 1750.0),
    GHS("GHS", "Ghanaian Cedi", "₵", new String[]{"GH"}, 15.6),
    KES("KES", "Kenyan Shilling", "KSh", new String[]{"KE"}, 157.0),
    UGX("UGX", "Ugandan Shilling", "USh", new String[]{"UG"}, 4290.0),
    TZS("TZS", "Tanzanian Shilling", "TSh", new String[]{"TZ"}, 2930.0),
    RUB("RUB", "Russian Ruble", "₽", new String[]{"RU"}, 97.0),
    UAH("UAH", "Ukrainian Hryvnia", "₴", new String[]{"UA"}, 44.2),
    BYN("BYN", "Belarusian Ruble", "Br", new String[]{"BY"}, 3.52),
    GEL("GEL", "Georgian Lari", "₾", new String[]{"GE"}, 2.86),
    AMD("AMD", "Armenian Dram", "֏", new String[]{"AM"}, 413.0),
    KZT("KZT", "Kazakh Tenge", "₸", new String[]{"KZ"}, 520.0),
    THB("THB", "Thai Baht", "฿", new String[]{"TH"}, 39.4),
    VND("VND", "Vietnamese Dong", "₫", new String[]{"VN"}, 27100.0),
    MYR("MYR", "Malaysian Ringgit", "RM", new String[]{"MY"}, 5.04),
    IDR("IDR", "Indonesian Rupiah", "Rp", new String[]{"ID"}, 17400.0),
    PHP("PHP", "Philippine Peso", "₱", new String[]{"PH"}, 63.1),
    PKR("PKR", "Pakistani Rupee", "Rs", new String[]{"PK"}, 300.0);

    public final String code;
    public final String name;
    public final String symbol;
    public final String[] countryCodes;
    public final double valuePerEuro;

    private Currency(String code, String name, String symbol, String[] countryCodes, double valuePerEuro) {
        this.code = code;
        this.name = name;
        this.symbol = symbol;
        this.countryCodes = countryCodes;
        this.valuePerEuro = valuePerEuro;
    }

    public double convertFromEuro(double euros) { return euros * valuePerEuro; }
    public double convertToEuro(double amount) { return amount / valuePerEuro; }

    public double convertTo(double amount, Currency currency)
    {
        double inEuros = this.convertToEuro(amount);
        return currency.convertFromEuro(inEuros);
    }

    public static Currency fromCode(String code) {
        if (code == null) return null;
        String c = code.trim().toUpperCase();
        for (Currency cur : values()) {
            if (cur.code.equalsIgnoreCase(c)) return cur;
        }
        return null;
    }

    public static Currency fromName(String name) {
        if (name == null) return null;
        String n = name.trim().toLowerCase();
        for (Currency cur : values()) {
            if (cur.name.toLowerCase().equals(n)) return cur;
        }
        return null;
    }

    public static Currency fromCountry(String countryCode) {
        if (countryCode == null) return null;
        String cc = countryCode.trim().toUpperCase();
        for (Currency cur : values()) {
            if (Arrays.stream(cur.countryCodes).anyMatch(c -> c.equalsIgnoreCase(cc))) {
                return cur;
            }
        }
        return null;
    }

    private static final Map<String, Currency> SYMBOL_PRIORITY = new HashMap<>();
    static {
        SYMBOL_PRIORITY.put("$", USD);
        SYMBOL_PRIORITY.put("¥", JPY);
        SYMBOL_PRIORITY.put("£", GBP);
        SYMBOL_PRIORITY.put("€", EUR);
        SYMBOL_PRIORITY.put("kr", SEK);
        SYMBOL_PRIORITY.put("₩", KRW);
        SYMBOL_PRIORITY.put("₹", INR);
    }

    public static Currency fromSymbol(String symbol) {
        if (symbol == null || symbol.isBlank()) return null;
        String s = symbol.trim();
        if (SYMBOL_PRIORITY.containsKey(s)) return SYMBOL_PRIORITY.get(s);
        for (Currency cur : values()) if (cur.symbol.equals(s)) return cur;
        return null;
    }
}
