package com.example.microFin.dto.request;

import com.example.microFin.entity.Permission;
import com.example.microFin.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public class AuthRequest {

    public record Login(
            @NotBlank String username,
            @NotBlank String password
    ) {}

    public record CreateUser(
            @NotBlank String firstName,
            @NotBlank String lastName,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 3, max = 50) String username,
            @NotBlank @Size(min = 8) String password,
            @NotNull Role role,
            Set<Permission> extraPermissions
    ) {}

    public record UpdateUser(
            String firstName,
            String lastName,
            @Email String email,
            Role role,
            Set<Permission> extraPermissions,
            Boolean enabled
    ) {}

    public record ChangePassword(
            @NotBlank String currentPassword,
            @NotBlank @Size(min = 8) String newPassword
    ) {}

    public record RefreshToken(
            @NotBlank String refreshToken
    ) {}
}
