package com.corpaliv.auth.controller;

import com.corpaliv.auth.dto.AuthDtos.ActiveRequest;
import com.corpaliv.auth.dto.AuthDtos.AuthResponse;
import com.corpaliv.auth.dto.AuthDtos.ChangePasswordRequest;
import com.corpaliv.auth.dto.AuthDtos.ForgotPasswordRequest;
import com.corpaliv.auth.dto.AuthDtos.LoginRequest;
import com.corpaliv.auth.dto.AuthDtos.LogoutRequest;
import com.corpaliv.auth.dto.AuthDtos.PasswordResetResponse;
import com.corpaliv.auth.dto.AuthDtos.RefreshRequest;
import com.corpaliv.auth.dto.AuthDtos.RegisterRequest;
import com.corpaliv.auth.dto.AuthDtos.ResetPasswordRequest;
import com.corpaliv.auth.dto.AuthDtos.RoleRequest;
import com.corpaliv.auth.dto.AuthDtos.UpdateProfileRequest;
import com.corpaliv.auth.dto.AuthDtos.UserResponse;
import com.corpaliv.auth.service.AuthService;
import com.corpaliv.common.security.JwtSupport;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request,
                                 HttpServletRequest httpRequest) {
        return authService.register(request, clientIp(httpRequest), userAgent(httpRequest));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request,
                              HttpServletRequest httpRequest) {
        return authService.login(request, clientIp(httpRequest), userAgent(httpRequest));
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request,
                                HttpServletRequest httpRequest) {
        return authService.refresh(request.refreshToken(), clientIp(httpRequest), userAgent(httpRequest));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody LogoutRequest request) {
        authService.logout(request.refreshToken());
    }

    @PostMapping("/forgot-password")
    public PasswordResetResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return authService.requestPasswordReset(request.email());
    }

    @PostMapping("/reset-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
    }

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        return authService.me(JwtSupport.userId(jwt));
    }

    @PutMapping("/me")
    public UserResponse updateProfile(@AuthenticationPrincipal Jwt jwt,
                                      @Valid @RequestBody UpdateProfileRequest request) {
        return authService.updateProfile(JwtSupport.userId(jwt), request);
    }

    @PutMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@AuthenticationPrincipal Jwt jwt,
                               @Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(JwtSupport.userId(jwt), request);
    }

    @GetMapping("/usuarios")
    public List<UserResponse> listUsers() {
        return authService.listUsers();
    }

    @PatchMapping("/usuarios/{id}/rol")
    public UserResponse updateRole(@AuthenticationPrincipal Jwt jwt,
                                   @PathVariable Long id,
                                   @Valid @RequestBody RoleRequest request) {
        return authService.updateRole(JwtSupport.userId(jwt), id, request);
    }

    @PatchMapping("/usuarios/{id}/activo")
    public UserResponse updateActive(@AuthenticationPrincipal Jwt jwt,
                                     @PathVariable Long id,
                                     @Valid @RequestBody ActiveRequest request) {
        return authService.updateActive(JwtSupport.userId(jwt), id, request);
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String userAgent(HttpServletRequest request) {
        String value = request.getHeader("User-Agent");
        return value == null ? null : value.substring(0, Math.min(value.length(), 255));
    }
}
