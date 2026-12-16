package com.corpaliv.auth.service;

import com.corpaliv.auth.config.JwtProperties;
import com.corpaliv.auth.dto.AuthDtos.ActiveRequest;
import com.corpaliv.auth.dto.AuthDtos.AuthResponse;
import com.corpaliv.auth.dto.AuthDtos.ChangePasswordRequest;
import com.corpaliv.auth.dto.AuthDtos.LoginRequest;
import com.corpaliv.auth.dto.AuthDtos.PasswordResetResponse;
import com.corpaliv.auth.dto.AuthDtos.RegisterRequest;
import com.corpaliv.auth.dto.AuthDtos.ResetPasswordRequest;
import com.corpaliv.auth.dto.AuthDtos.RoleRequest;
import com.corpaliv.auth.dto.AuthDtos.UpdateProfileRequest;
import com.corpaliv.auth.dto.AuthDtos.UserResponse;
import com.corpaliv.auth.model.PasswordResetToken;
import com.corpaliv.auth.model.RefreshToken;
import com.corpaliv.auth.model.Role;
import com.corpaliv.auth.model.User;
import com.corpaliv.auth.repository.PasswordResetTokenRepository;
import com.corpaliv.auth.repository.RefreshTokenRepository;
import com.corpaliv.auth.repository.UserRepository;
import com.corpaliv.auth.security.JwtService;
import com.corpaliv.common.web.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

