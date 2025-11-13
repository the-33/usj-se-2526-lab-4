package tests;

import classes.*;
import classes.Customer.*;
import classes.Manager.*;
import classes.Order.*;
import utils.Utils;
import utils.Utils.Operations;
import valueObjects.*;

public class Demo 
{
    public static void main(String[] args)
    {
        System.out.println("=== RESTAURANT ORDER SYSTEM DEMO ===\n");

        // Create and process a normal order
        Customer johnSmith = new Customer
        (
            Name.fromRaw("John Smith"), 
            Email.fromRaw("john@email.com"),
            Phone.fromRaw("+34 678 617 631"),
            Address.of(
            Street.fromRaw("Baker", StreetType.STREET),
            "33",
            "50007",
            City.fromName(Region.fromRaw(Country.SPAIN, "Aragon"), "Zaragoza")
            ),
            CustomerType.NORMAL,
            CustomerStatus.PREMIUM
        );

        Order order1 = new Order(
            "Order 1",
            johnSmith,
            Price.fromCountry(25.0, Country.SPAIN),
            Quantity.fromInt(2),
            OrderStatus.ACTIVE
        );

        System.out.println(order1.proc(ProcessFlagOptions.EMAIL));

        // Gold customer order with discount
        Customer maryVIP = new Customer
        (
            Name.fromRaw("Mary VIP"), 
            Email.fromRaw("mary@email.com"),
            Phone.fromRaw("+34 678 617 631"),
            Address.of(
                Street.fromRaw("Baker", StreetType.STREET),
                "33",
                "50007",
                City.fromName(Region.fromRaw(Country.SPAIN, "Aragon"), "Zaragoza")
            ),
            CustomerType.GOLD,
            CustomerStatus.PREMIUM
        );

        Order order2 = new Order(
            "Order 2",
            maryVIP,
            Price.fromCountry(60.0, Country.SPAIN),
            Quantity.fromInt(2),
            OrderStatus.ACTIVE
        );

        /*
        * Aqui no tengo claro si tengo que poner que los dias sean dias del order o del customer, porque en el metodo de añadir un dia de order
        * pone que si pasa mas de un año el pedido expire pero ahora aqui pone old customer en referencia a los dias, y en el main de order tambien pone algo similar,
        * voy a dejarlo asi porque no entiendo exactamente el scope de esa variable, siendo days una propiedad de order no de customer.
        */

        order2.days.set(35); // Old customer
        System.out.println(order2.proc(ProcessFlagOptions.NONE));

        // Use Manager to handle orders
        Manager manager = new Manager(Currency.RON);

        try
        {
            manager.createOrder(
                johnSmith, 
                Price.fromCountry(30.0, johnSmith.country), 
                Quantity.fromInt(2), 
                ShippingType.REGULAR, 
                ShippingPresentation.DEFAULT, 
                InsuranceType.NO_INSURANCE
            );

            manager.createOrder(
                maryVIP, 
                Price.fromCountry(150.0, maryVIP.country), 
                Quantity.fromInt(3), 
                ShippingType.EXPRESS, 
                ShippingPresentation.GIFT_WRAP, 
                InsuranceType.NO_INSURANCE
            );
        }
        catch (Exception e) { e.notify(); }

        

        // Generate statistics and reports
        manager.stats(true, false, false);
        System.out.println(manager.generateReport(ReportType.CUSTOMERS, false));

        Customer test = new Customer
        (
            Name.fromRaw("Test customer"), 
            Email.fromRaw("test@email.com"),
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

        Order order3 = new Order(
            "Order 3",
            test,
            Price.fromCountry(100.0, Country.SPAIN),
            Quantity.fromInt(2),
            OrderStatus.ACTIVE
        );

        try
        {
            // Validate and process order
            manager.validateAndProcess(order3, ProcessAction.PROCESS_ORDER);
        }
        catch (Exception e) { e.notify(); }
        

        // Use some utilities
        Utils.handle(order3);
        Utils.format(order3);
        Utils.calc(100, 21, Operations.MULTIPLICATION);
        Utils.applyFees(100, CustomerType.NORMAL, CustomerStatus.STANDARD, ShippingType.EXPRESS);

        System.out.println("\n=== END OF DEMO ===");
    }
}