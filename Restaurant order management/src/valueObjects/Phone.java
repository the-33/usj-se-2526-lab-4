package valueObjects;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.PhoneNumberUtil.PhoneNumberFormat;
import com.google.i18n.phonenumbers.Phonenumber.PhoneNumber;

import java.util.Objects;

public class Phone 
{
    public final String number;
    public final Country country;

    private Phone(String nationalNumber, Country country)
    {
        this.number = nationalNumber;
        this.country = country;
    }

    public static Phone fromRaw(String raw)
    {
        Objects.requireNonNull(raw, "raw");
        return parseKeepingNSN(raw, "ZZ", null);
    }

    public static Phone fromCountry(String raw, Country country)
    {
        Objects.requireNonNull(raw, "raw");
        Objects.requireNonNull(country, "country");
        return parseKeepingNSN(raw, country.code, country);
    }

    public static Phone fromCountry(String raw, String countryName)
    {
        Objects.requireNonNull(countryName, "countryName");
        Country c = Country.fromName(countryName);
        return fromCountry(raw, c);
    }

    public static Phone fromCountryCode(String raw, String countryCode)
    {
        Objects.requireNonNull(countryCode, "countryCode");
        Country c = Country.fromCode(countryCode);
        return fromCountry(raw, c);
    }

    public static Phone fromPhoneCode(String raw, String phoneCode)
    {
        Objects.requireNonNull(raw, "raw");
        Objects.requireNonNull(phoneCode, "phoneCode");
        String trimmed = raw.trim();
        String cc = phoneCode.startsWith("+") ? phoneCode : "+" + phoneCode;
        String candidate = trimmed.startsWith("+") ? trimmed : (cc + trimmed);
        return parseKeepingNSN(candidate, "ZZ", null);
    }

    private static Phone parseKeepingNSN(String raw, String defaultRegion, Country countryHint) throws IllegalArgumentException
    {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number is empty");
        }

        PhoneNumberUtil util = PhoneNumberUtil.getInstance();
        try {
            PhoneNumber num = util.parse(raw, defaultRegion);

            if (countryHint != null) {
                String iso = countryHint.code;
                if (!util.isValidNumberForRegion(num, iso)) {
                    throw new IllegalArgumentException(
                        "Invalid phone number for country " + iso + ": " + raw
                    );
                }

                String nsn = util.getNationalSignificantNumber(num);
                return new Phone(nsn, countryHint);
            }

            if (!util.isValidNumber(num)) {
                throw new IllegalArgumentException("Invalid phone number: " + raw);
            }

            String region = util.getRegionCodeForNumber(num);
            Country detected = null;

            if (region != null && !region.isEmpty()) {
                try {
                    detected = Country.fromCode(region);
                } catch (Exception ignore) {
                    detected = null;
                }
            }

            if (detected == null) {
                int ccInt = num.getCountryCode();
                String ccPlus = "+" + ccInt;
                try {
                    detected = Country.fromPhoneCode(ccPlus);
                } catch (Exception e) {
                    String e164 = util.format(num, PhoneNumberFormat.E164);
                    throw new IllegalArgumentException(
                        "Unable to detect country for number: " + e164
                    );
                }
            }

            String nsn = util.getNationalSignificantNumber(num);
            return new Phone(nsn, detected);

        } catch (NumberParseException e) {
            throw new IllegalArgumentException(
                "Cannot parse phone number: " + raw + " (" + e.getMessage() + ")", e
            );
        }
    }

    public String getE164()
    {
        return country.phoneCode + number;
    }

    @Override
    public boolean equals(Object o)
    {
        if (this == o) return true;
        if (!(o instanceof Phone)) return false;
        Phone other = (Phone) o;
        return this.getE164().equals(other.getE164());
    }
}
