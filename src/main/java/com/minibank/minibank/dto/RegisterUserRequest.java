package com.minibank.minibank.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * The data that a new user sends to register.
 *
 * @param email    the email of the user, must be unique
 * @param password the plain password, at least 8 characters
 * @param fullName the full name of the user
 */
public record RegisterUserRequest(
        @NotBlank @Email String email,
        @NotBlank @Size(min = 8, max = 72) String password,
        @NotBlank String fullName
) {
}
