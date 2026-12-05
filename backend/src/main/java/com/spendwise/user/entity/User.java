package com.spendwise.user.entity;

import java.util.Locale;
import java.util.Objects;

import com.spendwise.common.entity.AuditableEntity;
import com.spendwise.common.enums.UserStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.Check;

@Entity
@Table(
        name = "users",
        uniqueConstraints = @UniqueConstraint(name = "uk_users_email", columnNames = "email"))
@Check(constraints = "char_length(default_currency) = 3 AND default_currency = upper(default_currency) AND email = lower(email)")
public class User extends AuditableEntity {

    @Email
    @Size(max = 320)
    @Column(nullable = false, length = 320)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 60)
    @JsonIgnore
    private String passwordHash;

    @Size(max = 100)
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Size(max = 100)
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Pattern(regexp = "^[A-Z]{3}$")
    @Column(name = "default_currency", nullable = false, length = 3)
    private String defaultCurrency = "USD";

    @Size(max = 64)
    @Column(nullable = false, length = 64)
    private String timezone = "UTC";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private UserStatus status = UserStatus.ACTIVE;

    protected User() {
    }

    public User(String email, String firstName, String lastName) {
        this.email = normalizeEmail(email);
        this.firstName = Objects.requireNonNull(firstName, "firstName");
        this.lastName = Objects.requireNonNull(lastName, "lastName");
    }

    public User(String email, String firstName, String lastName, String passwordHash) {
        this(email, firstName, lastName);
        this.passwordHash = Objects.requireNonNull(passwordHash, "passwordHash");
    }

    public String getEmail() {
        return email;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFullName() {
        return (firstName + " " + lastName).trim();
    }

    public String getDefaultCurrency() {
        return defaultCurrency;
    }

    public String getTimezone() {
        return timezone;
    }

    public UserStatus getStatus() {
        return status;
    }

    public void setFirstName(String firstName) {
        this.firstName = Objects.requireNonNull(firstName, "firstName");
    }

    public void setLastName(String lastName) {
        this.lastName = Objects.requireNonNull(lastName, "lastName");
    }

    public void setDefaultCurrency(String defaultCurrency) {
        this.defaultCurrency = Objects.requireNonNull(defaultCurrency, "defaultCurrency").toUpperCase(Locale.ROOT);
    }

    public void setTimezone(String timezone) {
        this.timezone = Objects.requireNonNull(timezone, "timezone");
    }

    public void setStatus(UserStatus status) {
        this.status = Objects.requireNonNull(status, "status");
    }

    public static String normalizeEmail(String email) {
        return Objects.requireNonNull(email, "email").trim().toLowerCase(Locale.ROOT);
    }
}
