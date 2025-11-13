package valueObjects;

public class Days
{
    private int days;

    private Days(int days)
    {
        this.days = days;
    }

    public static Days fromRaw(String days) throws IllegalArgumentException
    {
        try
        {
            int daysInt = Integer.parseInt(days);
            if (daysInt < 0) throw new IllegalArgumentException("Negative days are not valid");
            return new Days(daysInt);
        }
        catch (NumberFormatException e)
        {
            throw new IllegalArgumentException("Could not parse number of days from text");
        }
        
    }

    public static Days fromInt(int days) throws IllegalArgumentException
    {
        if (days < 0) throw new IllegalArgumentException("Negative days are not valid");
        return new Days(days);
    }

    public int amount() { return days; }

    public int add(int days)
    {
        this.days += days;
        return this.days;
    }

    public int set(int days)
    {
        this.days = days;
        return this.days;
    }

    @Override
    public boolean equals(Object o)
    {
        if (this == o) return true;
        if (!(o instanceof Days)) return false;
        Days other = (Days) o;
        if (this.days == other.days) 
            return true;
        else
            return false;
    }
}
