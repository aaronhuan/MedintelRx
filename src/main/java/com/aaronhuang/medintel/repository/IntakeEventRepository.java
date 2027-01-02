package com.aaronhuang.medintel.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aaronhuang.medintel.domain.model.IntakeEvent;

import java.util.List;
import java.util.UUID;

/**
 * Repository for medication intakes recorded by users.
 */
public interface IntakeEventRepository extends JpaRepository<IntakeEvent, UUID> {
    /**
     * Finds all intakes recorded by a user, in no guaranteed order.
     *
     * @param userProfileId user profile id
     * @return list of intake events
     */
    List<IntakeEvent> findByUser_Id(UUID userProfileId);
}
