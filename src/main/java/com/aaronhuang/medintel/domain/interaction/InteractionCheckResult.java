package com.aaronhuang.medintel.domain.interaction;

import java.util.List;

/**
 * Result of an interaction check.
 * Contains a list of warnings, which may be empty if there are no interactions.
 */
public record InteractionCheckResult(List<InteractionWarning> warnings) {
    /**
     * Constructs an InteractionCheckResult with the given warnings.
     * If warnings is null, it will be set to an empty list.
     */
    public InteractionCheckResult {
        if (warnings == null) {
            warnings = List.of();
        }
    }

    /**
     * Checks if there are any warnings in the result.
     * @return true if there are warnings, false otherwise
     */
    public boolean hasWarnings() {
        return !warnings.isEmpty();
    }
}
