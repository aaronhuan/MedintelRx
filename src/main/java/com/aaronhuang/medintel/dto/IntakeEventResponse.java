package com.aaronhuang.medintel.dto;

import java.time.Instant;
import java.util.UUID;

import com.aaronhuang.medintel.domain.model.IntakeEvent;

/**
 * What the server may SEND when returning a recorded intake.
 * Leaves out the user and includes only enough to show which medication was taken.
 *
 * @param id the intake event id
 * @param userMedicationId the user medication that was taken
 * @param medicationName the name of the drug
 * @param intakeTime when it was taken (UTC)
 * @param dosage the dosage taken, if recorded
 */
public record IntakeEventResponse(
    UUID id,
    UUID userMedicationId,
    String medicationName,
    Instant intakeTime,
    String dosage
) {
    /**
     * Builds a response from the saved entity.
     */
    public static IntakeEventResponse from(IntakeEvent intakeEvent) {
        return new IntakeEventResponse(
            intakeEvent.getId(),
            intakeEvent.getUserMedication().getId(),
            intakeEvent.getUserMedication().getMedication().getNormalizedName(),
            intakeEvent.getIntakeTime(),
            intakeEvent.getDosage()
        );
    }
}
