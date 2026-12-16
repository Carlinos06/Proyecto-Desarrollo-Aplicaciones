package com.corpaliv.donaciones.config;

import com.corpaliv.common.security.JwtSupport;
import com.corpaliv.common.web.SecurityErrorWriter;
import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Value("${app.security.jwks-uri}")
    private String jwksUri;

    @Value("${app.jwt.issuer}")
    private String issuer;

    @Value("${app.jwt.audience}")
    private String audience;

    @Bean
    public JwtDecoder jwtDecoder() {
        return JwtSupport.decoder(jwksUri, issuer, audience);
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        return JwtSupport.authenticationConverter();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtAuthenticationConverter jwtAuthenticationConverter)
            throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/error", "/actuator/health", "/actuator/info").permitAll()
                        .requestMatchers(HttpMethod.POST, "/donaciones/webhook").permitAll()
                        .requestMatchers(HttpMethod.GET, "/donaciones/mis").authenticated()
                        .requestMatchers(HttpMethod.GET, "/donaciones").hasAnyRole("GESTOR", "AUDITOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/donaciones/resumen").hasAnyRole("GESTOR", "AUDITOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/donaciones/*/simular-pago").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/donaciones/*").authenticated()
                        .requestMatchers(HttpMethod.POST, "/donaciones").authenticated()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt ->
                        jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, error) ->
                                SecurityErrorWriter.write(response, 401,
                                        "Debes iniciar sesion para acceder a este recurso.",
                                        request.getRequestURI()))
                        .accessDeniedHandler((request, response, error) ->
                                SecurityErrorWriter.write(response, 403,
                                        "No tienes permisos para acceder a este recurso.",
                                        request.getRequestURI())))
                .build();
    }
}
