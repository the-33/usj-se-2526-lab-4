package valueObjects;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

public final class Address
{
    public final Street street;
    public final String houseNumber;
    public final String unit;
    public final City city;
    public final Region region;
    public final String postalCode;
    public final Country country;
    public final Double latitude;
    public final Double longitude;

    private static final Map<String, Pattern> POSTAL_PATTERNS = Map.ofEntries(
        Map.entry("ES", Pattern.compile("^\\d{5}$")),
        Map.entry("US", Pattern.compile("^\\d{5}(?:-\\d{4})?$")),
        Map.entry("GB", Pattern.compile("^(GIR\\s?0AA|(?:[A-Z]{1,2}\\d[A-Z\\d]?\\s?\\d[ABD-HJLN-UW-Z]{2}))$")),
        Map.entry("FR", Pattern.compile("^\\d{5}$")),
        Map.entry("DE", Pattern.compile("^\\d{5}$")),
        Map.entry("IT", Pattern.compile("^\\d{5}$")),
        Map.entry("PT", Pattern.compile("^\\d{4}-\\d{3}$")),
        Map.entry("NL", Pattern.compile("^[1-9]\\d{3}\\s?[A-Z]{2}$")),
        Map.entry("CA", Pattern.compile("^[ABCEGHJ-NPRSTVXY]\\d[ABCEGHJ-NPRSTV-Z]\\s?\\d[ABCEGHJ-NPRSTV-Z]\\d$")),
        Map.entry("AU", Pattern.compile("^\\d{4}$")),
        Map.entry("BE", Pattern.compile("^\\d{4}$")),
        Map.entry("CH", Pattern.compile("^\\d{4}$"))
    );

    private Address(
            Street street,
            String houseNumber,
            String unit,
            City city,
            Region region,
            String postalCode,
            Country country,
            Double latitude,
            Double longitude
    ) throws IllegalArgumentException
    {
        this.street = Objects.requireNonNull(street, "street is required");
        this.houseNumber = requireNonBlank(houseNumber, "houseNumber is required").trim();
        this.unit = unit != null ? unit.trim() : null;
        this.city = Objects.requireNonNull(city, "city is required");
        this.region = Objects.requireNonNull(region, "region is required");
        this.country = Objects.requireNonNull(country, "country is required");
        postalCode = requireNonBlank(postalCode, "postalCode is required").trim();
        if (!region.country.equals(country)) {
            throw new IllegalArgumentException("Region does not belong to country " + country.code);
        }
        if (!city.region.equals(region)) {
            throw new IllegalArgumentException("City does not belong to region " + region.name + " (" + region.code + ")");
        }
        if (!city.country.equals(country)) {
            throw new IllegalArgumentException("City country mismatch: " + city.country.code + " != " + country.code);
        }
        String normalizedPostal = normalizePostal(postalCode, country.code);
        if (!isPostalValidForCountry(normalizedPostal, country.code)) {
            throw new IllegalArgumentException("Invalid postal code for " + country.code + ": " + postalCode);
        }
        this.postalCode = normalizedPostal;
        if (latitude != null && (latitude < -90.0 || latitude > 90.0)) {
            throw new IllegalArgumentException("Latitude out of range [-90, +90]: " + latitude);
        }
        if (longitude != null && (longitude < -180.0 || longitude > 180.0)) {
            throw new IllegalArgumentException("Longitude out of range [-180, +180]: " + longitude);
        }
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public static Address of(
            Street street,
            String houseNumber,
            String postalCode,
            City city
    )
    {
        return new Address(street, houseNumber, null, city, city.region, postalCode, city.country, null, null);
    }

    public static Address of(
            Street street,
            String houseNumber,
            String unit,
            String postalCode,
            City city
    )
    {
        return new Address(street, houseNumber, unit, city, city.region, postalCode, city.country, null, null);
    }

    public static Address of(
            Street street,
            String houseNumber,
            String unit,
            String postalCode,
            City city,
            Double latitude,
            Double longitude
    )
    {
        return new Address(street, houseNumber, unit, city, city.region, postalCode, city.country, latitude, longitude);
    }

    private static String requireNonBlank(String s, String message)
    {
        if (s == null || s.trim().isEmpty()) throw new IllegalArgumentException(message);
        return s;
    }

    private static String normalizePostal(String postal, String countryIso2)
    {
        String p = postal.trim();
        String iso = countryIso2.toUpperCase(Locale.ROOT);
        if (iso.equals("GB") || iso.equals("NL") || iso.equals("CA")) {
            p = p.toUpperCase(Locale.ROOT).replaceAll("\\s+", "");
            if (iso.equals("GB") && p.length() > 3) {
                return p.substring(0, p.length() - 3) + " " + p.substring(p.length() - 3);
            }
            if (iso.equals("NL") && p.length() == 6) {
                return p.substring(0, 4) + " " + p.substring(4);
            }
            if (iso.equals("CA") && p.length() == 6) {
                return p.substring(0, 3) + " " + p.substring(3);
            }
            return p;
        }
        return p;
    }

    private static boolean isPostalValidForCountry(String postal, String countryIso2)
    {
        Pattern pat = POSTAL_PATTERNS.get(countryIso2.toUpperCase(Locale.ROOT));
        if (pat == null) {
            return !postal.isBlank();
        }
        return pat.matcher(postal.toUpperCase(Locale.ROOT)).matches();
    }

    public String toSingleLine()
    {
        StringBuilder sb = new StringBuilder();
        sb.append(street.name).append(" ").append(street.type.abbreviation).append(" ").append(houseNumber);
        if (unit != null && !unit.isBlank()) sb.append(", ").append(unit);
        sb.append(", ").append(postalCode).append(" ").append(city.name);
        sb.append(", ").append(region.name != null ? region.name : region.code);
        sb.append(", ").append(country.name);
        return sb.toString();
    }

    public String toMultiLine()
    {
        StringBuilder sb = new StringBuilder();
        sb.append(street.name).append(" ").append(street.type.abbreviation).append(" ").append(houseNumber);
        if (unit != null && !unit.isBlank()) sb.append("\n").append(unit);
        sb.append("\n").append(postalCode).append(" ").append(city.name);
        sb.append("\n").append(region.name != null ? region.name : region.code);
        sb.append("\n").append(country.name);
        return sb.toString();
    }

    @Override
    public boolean equals(Object o)
    {
        if (this == o) return true;
        if (!(o instanceof Address)) return false;
        Address a = (Address) o;
        return street.equals(a.street)
            && houseNumber.equalsIgnoreCase(a.houseNumber)
            && Objects.equals(normalize(unit), normalize(a.unit))
            && city.equals(a.city)
            && region.equals(a.region)
            && postalCode.equalsIgnoreCase(a.postalCode)
            && country.equals(a.country);
    }

    private static String normalize(String s)
    {
        return s == null ? null : s.trim().toLowerCase(Locale.ROOT);
    }

    public String getLine1()
    {
        return houseNumber + " " + street.name + " " + street.type.abbreviation;
    }

    public String getLine2()
    {
        return unit;
    }
}
