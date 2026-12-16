package com.corpaliv.auth.dto;

import com.corpaliv.auth.model.Role;
import com.corpaliv.auth.model.User;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank(message = "El nombre es obligatorio.")
            @Size(min = 3, max = 120, message = "El nombre debe tener entre 3 y 120 caracteres.")
            String nombre,

            @NotBlank(message = "El correo es obligatorio.")
            @Email(message = "El correo no tiene un formato valido.")
            @Size(max = 180, message = "El correo es demasiado largo.")
            String email,

            @Pattern(regexp = "^$|^[0-9+\\- ]{8,20}$", message = "El telefono debe tener entre 8 y 20 caracteres validos.")
            String telefono,

            @NotBlank(message = "La fecha de nacimiento es obligatoria.")
            @Pattern(regexp = "^\\d{2}/\\d{2}/\\d{4}$", message = "La fecha debe tener formato dd/MM/yyyy.")
            String fechaNacimiento,

            Boolean notificaciones,

            @NotBlank(message = "La contrasena es obligatoria.")
            @Size(min = 8, max = 72, message = "La contrasena debe tener entre 8 y 72 caracteres.")
            @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$",
                    message = "La contrasena debe incluir mayuscula, minuscula y numero.")
            String password,

            @AssertTrue(message = "Debes aceptar los terminos y la politica de privacidad.")
            boolean aceptaTerminos
    ) {
    }

    public record LoginRequest(
            @NotBlank(message = "El correo es obligatorio.")
            @Email(message = "El correo no tiene un formato valido.")
            String email,

            @NotBlank(message = "La contrasena es obligatoria.")
            String password
    ) {
    }

    public record RefreshRequest(
            @NotBlank(message = "El refresh token es obligatorio.")
            String refreshToken
    ) {
    }

    public record LogoutRequest(
            @NotBlank(message = "El refresh token es obligatorio.")
            String refreshToken
    ) {
    }

    public record ForgotPasswordRequest(
            @NotBlank(message = "El correo es obligatorio.")
            @Email(message = "El correo no tiene un formato valido.")
            @Size(max = 180, message = "El correo es demasiado largo.")
            String email
    ) {
    }

    public record ResetPasswordRequest(
            @NotBlank(message = "El token de recuperacion es obligatorio.")
            @Size(max = 200, message = "El token de recuperacion no es valido.")
            String token,

            @NotBlank(message = "La nueva contrasena es obligatoria.")
            @Size(min = 8, max = 72, message = "La nueva contrasena debe tener entre 8 y 72 caracteres.")
            @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$",
                    message = "La nueva contrasena debe incluir mayuscula, minuscula y numero.")
            String password
    ) {
    }

    public record PasswordResetResponse(
            String message,
            String resetToken
    ) {
    }

    public record UpdateProfileRequest(
            @NotBlank(message = "El nombre es obligatorio.")
            @Size(min = 3, max = 120, message = "El nombre debe tener entre 3 y 120 caracteres.")
            String nombre,

            @Pattern(regexp = "^$|^[0-9+\\- ]{8,20}$", message = "El telefono debe tener entre 8 y 20 caracteres validos.")
            String telefono,

            @Pattern(regexp = "^$|^\\d{2}/\\d{2}/\\d{4}$", message = "La fecha debe tener formato dd/MM/yyyy.")
            String fechaNacimiento,

            Boolean notificaciones
    ) {
    }

    public record ChangePasswordRequest(
            @NotBlank(message = "La contrasena actual es obligatoria.")
            String passwordActual,

            @NotBlank(message = "La nueva contrasena es obligatoria.")
            @Size(min = 8, max = 72, message = "La nueva contrasena debe tener entre 8 y 72 caracteres.")
            @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$",
                    message = "La nueva contrasena debe incluir mayuscula, minuscula y numero.")
            String passwordNueva
    ) {
    }

    public record RoleRequest(
            @NotNull(message = "El rol es obligatorio.")
            Role rol
    ) {
    }

    public record ActiveRequest(
            @NotNull(message = "El estado activo es obligatorio.")
            Boolean activo
    ) {
    }

    public record UserResponse(
            Long id,
            String nombre,
            String email,
            String telefono,
            String fechaNacimiento,
            boolean notificaciones,
            boolean activo,
            Role rol,
            Instant fechaCreacion
    ) {
        public static UserResponse from(User user) {
            return new UserResponse(
                    user.getId(),
                    user.getNombre(),
                    user.getEmail(),
                    user.getTelefono(),
                    user.getFechaNacimiento(),
                    user.isNotificaciones(),
                    user.isActivo(),
                    user.getRol(),
                    user.getFechaCreacion()
            );
        }
    }

    public record AuthResponse(
            String accessToken,
            String refreshToken,
            String tokenType,
            long expiresIn,
            UserResponse usuario
    ) {
    }
}
