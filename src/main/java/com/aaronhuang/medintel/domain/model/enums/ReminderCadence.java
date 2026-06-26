/*
 *ReminderCadence.java - Enum representation of frequency of medication reminders
 */
package com.aaronhuang.medintel.domain.model.enums;

/**
 * Cadence for medication reminders.
 * 
 * Defines how often a medication reminder should occur. This can be used to schedule notifications for taking medications at regular intervals.
 */
public enum ReminderCadence {
    DAILY,
    EVERY_OTHER_DAY,
    WEEKLY,
    BIWEEKLY
}
