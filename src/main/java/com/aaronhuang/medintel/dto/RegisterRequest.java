package com.aaronhuang.medintel.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.ZoneId;

public record RegisterRequest(
    @NotBlank @Email String email,
    @NotBlank String password,
    @NotNull @JsonAlias("timezone") ZoneId timeZoneId
) {}
