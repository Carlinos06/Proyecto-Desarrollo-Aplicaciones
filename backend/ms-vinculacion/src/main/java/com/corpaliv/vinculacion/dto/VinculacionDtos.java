package com.corpaliv.vinculacion.dto;

import com.corpaliv.vinculacion.model.EstadoSolicitud;
import com.corpaliv.vinculacion.model.HistorialSolicitud;
import com.corpaliv.vinculacion.model.SolicitudColaboracion;
import com.corpaliv.vinculacion.model.TipoColaboracion;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class VinculacionDtos {

    private VinculacionDtos() {
    }

    public record SolicitudRequest(
            @NotBlank(message = "El nombre de contacto es obligatorio.")
            @Size(max = 120)
            String nombreContacto,

            @Size(max = 160)
            String organizacion,

            @Email(message = "El correo no tiene un formato valido.")
            @Size(max = 180)
            String email,

            @Pattern(regexp = "^$|^[0-9+\\- ]{8,20}$", message = "El telefono no tiene un formato valido.")
            String telefono,

            @NotNull(message = "El tipo de colaboracion es obligatorio.")
            Long tipoColaboracionId,

            Long programaId,
            Long productoId,

            @NotBlank(message = "El mensaje es obligatorio.")
            @Size(max = 2000, message = "El mensaje no puede superar los 2000 caracteres.")
            String mensaje,

            @AssertTrue(message = "Debes aceptar la politica de privacidad.")
            boolean aceptaPrivacidad
    ) {
    }

    public record EstadoRequest(
            @NotNull(message = "El estado es obligatorio.")
            EstadoSolicitud estado,

            @Size(max = 1500, message = "La observacion no puede superar los 1500 caracteres.")
            String observacion
    ) {
    }

    public record TipoResponse(
            Long id,
            String codigo,
            String nombre,
            String descripcion
    ) {
        public static TipoResponse from(TipoColaboracion tipo) {
            return new TipoResponse(tipo.getId(), tipo.getCodigo(), tipo.getNombre(), tipo.getDescripcion());
        }
    }

    public record SolicitudResponse(
            Long id,
            Long userId,
            String nombreContacto,
            String organizacion,
            String email,
            String telefono,
            TipoResponse tipoColaboracion,
            Long programaId,
            Long productoId,
            String mensaje,
            boolean aceptaPrivacidad,
            EstadoSolicitud estado,
            Instant fechaCreacion,
            Instant fechaActualizacion
    ) {
        public static SolicitudResponse from(SolicitudColaboracion solicitud) {
            return new SolicitudResponse(
                    solicitud.getId(),
                    solicitud.getUserId(),
                    solicitud.getNombreContacto(),
                    solicitud.getOrganizacion(),
                    solicitud.getEmail(),
                    solicitud.getTelefono(),
                    TipoResponse.from(solicitud.getTipoColaboracion()),
                    solicitud.getProgramaId(),
                    solicitud.getProductoId(),
                    solicitud.getMensaje(),
                    solicitud.isAceptaPrivacidad(),
                    solicitud.getEstado(),
                    solicitud.getFechaCreacion(),
                    solicitud.getFechaActualizacion()
            );
        }
    }

    public record HistorialResponse(
            Long id,
            EstadoSolicitud estadoAnterior,
            EstadoSolicitud estadoNuevo,
            String observacion,
            Long usuarioGestorId,
            String usuarioGestorEmail,
            Instant fechaCambio
    ) {
        public static HistorialResponse from(HistorialSolicitud historial) {
            return new HistorialResponse(
                    historial.getId(),
                    historial.getEstadoAnterior(),
                    historial.getEstadoNuevo(),
                    historial.getObservacion(),
                    historial.getUsuarioGestorId(),
                    historial.getUsuarioGestorEmail(),
                    historial.getFechaCambio()
            );
        }
    }
}
