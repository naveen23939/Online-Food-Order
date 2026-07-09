package com.dineontime.userservice.dto;

import com.dineontime.userservice.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank
    private String name;

    @NotBlank @Email
    private String email;

    @NotBlank @Size(min = 6, message = "password must be at least 6 characters")
    private String password;

    private String phone;

    @NotBlank
    private String role; // "CUSTOMER" or "RESTAURANT_OWNER"

    public Role roleEnum() {
        return Role.valueOf(role.toUpperCase());
    }
}