@Service
public class AuthService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordResetTokenRepository resetTokens;
    private final PasswordResetNotifier resetNotifier;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;

    @Value("${app.auth.password-reset.token-minutes:30}")
    private long passwordResetMinutes;

    @Value("${app.auth.password-reset.expose-token:false}")
    private boolean exposePasswordResetToken;

    public AuthService(UserRepository users,
                       RefreshTokenRepository refreshTokens,
                       PasswordResetTokenRepository resetTokens,
                       PasswordResetNotifier resetNotifier,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       JwtProperties jwtProperties) {
        this.users = users;
        this.refreshTokens = refreshTokens;
        this.resetTokens = resetTokens;
        this.resetNotifier = resetNotifier;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request, String ip, String userAgent) {
        String email = normalizeEmail(request.email());
        if (users.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("Ya existe una cuenta registrada con este correo.");
        }

        User user = new User();
        user.setNombre(request.nombre().trim());
        user.setEmail(email);
        user.setTelefono(blankToNull(request.telefono()));
        user.setFechaNacimiento(request.fechaNacimiento());
        user.setNotificaciones(request.notificaciones() == null || request.notificaciones());
        user.setRol(Role.USER);
        user.setActivo(true);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        try {
            user = users.save(user);
        } catch (DataIntegrityViolationException ex) {
            throw ApiException.conflict("Ya existe una cuenta registrada con este correo.");
        }
        return issueTokens(user, ip, userAgent);
    }

    @Transactional
    public AuthResponse login(LoginRequest request, String ip, String userAgent) {
        User user = users.findByEmailIgnoreCase(normalizeEmail(request.email()))
                .orElseThrow(() -> ApiException.unauthorized("Correo o contrasena incorrectos."));
        if (!user.isActivo() || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw ApiException.unauthorized("Correo o contrasena incorrectos.");
        }
        return issueTokens(user, ip, userAgent);
    }

    @Transactional(noRollbackFor = ApiException.class)
    public AuthResponse refresh(String rawRefreshToken, String ip, String userAgent) {
        String hash = hash(rawRefreshToken);
        RefreshToken current = refreshTokens.findByTokenHash(hash)
                .orElseThrow(() -> ApiException.unauthorized("Refresh token invalido o expirado."));

        if (current.getRevocadoEn() != null) {
            // Reutilizacion de un token ya rotado: se revoca toda la familia.
            refreshTokens.revokeAllByUserId(current.getUsuario().getId(), Instant.now());
            throw ApiException.unauthorized("Refresh token reutilizado. Inicia sesion nuevamente.");
        }
        if (current.getExpiraEn().isBefore(Instant.now())) {
            current.setRevocadoEn(Instant.now());
            refreshTokens.save(current);
            throw ApiException.unauthorized("Refresh token expirado. Inicia sesion nuevamente.");
        }
        if (!current.getUsuario().isActivo()) {
            throw ApiException.unauthorized("La cuenta esta inactiva.");
        }

        Instant now = Instant.now();
        IssuedRefreshToken issued = createRefreshToken(current.getUsuario(), ip, userAgent);
        current.setRevocadoEn(now);
        current.setReemplazadoPorHash(issued.hash());
        refreshTokens.save(current);

        String accessToken = jwtService.generateAccessToken(current.getUsuario());
        return new AuthResponse(accessToken, issued.raw(), "Bearer",
                jwtService.accessTokenSeconds(), UserResponse.from(current.getUsuario()));
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }
        refreshTokens.findByTokenHash(hash(rawRefreshToken)).ifPresent(token -> {
            if (token.getRevocadoEn() == null) {
                token.setRevocadoEn(Instant.now());
                refreshTokens.save(token);
            }
        });
    }

    @Transactional
    public PasswordResetResponse requestPasswordReset(String email) {
        String genericMessage = "Si el correo esta registrado, enviaremos las instrucciones de recuperacion.";
        User user = users.findByEmailIgnoreCase(normalizeEmail(email)).orElse(null);
        if (user == null || !user.isActivo()) {
            return new PasswordResetResponse(genericMessage, null);
        }

        Instant now = Instant.now();
        resetTokens.invalidateAllByUserId(user.getId(), now);

        String rawToken = randomToken();
        PasswordResetToken token = new PasswordResetToken();
        token.setUsuario(user);
        token.setTokenHash(hash(rawToken));
        token.setExpiraEn(now.plus(passwordResetMinutes, ChronoUnit.MINUTES));
        resetTokens.save(token);

        resetNotifier.notify(user, rawToken, token.getExpiraEn());
        return new PasswordResetResponse(genericMessage, exposePasswordResetToken ? rawToken : null);
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        Instant now = Instant.now();
        PasswordResetToken token = resetTokens.findByTokenHash(hash(request.token()))
                .orElseThrow(() -> ApiException.badRequest("El token de recuperacion no es valido."));

        if (token.getUsadoEn() != null) {
            throw ApiException.badRequest("El token de recuperacion ya fue utilizado.");
        }
        if (token.getExpiraEn().isBefore(now)) {
            throw ApiException.badRequest("El token de recuperacion expiro.");
        }

        User user = token.getUsuario();
        if (!user.isActivo()) {
            throw ApiException.unauthorized("La cuenta esta inactiva.");
        }
        if (passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw ApiException.badRequest("La nueva contrasena debe ser diferente a la actual.");
        }

        user.setPasswordHash(passwordEncoder.encode(request.password()));
        users.save(user);
        token.setUsadoEn(now);
        resetTokens.save(token);
        resetTokens.invalidateAllByUserId(user.getId(), now);
        refreshTokens.revokeAllByUserId(user.getId(), now);
    }

    @Transactional(readOnly = true)
    public UserResponse me(Long userId) {
        return UserResponse.from(requireActiveUser(userId));
    }

    @Transactional
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = requireActiveUser(userId);
        user.setNombre(request.nombre().trim());
        user.setTelefono(blankToNull(request.telefono()));
        user.setFechaNacimiento(blankToNull(request.fechaNacimiento()));
        if (request.notificaciones() != null) {
            user.setNotificaciones(request.notificaciones());
        }
        return UserResponse.from(users.save(user));
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = requireActiveUser(userId);
        if (!passwordEncoder.matches(request.passwordActual(), user.getPasswordHash())) {
            throw ApiException.badRequest("La contrasena actual no es correcta.");
        }
        if (passwordEncoder.matches(request.passwordNueva(), user.getPasswordHash())) {
            throw ApiException.badRequest("La nueva contrasena debe ser diferente a la actual.");
        }
        user.setPasswordHash(passwordEncoder.encode(request.passwordNueva()));
        users.save(user);
        refreshTokens.revokeAllByUserId(userId, Instant.now());
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return users.findAllByOrderByFechaCreacionDesc().stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public UserResponse updateRole(Long adminId, Long targetId, RoleRequest request) {
        User target = requireUser(targetId);
        if (target.getId().equals(adminId) && request.rol() != Role.ADMIN) {
            throw ApiException.badRequest("No puedes quitarte tu propio rol de administrador.");
        }
        if (target.getRol() == Role.ADMIN && request.rol() != Role.ADMIN
                && users.countByRolAndActivoTrue(Role.ADMIN) <= 1) {
            throw ApiException.conflict("Debe existir al menos un administrador activo.");
        }
        target.setRol(request.rol());
        users.save(target);
        refreshTokens.revokeAllByUserId(targetId, Instant.now());
        return UserResponse.from(target);
    }

    @Transactional
    public UserResponse updateActive(Long adminId, Long targetId, ActiveRequest request) {
        User target = requireUser(targetId);
        if (target.getId().equals(adminId) && !request.activo()) {
            throw ApiException.badRequest("No puedes desactivar tu propia cuenta.");
        }
        if (!request.activo() && target.getRol() == Role.ADMIN
                && users.countByRolAndActivoTrue(Role.ADMIN) <= 1) {
            throw ApiException.conflict("Debe existir al menos un administrador activo.");
        }
        target.setActivo(request.activo());
        users.save(target);
        if (!request.activo()) {
            refreshTokens.revokeAllByUserId(targetId, Instant.now());
        }
        return UserResponse.from(target);
    }

    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void cleanupRefreshTokens() {
        Instant now = Instant.now();
        refreshTokens.deleteExpiredBefore(now);
        refreshTokens.deleteRevokedBefore(now.minus(7, ChronoUnit.DAYS));
        resetTokens.deleteOldBefore(now.minus(30, ChronoUnit.DAYS));
    }

    private AuthResponse issueTokens(User user, String ip, String userAgent) {
        IssuedRefreshToken issued = createRefreshToken(user, ip, userAgent);
        String accessToken = jwtService.generateAccessToken(user);
        return new AuthResponse(accessToken, issued.raw(), "Bearer",
                jwtService.accessTokenSeconds(), UserResponse.from(user));
    }

    private IssuedRefreshToken createRefreshToken(User user, String ip, String userAgent) {
        String raw = randomToken();
        String hash = hash(raw);

        RefreshToken token = new RefreshToken();
        token.setUsuario(user);
        token.setTokenHash(hash);
        token.setCreadoEn(Instant.now());
        token.setExpiraEn(Instant.now().plus(jwtProperties.refreshTokenDays(), ChronoUnit.DAYS));
        token.setIp(ip);
        token.setUserAgent(userAgent);
        refreshTokens.save(token);
        return new IssuedRefreshToken(raw, hash);
    }

    private User requireUser(Long userId) {
        return users.findById(userId)
                .orElseThrow(() -> ApiException.notFound("El usuario no existe."));
    }

    private User requireActiveUser(Long userId) {
        User user = requireUser(userId);
        if (!user.isActivo()) {
            throw ApiException.unauthorized("La cuenta esta inactiva.");
        }
        return user;
    }

    private static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static String randomToken() {
        byte[] bytes = new byte[48];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String hash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("No fue posible calcular el hash del token.", ex);
        }
    }

    private record IssuedRefreshToken(String raw, String hash) {
    }
}
