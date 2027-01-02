package com.aaronhuang.medintel.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * What the client may SEND when logging in
 * Contains the email and password fields required for login.
 * Does not include any additional user information beyond email and password.
 * @param email the email of the user
 * @param password the password of the user
 * 
 *
 */

public record LoginRequest(
    @NotBlank @Email String email,
    @NotBlank String password
) {}
