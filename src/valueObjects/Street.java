package valueObjects;

public class Street
{
    public final StreetType type;
    public final String name;

    private Street(StreetType type, String name)
    {
        this.type = type;
        this.name = name;
    }

    public static Street fromRaw(String name, StreetType type) throws IllegalArgumentException
    {
        name.trim();
        if (name == null || name.isEmpty()) throw new IllegalArgumentException("Street name not valid");

        else return new Street(type, name);
    }
}
