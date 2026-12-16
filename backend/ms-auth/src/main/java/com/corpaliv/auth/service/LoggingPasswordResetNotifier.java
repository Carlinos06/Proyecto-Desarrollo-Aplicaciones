package com.corpaliv.auth.service;

import com.corpaliv.auth.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Notificador de demostracion: deja el token en el log de ms-auth.
 * En produccion debe reemplazarse por un envio de correo transaccional.
 */
@Component
public class LoggingPasswordResetNotifier implements PasswordResetNotifier {

    private static final Logger log = LoggerFactory.getLogger(LoggingPasswordResetNotifier.class);

    @Override
    public void notify(User user, String rawToken, Instant expiresAt) {
        log.info("Token de recuperacion para {}: {} (expira en {})",
                user.getEmail(), rawToken, expiresAt);
    }
}
