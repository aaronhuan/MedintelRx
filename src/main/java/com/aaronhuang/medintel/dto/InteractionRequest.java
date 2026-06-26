package com.aaronhuang.medintel.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record InteractionRequest(
    @NotBlank String text,
    @NotBlank String target_drug,
    List<String> aliases
) {}
