package com.aaronhuang.medintel.domain.interaction;

import com.aaronhuang.medintel.domain.model.enums.Severity;

/**
 * Interaction warning derived from FDA label text.
 */
public record InteractionWarning(
    String message,
    String matchedDrug,
    Severity severity,
    String severityText,
    String evidenceClause
) {}
