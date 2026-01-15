package com.team_proj.dsfw_team_proj.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserRegistrationDTO {

    @NotEmpty(message = "First name is required.")
    @Size(max = 50, message = "First name must be less than 50 characters.")
    private String firstName;

    @NotEmpty(message = "Last name is required.")
    @Size(max = 50, message = "Last name must be less than 50 characters")
    private String lastName;

    @NotEmpty(message = "Email is required.")
    @Email(message = "Please provide a valid email address.")
    @Size(max = 100, message = "Email must be less than 100 characters.")
    private String email;

    @NotEmpty(message = "Password is required")
    @Size(min = 8, max = 64, message = "Password must be between 8 and 64 characters.")
    private String password;
}
