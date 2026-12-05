package model;

import error.InvalidEmailException;
import java.util.Objects;
import java.util.regex.Pattern;

public record Email(String value) {
    private static final Pattern FORMAT = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    public Email {
        Objects.requireNonNull(value, "email");
        value = value.trim();
        if (!FORMAT.matcher(value).matches()) throw new InvalidEmailException(value);
    }
    @Override public String toString() { return value; }
}