package classes;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import classes.Customer.CustomerType;
import classes.Order.OrderStatus;
import valueObjects.*;
import utils.Utils;

public class Manager
{
    public enum ShippingType
    {
        REGULAR,
        EXPRESS,
    }

    public enum ShippingPresentation
    {
        DEFAULT,
        GIFT_WRAP,
    }

    public enum InsuranceType
    {
        NO_INSURANCE,
        INSURANCE,
    }

    private List<Order> orders = new ArrayList<>();
    private double revenue = 0;
    private Currency revCurrency;
    private int nextOrderId = 0;

    public Manager(Currency revCurrency)
    {
        Objects.requireNonNull(revCurrency, "Revenue currency must not be null");
        this.revCurrency = revCurrency;
    }

    public void createOrder (
            Customer customer, Price price, 
            Quantity quantity, ShippingType shippingType,
            ShippingPresentation presentation, InsuranceType insuranceType) throws Exception
    {
        final String orderId = "ORD#" + nextOrderId;

        if (Utils.findOrder(orders, o -> o.id.equals(orderId)) != null) throw new Exception("There is already an order with this id");

        Order order = new Order(orderId, customer, price, quantity, OrderStatus.ACTIVE);
        nextOrderId++;

        double discount = calculateDiscount(order);

        double finalPrice = order.Price() - discount;

        switch (shippingType) {
            case  EXPRESS:
                finalPrice = finalPrice + 9.99;
                break;
            default:
                break;
        }

        switch (presentation) {
            case  GIFT_WRAP:
                finalPrice = finalPrice + 2.99;
                break;
            default:
                break;
        }

        switch (insuranceType) {
            case  INSURANCE:
                finalPrice = finalPrice + 4.99;
                break;
            default:
                break;
        }

        order.price = Price.fromCountry(finalPrice, order.customer.country);

        orders.add(order);
        double total = order.calc();

        revenue += order.price.currency.convertTo(total, revCurrency);
    }

    public String formatPrice(Order order) {
        double total = order.calc();

        if (order.customer.type == CustomerType.GOLD && total > 100) {
            total = total * 0.9;
        } else if (order.customer.type == CustomerType.SILVER && total > 100) {
            total = total * 0.92;
        }

        return order.price.currency.symbol + String.format("%.2f", total) + " (" + order.price.currency.code + ")";
    }

    public double getTotalWithTax(Order order) {
        double sub = order.calc();

        if (order.customer.country.equals(Country.SPAIN)) {
            sub = sub * 1.21;
        } else if (order.customer.country.equals(Country.FRANCE)) {
            sub = sub * 1.20;
        } else if (order.customer.country.equals(Country.GERMANY)) {
            sub = sub * 1.19;
        } else {
            sub = sub * 1.15;
        }

        return sub;
    }

    public double calculateDiscount(Order order) {
        double total = order.calc();
        double discount = 0;

        if (order.customer.type == CustomerType.GOLD && total > 100) {
            discount = total * 0.1;
        } else if (order.customer.type == CustomerType.SILVER && total > 100) {
            discount = total * 0.08;
        }

        return discount;
    }

    public void save(Order order, boolean email, boolean pdf, boolean backup) throws Exception
    {
        Objects.requireNonNull(order, "Order must not be null");
        if (order.status != OrderStatus.ACTIVE) throw new Exception("Order must be active");

        double total = getTotalWithTax(order);

        System.out.println("INSERT INTO orders VALUES ('" + order.customer.Name() + "', " + total + ")");

        if (email) {
            System.out.println("EMAIL: Order confirmed for " + order.customer.Name());
            System.out.println("To: " + order.customer.Email());
            System.out.println("Total: $" + total);
        }

        if (pdf) {
            System.out.println("PDF: Generating invoice...");
            System.out.println("Customer: " + order.customer.Name());
            System.out.println("Amount: $" + total);
        }

        if (backup) {
            System.out.println("BACKUP: Saving to backup server...");
        }

        revenue += order.price.currency.convertTo(total, revCurrency);
    }

    public enum ReportType
    {
        REVENUE,
        CUSTOMERS,
        REVENUE_DETAILED,
        CUSTOMERS_DETAILED,
    }

    public String generateReport(ReportType type, boolean includeInactive) 
    {
        String report = "";

        switch(type)
        {
            case REVENUE:
                report = "Total Revenue: " + revCurrency.symbol + revenue + "(" + revCurrency.code + ")";
                break;
            case CUSTOMERS:
                int gold = 0, silver = 0, normal = 0;
                for (Order o : orders) {
                    if (o.customer.type == CustomerType.GOLD)
                        gold++;
                    else if (o.customer.type == CustomerType.SILVER)
                        silver++;
                    else
                        normal++;
                }
                report = "Gold: " + gold + ", Silver: " + silver + ", Normal: " + normal;
                break;
            case REVENUE_DETAILED:
                for (Order o : orders) {
                    if (o.status == OrderStatus.ACTIVE || includeInactive) {
                        report = report + "Order: " + o.customer.Name() + revCurrency.symbol + getTotalWithTax(o) + "(" + revCurrency.code + ")\n";
                    }
                }
                break;
            case CUSTOMERS_DETAILED:
                for (Order o : orders) {
                    if (o.customer.type == CustomerType.GOLD) {
                        report = report + "GOLD: " + o.customer.Name() + "\n";
                    } else if (o.customer.type == CustomerType.SILVER) {
                        report = report + "SILVER: " + o.customer.Name() + "\n";
                    } else {
                        report = report + "NORMAL: " + o.customer.Name() + "\n";
                    }
                }
                break;
            default:
                break;
        }

        return report;
    }

    public void stats(boolean print, boolean save, boolean email) 
    {
        double avg = 0;
        double max = 0;
        double min = 999999;

        for (Order o : orders) {
            double total = o.calc();
            avg = avg + total;
            if (total > max)
                max = total;
            if (total < min)
                min = total;
        }

        if (orders.size() > 0) {
            avg = avg / orders.size();
        }

        if (print) {
            System.out.println("=== STATISTICS ===");
            System.out.println("Average: $" + avg);
            System.out.println("Max: $" + max);
            System.out.println("Min: $" + min);
            System.out.println("Total Orders: " + orders.size());
        }

        if (save) {
            System.out.println("Saving statistics to file...");
        }

        if (email) {
            System.out.println("Emailing statistics to admin@company.com");
        }
    }

    public enum ProcessAction
    {
        PROCESS_ORDER,
        PROCESS_URGENT_ORDER,
        REVIEW_ORDER,
    }

    public boolean validateAndProcess(Order order, ProcessAction action) throws Exception
    {
        Objects.requireNonNull(order, "Order must not be null");
        if (Utils.findOrder(orders, o -> o.id.equals(order.id)) != null) throw new Exception("There is already an order with this id");

        double total = order.calc();

        switch (action) {
            case PROCESS_ORDER:

                orders.add(order);
                revenue += order.price.currency.convertTo(total, revCurrency);
                System.out.println("Order processed normally");
                return true;

            case PROCESS_URGENT_ORDER:

                orders.add(0, order);
                revenue += order.price.currency.convertTo(total * 1.5, revCurrency);
                System.out.println("URGENT order processed");
                return true;

            case REVIEW_ORDER:

                System.out.println("Order sent for review");
                if (order.Price() * order.Quantity() > 500) {
                    System.out.println("High value - needs approval");
                    return false;
                }
                orders.add(order);
                revenue += order.price.currency.convertTo(total, revCurrency);
                return true;

            default:
                return false;
        }
    }
}