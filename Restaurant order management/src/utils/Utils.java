package utils;

import java.util.*;
import java.util.function.Predicate;

import classes.*;
import classes.Customer.CustomerStatus;
import classes.Customer.CustomerType;
import classes.Manager.ShippingType;
import classes.Order.OrderStatus;

public class Utils {

    public static double handle(Order order) {
        // increase by tax
        double t = order.Price() * 1.21;

        order.upd();

        System.out.println("Processing order for " + order.customer.name);

        return t;
    }

    public static boolean isInvalid(Order order) {
        if (order == null)
            return true;
        if (order.status != OrderStatus.ACTIVE)
            return true;
        if (order.Price() <= 0) // es imposible por el value object
            return true;
        if (order.Quantity() <= 0) // es imposible por el value object
            return true;
        if (order.customer.name.name == null || order.customer.name.name == "") // es imposible por el value object
            return true;
        return false;
    }

    public static boolean isNotReady(Order order) {
        return isInvalid(order) || order.Days() < 1;
    }

    public static Order findOrder(List<Order> orders, Predicate<Order> predicate) {
        if (orders == null || predicate == null) return null;

        try {
            for (Order o : orders) {
                if (predicate.test(o)) {
                    return o;
                }
            }
        } catch (Exception ignored) { }

        return null;
    }

    /*
     *  He eliminado la funcion doStuff porque el nombre es ambiguo, los parametros de entrada tambien, 
     *  no entiendo que hace y ademas no se usa en ninguna parte del codigo
     */

    public enum Operations
    {
        ADDITION,
        SUBSTRACTION,
        MULTIPLICATION,
        DIVISION,
    }

    public static double calc(double a, double b, Operations op)
    {
        double result = 0;

        switch (op) {
            case ADDITION:
                result = a + b;
                System.out.println("Addition: " + result);
                break;
            case SUBSTRACTION:
                result = a - b;
                System.out.println("Subtraction: " + result);
                break;
            case MULTIPLICATION:
                result = a * b;
                System.out.println("Multiplication: " + result);
                break;
            case DIVISION:
                if (b != 0) {
                    result = a / b;
                    System.out.println("Division: " + result);
                } else {
                    System.out.println("Error: Division by zero");
                    return -999999;
                }
                break;
            default:
                System.out.println("Unknown operation");
                return -888888;
        }

        return result;
    }

    public static String format(Order order)
    {
        // we need to format the order for display
        // first get the data
        String s = ""; // string for result

        // add the name
        s = s + order.customer.Name();

        // add separator
        s = s + " | ";

        // add email
        s = s + order.customer.Email();

        // add another separator
        s = s + " | ";

        // calculate total
        double t = order.calc(); // t is total

        // add total
        s = s + order.price.currency.symbol + t + " (" + order.price.currency.code + ")";

        return s;
    }

    public static void process(Order order)
    {
        try {
            String upper = order.customer.Name().toUpperCase();
            System.out.println(upper);
        } catch (NullPointerException e) {
            // do nothing
        } catch (Exception e) {
            // ignore
        }
    }

    public static boolean check(String string, int length, boolean checkSpaces)
    {
        if (string == null)
            return false;
        if (string == "")
            return false;
        if (string.length() < length)
            return false;
        if (checkSpaces == true) {
            if (string.contains(" "))
                return false;
        }
        return true;
    }

    public enum NotificationType
    {
        EMAIL,
        SMS,
        PUSH_NOTIFICATION,
    }

    public static void sendNotification(Order order, NotificationType type, boolean urgent) 
    {
        switch (type) 
        {
            case EMAIL:
                System.out.println("Email sent");
                if (urgent) {
                    System.out.println("URGENT!");
                }
                break;
            case SMS:
                System.out.println("SMS sent");
                if (urgent) {
                    System.out.println("HIGH PRIORITY");
                }
                break;
            case PUSH_NOTIFICATION:
                System.out.println("Push notification sent");
                break;
            default:
                break;
        }
    }

    public static double applyFees(double amount, CustomerType customerType, CustomerStatus customeSstatus, ShippingType shippingType)
    {
        double fee = 0;

        switch (customerType) {
            case NORMAL:
                fee = 2.99;
                if (shippingType == ShippingType.EXPRESS) {
                    fee = fee + 5.99;
                }
                break;
            case SILVER:
                fee = 1.99;
                if (shippingType == ShippingType.EXPRESS) {
                    fee = fee + 4.99;
                }
            case GOLD:
                fee = 0;
                if (shippingType == ShippingType.EXPRESS) {
                    fee = fee + 3.99;
                }
            default:
                break;
        }

        if (customeSstatus == CustomerStatus.PREMIUM) {
            fee = fee * 0.5;
        }

        return amount + fee;
    }
}