package valueObjects;

public class Name
{
    public final String name;

    private Name(String name)
    {
        this.name = name;
    }

    public static Name fromRaw(String name) throws IllegalArgumentException
    {
        if (name.isEmpty() && name != null) throw new IllegalArgumentException("Name not valid");

        name.toLowerCase();
        String firstLetter = name.substring(0, 1).toUpperCase();
        String rest = name.substring(1);
        name = firstLetter + rest;
        return new Name(name);
    }

    @Override
    public boolean equals(Object o)
    {
        if (this == o) return true;
        if (!(o instanceof Name)) return false;
        Name other = (Name) o;

        return this.name.equals(other.name);
    }
}
