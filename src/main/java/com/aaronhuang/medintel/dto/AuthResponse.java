package com.aaronhuang.medintel.dto;

/**
 * What the server may SEND in response to authentication
 * Contains the token and token type fields returned after successful authentication.
 * Does not include any additional user information beyond the token and token type.
 * @param token the authentication token
 * @param tokenType the type of the authentication token
 * 
 */
public record AuthResponse(
    String token,
    String tokenType
) {}
