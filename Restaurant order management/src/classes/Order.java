package classes;

import java.util.Objects;

import classes.Customer.CustomerStatus;
import classes.Customer.CustomerType;
import valueObjects.*;

public class Order
{
    public enum OrderStatus
    {
        ACTIVE,
        CANCELLED,
        COMPLETED,
        EXPIRED,
        SUSPENDED,
    }

    public final String id;
    public Customer customer;
    public Price price;
    public Quantity quantity;
    public OrderStatus status;
    public Days days;

    public Order(String id, Customer customer, Price price, Quantity quantity, OrderStatus status) 
    {
        Objects.requireNonNull(id, "Id must not be null");
        id.trim();
        if (id == "") throw new IllegalArgumentException("Id must not be empty");
        Objects.requireNonNull(customer, "Customer must not be null");
        Objects.requireNonNull(price, "Price must not be null");
        Objects.requireNonNull(quantity, "Quantity must not be null");
        Objects.requireNonNull(status, "Status must not be null");

        this.id = id;
        this.customer = customer;
        this.price = price;
        this.quantity = quantity;
        this.status = status;
        this.days = Days.fromInt(0);
    }

    public double Price() { return price.price; }
    public int Quantity() { return quantity.quantity; }
    public int Days() { return days.amount(); }

    public enum ProcessFlagOptions
    {
        NONE,
        EMAIL,
        PDF,
        EMAIL_AND_PDF,
    }

    public String proc(ProcessFlagOptions flagOptions) {
        String result = "";

        if (status == OrderStatus.ACTIVE) {
            double total = calc();

            if (customer.type == CustomerType.GOLD) {
                if (total > 100) {
                    if (days.amount() > 30) {
                        total = total * 0.85;
                    } else {
                        total = total * 0.9;
                    }
                } else if (total > 50) {
                    total = total * 0.95;
                }
            } else if (customer.type == CustomerType.SILVER) {
                if (total > 100) {
                    total = total * 0.92;
                } else if (total > 75) {
                    total = total * 0.96;
                }
            }

            if (customer.country.equals(Country.SPAIN)) {
                total = total * 1.21;
            } else if (customer.country.equals(Country.FRANCE)) {
                total = total * 1.20;
            } else if (customer.country.equals(Country.GERMANY)) {
                total = total * 1.19;
            } else if (customer.country.equals(Country.UNITED_KINGDOM)) {
                total = total * 1.20;
            } else {
                total = total * 1.15;
            }

            if (total < 25) {
                total = total + 5.99;
            }

            result = "Order #" + System.currentTimeMillis() + "\n";
            result = result + "Customer: " + customer.Name() + "\n";
            result = result + "Email: " + customer.Email() + "\n";
            result = result + "Phone: " + customer.PhoneNumber() + "\n";
            result = result + "Items: " + quantity.quantity + " x " + price.currency.symbol + price.price + "\n";
            result = result + "Total: " + price.currency.symbol + String.format("%.2f", total) + " (" + price.currency.code + ")\n";
            result = result + "Total EUR: " + Currency.EUR.symbol + String.format("%.2f", price.currency.convertToEuro(total)) + "\n";

            /*
             *  En esta parte no entiendo que se supone que debe hacer, ya que si solo flag estaba en true y el resto en false el sistema no hacia nada
             *  y si flag estaba en true y el resto en false tampoco, por lo que flag solo indica si notificamos algo o no? Pero entonces no entiendo
             *  poque se llama a la funcion con por ejemplo (false, true, false) ya que si flag esta a false da igual que email este a true.
             * 
             *  No se si lo de flag tenia que afectar a lo de saving to database o como pero como no estamos en c++ y
             *  no puedo hacer una mascara de enteros con enums y operadores de bit para hacer mas facil las 3 opciones de flag/notificacion
             *  (flag, email y pdf) voy a asumir que flag quiere decir que notificamos algo y ya ahi eliges si email, pdf, o las 2, por eso
             *  en el enum he puesto:
             * 
             *  none (false, no importa, no importa), 
             *  email (true, true, false),
             *  pdf (true, false, false),
             *  email_and_pdf (true, true, true)
             * 
             *  Y en los casos en los que se llamaba a esta funcion con (false, lo que sea, lo que sea) he puesto none aunque hubiera true en alguno de los campos.
             */

            if (flagOptions != ProcessFlagOptions.NONE) {
                if (flagOptions == ProcessFlagOptions.EMAIL || flagOptions == ProcessFlagOptions.EMAIL_AND_PDF) {
                    System.out.println("Sending email to " + customer.Email());
                }
                if (flagOptions == ProcessFlagOptions.PDF || flagOptions == ProcessFlagOptions.EMAIL_AND_PDF) {
                    System.out.println("Generating PDF invoice");
                }
            }

            System.out.println("Saving to database...");
        } 
        else 
        {
            result = "Error: Order not active";
        }

        return result;
    }

    public double calc() {
        return price.price * quantity.quantity;
    }

    public void upd() {
        if (days.add(1) > 365) {
            status = OrderStatus.EXPIRED;
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Order Demo ===\n");

        Customer johnDoe = new Customer
        (
            Name.fromRaw("John Doe"), 
            Email.fromRaw("john@email.com"),
            Phone.fromRaw("+34 678 617 631"),
            Address.of(
                Street.fromRaw("Baker", StreetType.STREET),
                "33",
                "50007",
                City.fromName(Region.fromRaw(Country.SPAIN, "Aragon"), "Zaragoza")
            ),
            CustomerType.NORMAL,
            CustomerStatus.STANDARD
        );

        Order o1 = new Order(
            "Order 1",
            johnDoe,
            Price.fromCountry(15.0, Country.SPAIN),
            Quantity.fromInt(2),
            OrderStatus.ACTIVE
        );

        System.out.println("Normal Order:");
        System.out.println(o1.proc(ProcessFlagOptions.EMAIL));
        System.out.println();

        Customer janeSmith = new Customer
        (
            Name.fromRaw("Jane Smith"), 
            Email.fromRaw("jane@email.com"),
            Phone.fromRaw(  "+34 675 934 780"),
            Address.of(
                Street.fromRaw("Baker", StreetType.STREET),
                "22",
                "50008",
                City.fromName(Region.fromRaw(Country.SPAIN, "Madrid"), "Madrid")
            ),
            CustomerType.GOLD,
            CustomerStatus.PREMIUM
        );

        Order o2 = new Order(
            "Order 2",
            janeSmith,
            Price.fromCountry(60.0, Country.SPAIN),
            Quantity.fromInt(2),
            OrderStatus.ACTIVE
        );

        o2.days.set(35);
        System.out.println("Gold Order (Old Customer):");
        System.out.println(o2.proc(ProcessFlagOptions.PDF));
    }
}