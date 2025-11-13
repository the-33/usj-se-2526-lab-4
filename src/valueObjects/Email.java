package valueObjects;

import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class Email
{
    public final String email;

    private static final String EMAIL_REGEX = "(?=^.{4,40}$)[A-Za-z0-9._%-]+@[A-Za-z0-9.-]+\\.[a-zA-Z]{2,4}$";
    private static Pattern pattern = Pattern.compile(EMAIL_REGEX);

    private Email(String email)
    {
        this.email = email;
    }

    public static Email fromRaw(String email) throws IllegalArgumentException
    {
        email.trim().toLowerCase();

        Matcher matcher = pattern.matcher(email);
        if (matcher.matches())
            return new Email(email);
        else
            throw new IllegalArgumentException("Email not valid");
    }

    @Override
    public boolean equals (Object o)
    {
        if (this == o) return true;
        if (!(o instanceof Email)) return false;
        Email other = (Email) o;

        return this.email.equals(other.email);
    }
}
