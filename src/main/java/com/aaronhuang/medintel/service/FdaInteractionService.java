/*
* FdaInteractionService.java - Service that evaluates drug interactions using FDA api.
* currently queries the openFDA API and tries to match the other drug name 
* converts finding into InteractionWarning objects 
*/
package com.aaronhuang.medintel.service;

import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.aaronhuang.medintel.domain.interaction.InteractionWarning;
import com.aaronhuang.medintel.domain.model.Medication;
import com.aaronhuang.medintel.domain.model.UserMedication;
import com.aaronhuang.medintel.domain.model.enums.Severity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Service that evaluates drug interactions using FDA api.
 */
@Service
public class FdaInteractionService {
    private static final String FDA_BASE_URL = "https://api.fda.gov/drug/label.json";
    private final RestClient fdaClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Constructor for FdaInteractionService, takes in a RestClient builder.
     *
     * @param builder RestClient builder provided by Spring, used to build the RestClient instance for making HTTP requests
     */
    public FdaInteractionService(
        RestClient.Builder builder
    ) {
        this.fdaClient = builder.baseUrl(FDA_BASE_URL).build();
    }

    /**
     * Evaluates interaction between two medications via FDA label text and NLP extraction.
     *
     * @param intake intake medication
     * @param other other medication
     * @return list of interaction warnings (may be empty)
     */
    public List<InteractionWarning> evaluatePair(UserMedication intake, UserMedication other) {
        if (intake == null || other == null) {
            return List.of();
        }

        String intakeName = resolveName(intake);
        String otherName = resolveName(other);

        String text = findFdaInteraction(intakeName, otherName);
        String targetDrug = otherName;

        if (text == null) { //reverse lookup if null
            text = findFdaInteraction(otherName, intakeName);
            if (text != null) {
                targetDrug = intakeName;
                // aliases = buildAliases(intake);
            }
        }

        if (text == null) {
            return List.of(buildDataUnavailable(intakeName, otherName));
        }

        InteractionWarning warning = new InteractionWarning(
            "Possible interaction between " + intakeName + " and " + otherName,
            targetDrug,
            Severity.INFO, // default to INFO, can be updated based on NLP extraction or regex parsing
            Severity.INFO.name(),
            text // provide the entire block of text from FDA label for context, can be parsed further if needed
        );

        return  List.of(warning);
    }

    /**
     * Evaluates drug interactions between two medications by querying the FDA API.
     *
     * @param drugName1 name of the first drug
     * @param drugName2 name of the second drug
     * @return DDI text block or null if not found
     */
    public String findFdaInteraction(String drugName1, String drugName2)  {
        if (drugName1 == null || drugName1.isBlank() || drugName2 == null || drugName2.isBlank()) {
            return null;
        }

        String response;
        try {
            response = fdaClient.get()
                .uri(uriBuilder -> uriBuilder
                    .path("/")
                    .queryParam("search", "openfda.generic_name:\"" + drugName1 + "\"")
                    .queryParam("limit", "1")
                    .build()
                )
                .retrieve()
                .body(String.class);
        } catch (org.springframework.web.client.HttpClientErrorException.NotFound e) {
            return null; // openFDA returns 404 when a drug has no label data on file
        }

        if (response == null || response.isBlank()) {
            return null;
        }

        try {
            JsonNode root = objectMapper.readTree(response);
            JsonNode results = root.path("results");
            if (results.isMissingNode() || !results.isArray() || results.isEmpty()) {
                return null;
            }

            JsonNode drugInteractions = results.path(0).path("drug_interactions");
            if (drugInteractions.isMissingNode() || !drugInteractions.isArray() || drugInteractions.isEmpty()) {
                return null;
            }

            String ddiText = drugInteractions.get(0).asText();
            if (ddiText == null || ddiText.isBlank()) {
                return null;
            }

            if (ddiText.toLowerCase(Locale.ROOT).contains(drugName2.toLowerCase(Locale.ROOT))) {
                return ddiText;
            }
            return null;
        } catch (JsonProcessingException e) {
            return null;
        } catch (Exception e) {
            return null;
        }
    }


    private String resolveName(UserMedication medication) {
        if (medication == null || medication.getMedication() == null) {
            return null;
        }
        Medication med = medication.getMedication();
        if (med.getNormalizedName() != null && !med.getNormalizedName().isBlank()) {
            return med.getNormalizedName();
        }
        if (med.getRxCui() != null && !med.getRxCui().isBlank()) {
            return med.getRxCui();
        }
        return null;
    }

    /* // decided not to use it for now as it adds too much complexity, meaning now 
       // we need exact match between drug names for it to get flaggec
    private List<String> buildAliases(UserMedication userMedication) {
        if (userMedication == null || userMedication.getMedication() == null) {
            return List.of();
        }
        Medication medication = userMedication.getMedication();
        Set<String> aliases = new LinkedHashSet<>();
        addIfPresent(aliases, medication.getNormalizedName());
        if (medication.getIngredients() != null) {
            for (String ingredient : medication.getIngredients()) {
                addIfPresent(aliases, ingredient);
            }
        }
        if (medication.getBrandNames() != null) {
            for (String brand : medication.getBrandNames()) {
                addIfPresent(aliases, brand);
            }
        }
        return List.copyOf(aliases);
    }
*/

/* //this is part of biuldaliases
    private void addIfPresent(Set<String> target, String value) {
        if (value != null && !value.isBlank()) {
            target.add(value.trim());
        }
    }

*/
    private InteractionWarning buildDataUnavailable(String intakeName, String otherName) {
        String left = (intakeName == null || intakeName.isBlank()) ? "medication" : intakeName;
        String right = (otherName == null || otherName.isBlank()) ? "medication" : otherName;
        String message = "Interaction data unavailable for " + left + " and " + right;

        return new InteractionWarning(
            message,
            right,
            Severity.DATA_UNAVAILABLE,
            Severity.DATA_UNAVAILABLE.name(),
            "No FDA interaction text found."
        );
    }

    /*
    private Severity mapSeverity(String severity) {
        if (severity == null || severity.isBlank()) {
            return Severity.INFO;
        }
        String normalized = severity.trim().toUpperCase(Locale.ROOT);
        try {
            return Severity.valueOf(normalized);
        } catch (IllegalArgumentException ex) {
            return Severity.INFO;
        }
    }
*/
}
