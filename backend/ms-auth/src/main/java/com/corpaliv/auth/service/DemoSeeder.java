package com.corpaliv.auth.service;

import com.corpaliv.auth.model.Role;
import com.corpaliv.auth.model.User;
import com.corpaliv.auth.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Crea los usuarios de demostracion (uno por rol) cuando el seed esta habilitado.
 *
 * Por defecto el seed viene DESHABILITADO en produccion. Para demo local se activa
 * con SEED_DEMO_DATA=true y las credenciales se entregan por variables de entorno
 * (nunca se dejan escritas en el repositorio). Si una contrasena llega vacia,
 * ese usuario no se crea.
 */
@Component
public class DemoSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoSeeder.class);

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.enabled:false}")
    private boolean enabled;

    @Value("${app.seed.admin-email:admin@corpaliv.cl}")
    private String adminEmail;

    @Value("${app.seed.admin-password:}")
    private String adminPassword;

    @Value("${app.seed.gestor-email:gestor@corpaliv.cl}")
    private String gestorEmail;

    @Value("${app.seed.gestor-password:}")
    private String gestorPassword;

    @Value("${app.seed.auditor-email:auditor@corpaliv.cl}")
    private String auditorEmail;

    @Value("${app.seed.auditor-password:}")
    private String auditorPassword;

    @Value("${app.seed.user-email:usuario@corpaliv.cl}")
    private String userEmail;

    @Value("${app.seed.user-password:}")
    private String userPassword;

    public DemoSeeder(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!enabled) {
            log.info("Seed de usuarios deshabilitado (SEED_DEMO_DATA=false).");
            return;
        }
        createIfMissing("Administrador Corpaliv", adminEmail, adminPassword, Role.ADMIN);
        createIfMissing("Gestor de Vinculacion", gestorEmail, gestorPassword, Role.GESTOR);
        createIfMissing("Auditor de Vinculacion", auditorEmail, auditorPassword, Role.AUDITOR);
        createIfMissing("Usuario Demo", userEmail, userPassword, Role.USER);
    }

    private void createIfMissing(String nombre, String email, String password, Role role) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            log.warn("Usuario demo {} omitido: falta correo o contrasena por variable de entorno.", role);
            return;
        }
        if (users.existsByEmailIgnoreCase(email)) {
            return;
        }
        User user = new User();
        user.setNombre(nombre);
        user.setEmail(email.trim().toLowerCase());
        user.setTelefono("912345678");
        user.setFechaNacimiento("01/01/1990");
        user.setNotificaciones(true);
        user.setActivo(true);
        user.setRol(role);
        user.setPasswordHash(passwordEncoder.encode(password));
        users.save(user);
        log.info("Usuario demo creado: {} ({})", email, role);
    }
}
