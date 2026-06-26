/*
 * UserMedicationReminder.java - Model or Object representation of a DB table
 * Represents a reminder schedule for a user's medication.
 * (not currently used in the application but designed for future features)
 */
package com.aaronhuang.medintel.domain.model;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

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

    private String timeZone;
    private LocalDate anchorDate;
    private boolean active;
    private boolean intaked;
    private Instant createdAt;

    /**
     * Constructs a new UserMedicationReminder with the specified medication, cadence, and time zone.
     * 
     * @param userMedication the medication this reminder is associated with
     * @param cadence the cadence for the reminder (e.g., daily, weekly)
     * @param timeZone the user's time zone for scheduling reminders
     * 
     */
    public UserMedicationReminder(UserMedication userMedication, ReminderCadence cadence, String timeZone) {
        this.userMedication = userMedication;
        this.cadence = cadence;
        this.timeZone = timeZone;
        this.active = true;
        this.intaked = false;
        this.createdAt = Instant.now();
        this.anchorDate = LocalDate.now();
    }
}