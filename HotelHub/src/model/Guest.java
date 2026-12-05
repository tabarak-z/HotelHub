package model;

import java.util.Objects;
import java.util.Optional;

public final class Guest {
    private final String name;
    private final Email email;
    private final Optional<String> phoneNumber;
    private final MembershipLevel membershipLevel;

    public Guest(String name, Email email, String phoneNumber, MembershipLevel membershipLevel) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Guest name is required");
        this.name = name.trim();
        this.email = Objects.requireNonNull(email);
        this.phoneNumber = Optional.ofNullable(phoneNumber).map(String::trim).filter(value -> !value.isEmpty());
        this.membershipLevel = Objects.requireNonNull(membershipLevel);
    }
    public String name() { return name; }
    public Email email() { return email; }
    public Optional<String> phoneNumber() { return phoneNumber; }
    public MembershipLevel membershipLevel() { return membershipLevel; }
}