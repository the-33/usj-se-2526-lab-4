package tests;

import classes.*;
import classes.Customer.CustomerStatus;
import classes.Customer.CustomerType;
import classes.Manager.InsuranceType;
import classes.Manager.ReportType;
import classes.Manager.ShippingPresentation;
import classes.Manager.ShippingType;
import classes.Order.OrderStatus;
import classes.Order.ProcessFlagOptions;
import utils.Utils;
import utils.Utils.Operations;
import valueObjects.*;

public class TestRunner {

    private static int testsPassed = 0;
    private static int testsFailed = 0;

    public static void main(String[] args) {
        System.out.println("=== Running Tests ===\n");

        testOrderCreation();
        testOrderProcessing();
        testManagerOperations();
        testUtilsMethods();

        System.out.println("\n=== Test Results ===");
        System.out.println("Passed: " + testsPassed);
        System.out.println("Failed: " + testsFailed);
        System.out.println("Total: " + (testsPassed + testsFailed));
    }

    private static void testOrderCreation() 
    {
        System.out.println("Testing Order Creation...");

        Customer john = new Customer
        (
            Name.fromRaw("John"), 
            Email.fromRaw("john@email.com"),
            Phone.fromRaw("+34 641 241 470"),
            Address.of(
                Street.fromRaw("Baker", StreetType.STREET),
                "23",
                "3ºD",
                "50007",
                City.fromName(Region.fromRaw(Country.SPAIN, "Aragon"), "Zaragoza")
            ),
            CustomerType.NORMAL,
            CustomerStatus.STANDARD
        );

        Order o = new Order(
            "Order",
            john,
            Price.fromCountry(10.0, Country.SPAIN),
            Quantity.fromInt(2),
            OrderStatus.ACTIVE
        );

        assertEqual(o.customer.Name(), "John", "Order name");
        assertEqual(o.Price(), 10.0, "Order price");
        assertEqual(o.Quantity(), 2, "Order quantity");
        assertEqual(o.customer.country.code, "ES", "Order country");

        System.out.println();
    }

    private static void testOrderProcessing() 
    {
        System.out.println("Testing Order Processing...");

        Customer alice = new Customer
        (
            Name.fromRaw("Alice"), 
            Email.fromRaw("alice@email.com"),
            Phone.fromRaw("+34 951 035 026"),
            Address.of(
                Street.fromRaw("Baker", StreetType.STREET),
                "44",
                "50032",
                City.fromName(Region.fromRaw(Country.SPAIN, "Catalonia"), "El Prat de Llobregat")
            ),
            CustomerType.GOLD,
            CustomerStatus.PREMIUM
        );

        Order o1 = new Order(
            "Order 1",
            alice,
            Price.fromCountry(60.0, Country.SPAIN),
            Quantity.fromInt(2),
            OrderStatus.ACTIVE
        );

        String result1 = o1.proc(ProcessFlagOptions.NONE);
        assertNotNull(result1, "Gold order processing");
        assertContains(result1, "130", "Gold order with tax");

        Customer bob = new Customer
        (
            Name.fromRaw("Bob"), 
            Email.fromRaw("bob@email.com"),
            Phone.fromRaw("+33 04 99 24 35 13"),
            Address.of(
                Street.fromRaw("Baker", StreetType.STREET),
                "44",
                "69008",
                City.fromName(Region.fromRaw(Country.FRANCE, "Ile-de-France"), "París")
            ),
            CustomerType.NORMAL,
            CustomerStatus.STANDARD
        );

        Order o2 = new Order(
            "Order 2",
            bob,
            Price.fromCountry(10.0, Country.FRANCE),
            Quantity.fromInt(1),
            OrderStatus.ACTIVE
        );

        String result2 = o2.proc(ProcessFlagOptions.NONE);
        assertNotNull(result2, "Normal order processing");
        assertContains(result2, "17", "Normal order with shipping");

        Customer charlie = new Customer
        (
            Name.fromRaw("Charlie"), 
            Email.fromRaw("charlie@email.com"),
            Phone.fromRaw("+49 07347 96 87 82"),
            Address.of(
                Street.fromRaw("Baker", StreetType.STREET),
                "44",
                "50032",
                City.fromName(Region.fromRaw(Country.GERMANY, "Lower Saxony"), "Hannover")
            ),
            CustomerType.SILVER,
            CustomerStatus.PREMIUM
        );

        Order o3 = new Order(
            "Order 3",
            charlie,
            Price.fromCountry(80.0, Country.GERMANY),
            Quantity.fromInt(2),
            OrderStatus.ACTIVE
        );

        String result3 = o3.proc(ProcessFlagOptions.NONE);
        assertNotNull(result3, "Silver order processing");
        assertContains(result3, "175", "Silver order with discount and tax");

        System.out.println();
    }

