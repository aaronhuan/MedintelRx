/*
 * UserProfile.java - Model or Object representation of a DB table
 * Represents a user profile that owns medication intake history and related state 
 * A general "Account User" of the application
 */
package com.aaronhuang.medintel.domain.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.ZoneId;
import java.util.UUID;
import java.util.Locale;
import java.util.Objects;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

/**
 * Represents a user profile that owns medication intake history and related state.
 *
 * <p>Stores identity credentials plus a preferred time zone for converting local timestamps to UTC instants.</p>
 */
@Getter //Lombok annotation to auto-generate getter methods for all fields
@Setter //Lombok annotation to auto-generate setter methods for all fields
@Entity
@Table(name = "user_profile", uniqueConstraints = @UniqueConstraint(columnNames = "email"))
public class UserProfile {
    /**
     * Primary key for the user profile.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID) //generate unique IDs automatically
    private UUID id;

    /**
     * Email address for the user, stored in lowercase.
     */
    @NotBlank
    @Email
    @Column(nullable = false) // enforce non-null as this is main identifier for the user
    private String email;

    /**
     * Password for the user (should be hashed before persistence).
     */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) // prevent password from being serialized in API responses
    @NotBlank
    @Column(nullable = false)
    private String password;

    /**
     * IANA time zone ID for the user (e.g., "America/New_York").
     */
    @JsonAlias("timezone")
    @NotNull
    @Column(nullable = false)
    private ZoneId timeZoneId;


    /**
     * UTC timestamp when this profile was created.
     */
    @CreationTimestamp
    @Column(updatable = false) // prevent updates to the creation timestamp
    private Instant createdAt;
    
    /**
     * UTC timestamp when this profile was last updated.
     */
    @UpdateTimestamp
    private Instant updatedAt;

    /**
     * Default constructor for JPA.
     */
    protected UserProfile(){} 

    /**
     * Creates a user profile with an explicit time zone.
     *
     * @param email the email address of the user
     * @param password the password for the user (should be hashed before persistence)
     * @param timeZoneId the IANA time zone ID for the user
     */
    public UserProfile(String email, String password, ZoneId timeZoneId) {
        this.email = requireNonBlank(email, "email").toLowerCase(Locale.ROOT); // so uniqueness ignores case
        // locale.ROOT makes lowercasing work the same on every machine, whatever its language settings.
        this.password = requireNonBlank(password, "password");
        this.timeZoneId = Objects.requireNonNull(timeZoneId, "timeZoneId is required");
    }

    private static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be blank");
        }
        return value;
    }
}
