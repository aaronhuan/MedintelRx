package com.aaronhuang.medintel.repository;

import com.aaronhuang.medintel.domain.model.Medication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
import java.util.Optional;

/**
 * Repository for medications shared by all users.
 */
public interface MedicationRepository extends JpaRepository<Medication, UUID> {
    /**
     * Finds a medication by its RxCUI.
     *
     * @param rxcui RxNorm concept identifier (unique per medication)
     * @return the matching medication, or empty if it has not been saved yet
     */
    Optional<Medication> findByRxCui(String rxcui);
}
