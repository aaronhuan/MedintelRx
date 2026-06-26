/*
 *Severity.java - Enum representation of severity levels for interaction findings
 */
package com.aaronhuang.medintel.domain.model.enums;

/**
 * Severity levels for interaction findings.
 * 
 * Defines the severity of a drug interaction or other medical finding. 
 * This can be used to prioritize alerts and guide clinical decision-making based on the level of risk associated with the interaction.
 */
public enum Severity {
    /** Major interaction risk. */
    MAJOR,
    /** Moderate interaction risk. */
    MODERATE,
    /** Minor interaction risk. */
    MINOR,
    /** Informational only. */
    INFO,
    /** FDA data not available for this check. */
    DATA_UNAVAILABLE,
    /** Interaction severity could not be determined. */
    UNKNOWN
}
