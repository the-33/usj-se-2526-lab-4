package valueObjects;

public class Price
{
    public final double price;
    public final Currency currency;

    private Price(double price, Currency currency)
    {
        this.price = price;
        this.currency = currency;
    }

    public static Price fromRaw(String raw) {
        if (raw == null || raw.isBlank())
            throw new IllegalArgumentException("Price string is empty");

        String s = raw.trim();

        Currency currency = null;

        for (Currency c : Currency.values()) {
            String sym = c.symbol;
            if (sym != null && !sym.isBlank()) {
                if (s.startsWith(sym)) {
                    currency = Currency.fromSymbol(sym);
                    s = s.substring(sym.length()).trim();
                    break;
                }
                if (s.endsWith(sym)) {
                    currency = Currency.fromSymbol(sym);
                    s = s.substring(0, s.length() - sym.length()).trim();
                    break;
                }
            }
        }

        if (currency == null) {
            for (Currency c : Currency.values()) {
                String code = c.code;
                if (s.toUpperCase().startsWith(code)) {
                    currency = c;
                    s = s.substring(code.length()).trim();
                    break;
                }
                if (s.toUpperCase().endsWith(code)) {
                    currency = c;
                    s = s.substring(0, s.length() - code.length()).trim();
                    break;
                }
            }
        }

        if (currency == null)
            throw new IllegalArgumentException("Unable to detect currency in: " + raw);

        String normalized = s.replaceAll("[.,](?=\\d{3}(\\D|$))", "");

        if (normalized.contains(",")) {
            normalized = normalized.replace(",", ".");
        }

        double value;
        try {
            value = Double.parseDouble(normalized);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid price format: " + raw);
        }

        if (value <= 0)
            throw new IllegalArgumentException("Zero or negative price is invalid");

        return new Price(value, currency);
    }

    public static Price fromCountry(double price, Country country)
    {
        if (price <= 0) throw new IllegalArgumentException("Zero or negative price is invalid");
        Currency currency;

        currency = Currency.fromCountry(country.code);
        if (currency == null) throw new IllegalArgumentException("The selected country does not have a supported currency");

        return new Price(price, currency);
    }

    public static Price of(double price, Currency currency)
    {
        if (price <= 0) throw new IllegalArgumentException("Zero or negative price is invalid");
        
        return new Price(price, currency);
    }

    public Price to(Currency currency)
    {
        double inNewCurrency = currency.convertTo(this.price, currency);
        return new Price(inNewCurrency, currency);
    }
}
