/*
 * Medication.java - Model or Object representation of a DB table
 * Represents shared reference meddication information  
 */
package com.aaronhuang.medintel.domain.model;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Represents general medication information normalized by RxNorm, independent of any specific user.
 *
 * <p>Uses RxCUI as the canonical identifier for matching interaction rules.</p>
 */
@Getter
@Setter
@Entity
@Table(name = "medication")
public class Medication {
    
    /**
     * Primary key for this medication record.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id; 

    /**
     * RxNorm concept unique identifier.
     */
    @Column(nullable = false, unique = true)
    private String rxCui;

    /**
     * Normalized medication name for display and explanations.
     */
    private String normalizedName;

    /**
     * Normalized ingredient names (unique).
     */
    @ElementCollection
    @CollectionTable(name = "medication_ingredients", joinColumns = @JoinColumn(name = "medication_id"))
    @Column(name = "ingredient")
    private Set<String> ingredients = new HashSet<>();

    /**
     * Brand names (unique).
     */
    @ElementCollection
    @CollectionTable(name = "medication_brands", joinColumns = @JoinColumn(name = "medication_id"))
    @Column(name = "brand_name")
    private Set<String> brandNames = new HashSet<>();

    /**
     * UTC timestamp when the medication record was created.
     */
    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    /**
     * Default constructor for JPA.
     */
    protected Medication() {} //JPA default constructor

    /**
     * Creates a new medication record.
     *
     * @param rxCui RxNorm concept unique identifier
     * @param normalizedName normalized name for display
     */
    public Medication(String rxCui, String normalizedName) {
        this.rxCui = rxCui;
        this.normalizedName = normalizedName;
    }
}
