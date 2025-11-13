package valueObjects;

public class Quantity
{
    public final int quantity;

    private Quantity(int quantity)
    {
        this.quantity = quantity;
    }

    public static Quantity fromRaw(String quantity) throws IllegalArgumentException
    {
        try
        {
            int quantityInt = Integer.parseInt(quantity);
            if (quantityInt <= 0) throw new IllegalArgumentException("Zero or negative quantity is invalid");
            return new Quantity(quantityInt);
        }
        catch (NumberFormatException e)
        {
            throw new IllegalArgumentException("Could not parse number of days from text");
        }
        
    }

    public static Quantity fromInt(int quantity) throws IllegalArgumentException
    {
        if (quantity <= 0) throw new IllegalArgumentException("Zero or quantity price is invalid");
        return new Quantity(quantity);
    }

    @Override
    public boolean equals(Object o)
    {
        if (this == o) return true;
        if (!(o instanceof Quantity)) return false;
        Quantity other = (Quantity) o;
        if (this.quantity == other.quantity) 
            return true;
        else
            return false;
    }
}
