package com.aaronhuang.medintel.dto;

import java.time.Instant;
import java.util.UUID;

import com.aaronhuang.medintel.domain.model.UserMedication;

/**
 * What the server may SEND when returning a user's medication.
 * Leaves out the user, since medications are already looked up by user.
 *
 * @param id the user medication id
 * @param rxCui the RxNorm id of the drug
 * @param medicationName the name of the drug
 * @param dosage the default dosage (e.g., "10mg")
 * @param frequency free-text schedule (e.g., "every 8 hours")
 * @param startDate when the user started the medication (UTC)
 * @param endDate when the user stopped the medication (UTC)
 * @param notes optional notes from the user
 * @param asNeeded whether it is taken only as needed
 * @param active whether the user is currently taking it
 */
public record UserMedicationResponse(
    UUID id,
    String rxCui,
    String medicationName,
    String dosage,
    String frequency,
    Instant startDate,
    Instant endDate,
    String notes,
    boolean asNeeded,
    boolean active
) {
    /**
     * Builds a response from the saved entity.
     */
    public static UserMedicationResponse from(UserMedication userMedication) {
        return new UserMedicationResponse(
            userMedication.getId(),
            userMedication.getMedication().getRxCui(),
            userMedication.getMedication().getNormalizedName(),
            userMedication.getDosage(),
            userMedication.getFrequency(),
            userMedication.getStartDate(),
            userMedication.getEndDate(),
            userMedication.getNotes(),
            userMedication.isAsNeeded(),
            userMedication.isActive()
        );
    }
}
