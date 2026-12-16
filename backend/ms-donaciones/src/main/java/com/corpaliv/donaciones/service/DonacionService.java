package com.corpaliv.donaciones.service;

import com.corpaliv.common.security.JwtSupport;
import com.corpaliv.common.validation.RutValidator;
import com.corpaliv.common.web.ApiException;
import com.corpaliv.donaciones.dto.DonacionDtos.DonacionRequest;
import com.corpaliv.donaciones.dto.DonacionDtos.DonacionResponse;
import com.corpaliv.donaciones.dto.DonacionDtos.ResumenResponse;
import com.corpaliv.donaciones.dto.DonacionDtos.WebhookPayload;
import com.corpaliv.donaciones.model.Donacion;
import com.corpaliv.donaciones.model.EstadoDonacion;
import com.corpaliv.donaciones.model.WebhookEvent;
import com.corpaliv.donaciones.repository.DonacionRepository;
import com.corpaliv.donaciones.repository.WebhookEventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Service
public class DonacionService {

    private final DonacionRepository donaciones;
    private final WebhookEventRepository eventos;
    private final ObjectMapper objectMapper;

    @Value("${app.donaciones.webhook-secret}")
    private String webhookSecret;

    @Value("${app.donaciones.checkout-base-url}")
    private String checkoutBaseUrl;

    @Value("${app.donaciones.webhook-tolerance-seconds:300}")
    private long webhookToleranceSeconds;

