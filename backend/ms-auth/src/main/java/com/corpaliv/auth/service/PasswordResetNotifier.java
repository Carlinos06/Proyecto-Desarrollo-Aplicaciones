package com.corpaliv.auth.service;

import com.corpaliv.auth.model.User;

import java.time.Instant;

/**
 * Punto de integracion para enviar el enlace de recuperacion de contrasena.
 * En produccion se reemplaza por un notificador de correo real.
 */
public interface PasswordResetNotifier {

    void notify(User user, String rawToken, Instant expiresAt);
}
