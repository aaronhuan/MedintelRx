package com.aaronhuang.medintel.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.ZoneId;

/**
 * What the client may SEND when registering
 * Contains the email, password, and timezone fields required for registration.
 * Does not include any additional user information beyond email, password, and timezone.
 * @param email the email of the user
 * @param password the password of the user
 * @param timeZoneId the timezone of the user
 *
 */
public record RegisterRequest(
    @NotBlank @Email String email,
    @NotBlank String password,
    @NotNull @JsonAlias("timezone") ZoneId timeZoneId
) {}