    public DonacionService(DonacionRepository donaciones,
                           WebhookEventRepository eventos,
                           ObjectMapper objectMapper) {
        this.donaciones = donaciones;
        this.eventos = eventos;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public DonacionResponse crear(Jwt jwt, DonacionRequest request) {
        if (!RutValidator.isValid(request.rut())) {
            throw ApiException.badRequest("El RUT ingresado no es valido.");
        }

        String externalId = UUID.randomUUID().toString();
        Donacion donacion = new Donacion();
        donacion.setUserId(JwtSupport.userId(jwt));
        donacion.setNombreDonante(request.nombreDonante().trim());
        donacion.setEmail(request.email().trim().toLowerCase());
        donacion.setRut(request.rut().trim().toUpperCase());
        donacion.setMonto(request.monto());
        donacion.setMoneda("CLP");
        donacion.setMedioPago(request.medioPago());
        donacion.setEstado(EstadoDonacion.PENDIENTE);
        donacion.setExternalId(externalId);
        donacion.setCheckoutUrl(checkoutBaseUrl + externalId);
        donacion.setMensaje(request.mensaje());
        donacion.setAceptaTerminos(request.aceptaTerminos());
        return DonacionResponse.from(donaciones.save(donacion));
    }

    @Transactional(readOnly = true)
    public List<DonacionResponse> listarMias(Jwt jwt) {
        return donaciones.findByUserIdOrderByFechaCreacionDesc(JwtSupport.userId(jwt)).stream()
                .map(DonacionResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DonacionResponse> listarTodas(EstadoDonacion estado) {
        List<Donacion> result = estado == null
                ? donaciones.findAllByOrderByFechaCreacionDesc()
                : donaciones.findByEstadoOrderByFechaCreacionDesc(estado);
        return result.stream().map(DonacionResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public DonacionResponse obtener(Long id, Jwt jwt) {
        return DonacionResponse.from(requireVisible(id, jwt));
    }

    @Transactional(readOnly = true)
    public ResumenResponse resumen() {
        BigDecimal total = donaciones.sumMontoByEstado(EstadoDonacion.PAGADA);
        return new ResumenResponse(
                total == null ? BigDecimal.ZERO : total,
                donaciones.countByEstado(EstadoDonacion.PAGADA),
                donaciones.countByEstado(EstadoDonacion.PENDIENTE)
        );
    }

    @Transactional
    public DonacionResponse simularPago(Long id) {
        Donacion donacion = require(id);
        if (donacion.getEstado() == EstadoDonacion.PAGADA) {
            return DonacionResponse.from(donacion);
        }
        if (donacion.getEstado() != EstadoDonacion.PENDIENTE) {
            throw ApiException.conflict("La donacion no esta pendiente.");
        }
        donacion.setEstado(EstadoDonacion.PAGADA);
        donacion.setFechaPago(Instant.now());
        return DonacionResponse.from(donaciones.save(donacion));
    }

    @Transactional
    public void procesarWebhook(String rawBody, String signature, String timestamp) {
        if (signature == null || timestamp == null || timestamp.isBlank()) {
            throw ApiException.unauthorized("Firma de webhook ausente.");
        }

        long timestampSeconds;
        try {
            timestampSeconds = Long.parseLong(timestamp);
        } catch (NumberFormatException ex) {
            throw ApiException.unauthorized("Timestamp de webhook invalido.");
        }
        long now = Instant.now().getEpochSecond();
        if (Math.abs(now - timestampSeconds) > webhookToleranceSeconds) {
            throw ApiException.unauthorized("Webhook expirado.");
        }

        String expected = "sha256=" + hmacHex(timestamp + "." + rawBody);
        if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                signature.getBytes(StandardCharsets.UTF_8))) {
            throw ApiException.unauthorized("Firma de webhook invalida.");
        }

        WebhookPayload payload;
        try {
            payload = objectMapper.readValue(rawBody, WebhookPayload.class);
        } catch (Exception ex) {
            throw ApiException.badRequest("El payload del webhook no es valido.");
        }
        if (payload.eventId() == null || payload.eventId().isBlank()
                || payload.externalId() == null || payload.externalId().isBlank()
                || payload.estado() == null) {
            throw ApiException.badRequest("El webhook no contiene eventId, externalId o estado.");
        }
        if (eventos.existsByEventId(payload.eventId())) {
            return;
        }
        if (payload.estado() == EstadoDonacion.PENDIENTE) {
            throw ApiException.badRequest("Un webhook no puede devolver una donacion a PENDIENTE.");
        }

        Donacion donacion = donaciones.findByExternalId(payload.externalId())
                .orElseThrow(() -> ApiException.notFound("No existe una donacion con ese externalId."));

        if (payload.monto() != null && payload.monto().compareTo(donacion.getMonto()) != 0) {
            throw ApiException.badRequest("El monto del webhook no coincide con la donacion.");
        }
        if (donacion.getEstado() == payload.estado()) {
            registrarEvento(payload, rawBody);
            return;
        }
        if (donacion.getEstado() != EstadoDonacion.PENDIENTE) {
            throw ApiException.conflict("La donacion ya tiene un estado final.");
        }

        donacion.setEstado(payload.estado());
        donacion.setFechaPago(payload.estado() == EstadoDonacion.PAGADA
                ? (payload.fechaPago() == null ? Instant.now() : payload.fechaPago())
                : null);
        donaciones.save(donacion);
        registrarEvento(payload, rawBody);
    }

    private void registrarEvento(WebhookPayload payload, String rawBody) {
        WebhookEvent event = new WebhookEvent();
        event.setEventId(payload.eventId());
        event.setExternalId(payload.externalId());
        event.setEstado(payload.estado());
        event.setPayload(rawBody.length() > 10000 ? rawBody.substring(0, 10000) : rawBody);
        eventos.save(event);
    }

    private Donacion require(Long id) {
        return donaciones.findById(id)
                .orElseThrow(() -> ApiException.notFound("La donacion no existe."));
    }

    private Donacion requireVisible(Long id, Jwt jwt) {
        Donacion donacion = require(id);
        if (!JwtSupport.canViewAll(jwt) && !donacion.getUserId().equals(JwtSupport.userId(jwt))) {
            throw ApiException.forbidden("No puedes acceder a una donacion de otro usuario.");
        }
        return donacion;
    }

    private String hmacHex(String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(webhookSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("No fue posible calcular la firma del webhook.", ex);
        }
    }
}
