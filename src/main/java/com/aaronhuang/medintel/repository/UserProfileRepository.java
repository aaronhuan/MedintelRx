package com.aaronhuang.medintel.repository;

import com.aaronhuang.medintel.domain.model.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for user profiles.
 */
public interface UserProfileRepository extends JpaRepository<UserProfile, UUID> {
    /**
     * Finds a user by email, ignoring case.
     *
     * @param email email address to look up
     * @return the matching user, or empty if none exists
     */
    Optional<UserProfile> findByEmailIgnoreCase(String email);
}