    private static void testManagerOperations() {
        System.out.println("Testing Manager Operations...");

        Manager mgr = new Manager(Currency.USD);

        Customer david = new Customer
        (
            Name.fromRaw("David"), 
            Email.fromRaw("david@email.com"),
            Phone.fromRaw("+34 851 035 026"),
            Address.of(
                Street.fromRaw("Main", StreetType.STREET),
                "123",
                "28001",
                City.fromName(Region.fromRaw(Country.SPAIN, "Madrid"), "Madrid")
            ),
            CustomerType.SILVER,
            CustomerStatus.STANDARD
        );

        try
        {
            mgr.createOrder
            (
                david, 
                Price.fromCountry(50.0, Country.SPAIN), 
                Quantity.fromInt(2), 
                ShippingType.REGULAR, 
                ShippingPresentation.DEFAULT, 
                InsuranceType.NO_INSURANCE
            );
        }
        catch (Exception e) { e.notify(); }
        

        Customer test = new Customer
        (
            Name.fromRaw("Test"), 
            Email.fromRaw("test@email.com"),
            Phone.fromRaw("+49 07347 96 87 82"),
            Address.of(
                Street.fromRaw("Baker", StreetType.STREET),
                "44",
                "50032",
                City.fromName(Region.fromRaw(Country.SPAIN, "Aragon"), "Biescas")
            ),
            CustomerType.SILVER,
            CustomerStatus.PREMIUM
        );

        Order o = new Order(
            "Order",
            test,
            Price.fromCountry(50.0, Country.SPAIN),
            Quantity.fromInt(2),
            OrderStatus.ACTIVE
        );

        double total = mgr.getTotalWithTax(o);
        assertEqual(total, 121.0, "Manager tax calculation");

        double discount = mgr.calculateDiscount(o);
        assertEqual(discount, 0.0, "Manager discount calculation");

        String formatted = mgr.formatPrice(o);
        assertContains(formatted, o.price.currency.symbol + "100", "Manager price formatting");

        String report = mgr.generateReport(ReportType.REVENUE, false);
        assertContains(report, "Revenue", "Manager report generation");

        System.out.println();
    }

    private static void testUtilsMethods() 
    {
        System.out.println("Testing Utils Methods...");

        Customer emily = new Customer
        (
            Name.fromRaw("Emily"), 
            Email.fromRaw("emily@email.com"),
            Phone.fromRaw("+34 651 035 026"),
            Address.of(
                Street.fromRaw("Baker", StreetType.STREET),
                "44",
                "SW8 5AH",
                City.fromName(Region.fromRaw(Country.UNITED_KINGDOM, "England"), "Sheffield")
            ),
            CustomerType.NORMAL,
            CustomerStatus.STANDARD
        );

        Order o = new Order(
            "Order",
            emily,
            Price.fromCountry(20.0, Country.UNITED_KINGDOM),
            Quantity.fromInt(3),
            OrderStatus.ACTIVE
        );

        boolean invalid = Utils.isInvalid(o);
        assertEqual(invalid, false, "Valid order check");

        double handled = Utils.handle(o);
        assertEqual(handled, 24.2, "Utils handle calculation");

        Order nullOrder = Utils.findOrder(null, x -> x.customer.Name().equals("NonExistent"));
        assertNull(nullOrder, "Utils find non-existent order");

        double calc = Utils.calc(10, 5, Operations.ADDITION);
        assertEqual(calc, 15.0, "Utils calc addition");

        String formatted = Utils.format(o);
        assertContains(formatted, "Emily", "Utils format contains name");
        assertContains(formatted, "60", "Utils format contains total");

        boolean check = Utils.check("test", 3, false);
        assertEqual(check, true, "Utils check validation");

        double withFees = Utils.applyFees(100, CustomerType.NORMAL, CustomerStatus.STANDARD, ShippingType.EXPRESS);
        assertEqual(withFees, 108.98, "Utils fee calculation");

        System.out.println();
    }

    private static void assertEqual(Object actual, Object expected, String testName) {
        if (actual.equals(expected)) {
            System.out.println("✓ " + testName);
            testsPassed++;
        } else {
            System.out.println("✗ " + testName + " - Expected: " + expected + ", Got: " + actual);
            testsFailed++;
        }
    }

    private static void assertNotNull(Object obj, String testName) {
        if (obj != null) {
            System.out.println("✓ " + testName);
            testsPassed++;
        } else {
            System.out.println("✗ " + testName + " - Expected non-null value");
            testsFailed++;
        }
    }

    private static void assertNull(Object obj, String testName) {
        if (obj == null) {
            System.out.println("✓ " + testName);
            testsPassed++;
        } else {
            System.out.println("✗ " + testName + " - Expected null value");
            testsFailed++;
        }
    }

    private static void assertContains(String str, String substring, String testName) {
        if (str != null && str.contains(substring)) {
            System.out.println("✓ " + testName);
            testsPassed++;
        } else {
            System.out.println("✗ " + testName + " - String doesn't contain: " + substring);
            testsFailed++;
        }
    }
}