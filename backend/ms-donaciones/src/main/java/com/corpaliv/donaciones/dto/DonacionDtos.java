package com.corpaliv.donaciones.dto;

import com.corpaliv.donaciones.model.Donacion;
import com.corpaliv.donaciones.model.EstadoDonacion;
import com.corpaliv.donaciones.model.MedioPago;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;

public final class DonacionDtos {

    private DonacionDtos() {
    }

    public record DonacionRequest(
            @NotBlank(message = "El nombre del donante es obligatorio.")
            @Size(max = 120)
            String nombreDonante,

            @NotBlank(message = "El correo es obligatorio.")
            @Email(message = "El correo no tiene un formato valido.")
            @Size(max = 180)
            String email,

            @NotBlank(message = "El RUT es obligatorio.")
            @Size(max = 20)
            String rut,

            @NotNull(message = "El monto es obligatorio.")
            @DecimalMin(value = "1.0", message = "El monto debe ser mayor a cero.")
            @Digits(integer = 9, fraction = 0, message = "El monto debe ser un numero entero.")
            BigDecimal monto,

            @NotNull(message = "El medio de pago es obligatorio.")
            MedioPago medioPago,

            @Size(max = 500)
            String mensaje,

            @AssertTrue(message = "Debes aceptar los terminos de la donacion.")
            boolean aceptaTerminos
    ) {
    }

    public record DonacionResponse(
            Long id,
            Long userId,
            String nombreDonante,
            String email,
            String rut,
            BigDecimal monto,
            String moneda,
            MedioPago medioPago,
            EstadoDonacion estado,
            String externalId,
            String checkoutUrl,
            String mensaje,
            Instant fechaCreacion,
            Instant fechaPago
    ) {
        public static DonacionResponse from(Donacion donacion) {
            return new DonacionResponse(
                    donacion.getId(),
                    donacion.getUserId(),
                    donacion.getNombreDonante(),
                    donacion.getEmail(),
                    donacion.getRut(),
                    donacion.getMonto(),
                    donacion.getMoneda(),
                    donacion.getMedioPago(),
                    donacion.getEstado(),
                    donacion.getExternalId(),
                    donacion.getCheckoutUrl(),
                    donacion.getMensaje(),
                    donacion.getFechaCreacion(),
                    donacion.getFechaPago()
            );
        }
    }

    public record WebhookPayload(
            @NotBlank(message = "eventId es obligatorio.")
            String eventId,

            @NotBlank(message = "externalId es obligatorio.")
            String externalId,

            @NotNull(message = "estado es obligatorio.")
            EstadoDonacion estado,

            BigDecimal monto,

            Instant fechaPago
    ) {
    }

    public record ResumenResponse(
            BigDecimal totalRecaudado,
            long donacionesPagadas,
            long donacionesPendientes
    ) {
    }
}
