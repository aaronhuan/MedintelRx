package com.aaronhuang.medintel.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aaronhuang.medintel.domain.interaction.IntakeEvaluationRequest;
import com.aaronhuang.medintel.domain.interaction.InteractionCheckResult;
import com.aaronhuang.medintel.domain.interaction.InteractionWarning;
import com.aaronhuang.medintel.domain.model.IntakeEvent;
import com.aaronhuang.medintel.domain.model.UserProfile;
import com.aaronhuang.medintel.domain.model.UserMedication;

import com.aaronhuang.medintel.service.FdaInteractionService;

/**
 * Service that coordinates interaction evaluation and persistence.
 */
@Service
public class InteractionService {

    private final IntakeEventService intakeEventService; // persists intake events
    private final UserProfileService userProfileService; // loads user profiles for evaluation
    private final UserMedicationService userMedicationService; // loads active medications
    private final FdaInteractionService fdaInteractionService; // FDA + NLP interaction evaluator

    /**
     * Creates the service with its required collaborators.
     *
     * @param intakeEventService service persisting intake events
     * @param userProfileService service fetching user profiles
     */
    public InteractionService(
        IntakeEventService intakeEventService,
        UserProfileService userProfileService,
        UserMedicationService userMedicationService,
        FdaInteractionService fdaInteractionService
    ) {
        this.intakeEventService = intakeEventService;
        this.userProfileService = userProfileService;
        this.userMedicationService = userMedicationService;
        this.fdaInteractionService = fdaInteractionService;
    }

    /**
     * Evaluates a proposed intake without persisting any data.
     *
     * @param userId owning user profile identifier
     * @param request intake evaluation request
     * @return interaction result based on current state
     */
    @Transactional(readOnly = true)
    public InteractionCheckResult previewIntake(UUID userId, IntakeEvaluationRequest request) {
        if (userId == null) {
            throw new IllegalArgumentException("User id is required");
        }
        if (request == null) {
            throw new IllegalArgumentException("Request is required");
        }
        if (request.getUserMedication() == null) {
            throw new IllegalArgumentException("User medication is required");
        }

        UserProfile user = userProfileService.getById(userId);
        UserMedication userMedication = request.getUserMedication();
        if (userMedication.getUser() != null &&
            !user.getId().equals(userMedication.getUser().getId())) {
            throw new IllegalArgumentException("User medication does not belong to user: " + userId);
        }
        IntakeEvent simulated = IntakeEvent.simulated(
            user,
            userMedication,
            request.getProposedTime()
        );
        return evaluateIntake(user, simulated);
    }

    /**
     * Records an intake event.
     *
     * @param userId owning user profile identifier
     * @param userMedication user medication taken
     * @param intakeTime time of intake (UTC)
     * @param dosage optional dosage description
     * @return interaction result
     */
    @Transactional
    public InteractionCheckResult recordIntake(
        UUID userId,
        UserMedication userMedication,
        Instant intakeTime,
        String dosage
    ) {
        if (userId == null) {
            throw new IllegalArgumentException("User id is required");
        }
        if (userMedication == null) {
            throw new IllegalArgumentException("User medication is required");
        }
        if (intakeTime == null) {
            throw new IllegalArgumentException("Intake time is required");
        }

        UserProfile user = userProfileService.getById(userId);
        if (userMedication.getUser() != null &&
            !user.getId().equals(userMedication.getUser().getId())) {
            throw new IllegalArgumentException("User medication does not belong to user: " + userId);
        }
        IntakeEvent intakeEvent = new IntakeEvent(user, userMedication, intakeTime, dosage);
        return recordIntake(intakeEvent);
    }

    /**
     * Records an intake event.
     *
     * @param intakeEvent intake event to save
     * @return interaction result
     */
    @Transactional
    public InteractionCheckResult recordIntake(IntakeEvent intakeEvent) {
        if (intakeEvent == null) {
            throw new IllegalArgumentException("Intake event is required");
        }
        if (intakeEvent.getUser() == null) {
            throw new IllegalArgumentException("Intake event must include a user");
        }
        if (intakeEvent.getUserMedication() == null) {
            throw new IllegalArgumentException("Intake event must include a user medication");
        }
        if (intakeEvent.getIntakeTime() == null) {
            throw new IllegalArgumentException("Intake event must include an intake time");
        }

        IntakeEvent persisted = intakeEventService.create(intakeEvent);// persist the intake event
        return evaluateIntake(persisted.getUser(), persisted); // evaluate interactions from previously persisted state
    }

    /**
     * Evaluates an intake using the interaction engine.
     *
     * @param user owning user profile
     * @param intakeEvent intake event being evaluated
     * @return interaction result containing conflicts
     */
    private InteractionCheckResult evaluateIntake(UserProfile user, IntakeEvent intakeEvent) {
        List<UserMedication> activeMeds = userMedicationService.listActiveByUser(user.getId());
        UserMedication intakeMed = intakeEvent.getUserMedication();

        List<InteractionWarning> warnings = new ArrayList<>();
        if (activeMeds != null) {
            for (UserMedication other : activeMeds) {
                if (other == null || other.getId() == null) {
                    continue;
                }
                if (intakeMed != null && other.getId().equals(intakeMed.getId())) {
                    continue;
                }
                warnings.addAll(fdaInteractionService.evaluatePair(intakeMed, other));
            }
        }

        return new InteractionCheckResult(warnings);
    }
}
