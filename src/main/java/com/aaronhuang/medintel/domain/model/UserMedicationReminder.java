/*
 * UserMedicationReminder.java - Model or Object representation of a DB table
 * Represents a reminder schedule for a user's medication.
 * (not currently used in the application but designed for future features)
 */

//TODO: Implement reminder feature, create it, schedule & send it, 
package com.aaronhuang.medintel.domain.model;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

import com.aaronhuang.medintel.domain.model.enums.ReminderCadence;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**
 * Reminder schedule for a user's medication.
 */
import lombok.*;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA requires a no-args constructor, this creates one with protected modifier to prevent unintended use
@Entity
public class UserMedicationReminder {

    /**
     * Primary key for the medication reminder.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * The medication this reminder is associated with.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_medication_id", nullable = false)
    private UserMedication userMedication;

    /**
     * Cadence for the reminder (e.g., daily, weekly).
     */
    @Enumerated(EnumType.STRING)
    private ReminderCadence cadence;

    /**
     * Days of the week when the reminder should occur (e.g., Monday, Wednesday, Friday).
     * This allows for flexible scheduling of reminders on specific days.
     */
    @ElementCollection
    @CollectionTable(name = "user_medication_reminder_days", joinColumns = @JoinColumn(name = "reminder_id"))
    @Column(name = "day_of_week")
    @Enumerated(EnumType.STRING)
    private Set<DayOfWeek> daysOfWeek = new HashSet<>();

    /**
     * Times of day when the reminder should occur (e.g., 8:00 AM, 8:00 PM).
     */
    @ElementCollection
    @CollectionTable(name = "user_medication_reminder_times", joinColumns = @JoinColumn(name = "reminder_id"))
    @Column(name = "time_of_day")
    private Set<LocalTime> times = new HashSet<>();

    /**
     * Anchor date for the reminder schedule. This is used to calculate the next occurrence of the reminder based on the cadence.
     */
    private LocalDate anchorDate;

    /**
     * Indicates whether the reminder is currently active.
     */
    private boolean active;

    /**
     * Indicates whether the medication has been taken for this reminder.
     */
    private boolean intaked;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    /**
     * Creates an active reminder that has not been taken yet.
     *
     * <p>The anchor date is set to today in the user's profile time zone.</p>
     *
     * @param userMedication the medication this reminder is for
     * @param cadence how often the reminder repeats (e.g., daily, weekly)
     */
    public UserMedicationReminder(UserMedication userMedication, ReminderCadence cadence) {
        this.userMedication = userMedication;
        this.cadence = cadence;
        this.active = true;
        this.intaked = false;
        this.anchorDate = LocalDate.now(userMedication.getUser().getTimeZoneId());
    }
}