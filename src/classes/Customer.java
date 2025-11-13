package classes;

import java.util.Objects;

import valueObjects.*;

public class Customer
{
    public enum CustomerType
    {
        NORMAL,
        SILVER,
        GOLD,
    }

    public enum CustomerStatus
    {
        STANDARD,
        PREMIUM,
    }

    public Name name;
    public Email email;
    public Phone phoneNumber;
    public Address address;
    public Country country;
    public Region region;
    public City city;
    public CustomerType type;
    public CustomerStatus status;

    public Customer(Name name, Email email, Phone phoneNumber, Address address, CustomerType type, CustomerStatus status)
    {
        Objects.requireNonNull(name, "Name must not be null");
        Objects.requireNonNull(email, "Email must not be null");
        Objects.requireNonNull(phoneNumber, "Phone number must not be null");
        Objects.requireNonNull(address, "Adress must not be null");
        Objects.requireNonNull(type, "Type must not be null");
        Objects.requireNonNull(status, "Status must not be null");

        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.address = address;
        this.type = type;
        this.status = status;

        country = address.country;
        region = address.region;
        city = address.city;
    }

    public String Name() { return name.name; }
    public String Email() { return email.email; }
    public String PhoneNumber() { return phoneNumber.getE164(); }
    public String Adress() { return address.toSingleLine(); }
    public String Country() { return country.name; }
    public String Region() { return region.name; }
    public String City() { return city.name; }
}
