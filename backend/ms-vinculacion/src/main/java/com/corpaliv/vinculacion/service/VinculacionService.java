package com.corpaliv.vinculacion.service;

import com.corpaliv.common.security.JwtSupport;
import com.corpaliv.common.web.ApiException;
import com.corpaliv.vinculacion.dto.VinculacionDtos.EstadoRequest;
import com.corpaliv.vinculacion.dto.VinculacionDtos.HistorialResponse;
import com.corpaliv.vinculacion.dto.VinculacionDtos.SolicitudRequest;
import com.corpaliv.vinculacion.dto.VinculacionDtos.SolicitudResponse;
import com.corpaliv.vinculacion.dto.VinculacionDtos.TipoResponse;
import com.corpaliv.vinculacion.model.EstadoSolicitud;
import com.corpaliv.vinculacion.model.HistorialSolicitud;
import com.corpaliv.vinculacion.model.SolicitudColaboracion;
import com.corpaliv.vinculacion.model.TipoColaboracion;
import com.corpaliv.vinculacion.repository.HistorialSolicitudRepository;
import com.corpaliv.vinculacion.repository.SolicitudColaboracionRepository;
import com.corpaliv.vinculacion.repository.TipoColaboracionRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class VinculacionService {

    private static final Map<EstadoSolicitud, Set<EstadoSolicitud>> TRANSICIONES = new EnumMap<>(EstadoSolicitud.class);

    static {
        TRANSICIONES.put(EstadoSolicitud.RECIBIDA,
                EnumSet.of(EstadoSolicitud.EN_REVISION, EstadoSolicitud.CONTACTADO,
                        EstadoSolicitud.DESCARTADO, EstadoSolicitud.CANCELADA));
        TRANSICIONES.put(EstadoSolicitud.EN_REVISION,
                EnumSet.of(EstadoSolicitud.CONTACTADO, EstadoSolicitud.CONCRETADO,
                        EstadoSolicitud.DESCARTADO, EstadoSolicitud.CANCELADA));
        TRANSICIONES.put(EstadoSolicitud.CONTACTADO,
                EnumSet.of(EstadoSolicitud.CONCRETADO, EstadoSolicitud.DESCARTADO,
                        EstadoSolicitud.CANCELADA));
        TRANSICIONES.put(EstadoSolicitud.CONCRETADO, EnumSet.noneOf(EstadoSolicitud.class));
        TRANSICIONES.put(EstadoSolicitud.DESCARTADO, EnumSet.noneOf(EstadoSolicitud.class));
        TRANSICIONES.put(EstadoSolicitud.CANCELADA, EnumSet.noneOf(EstadoSolicitud.class));
    }

    private final SolicitudColaboracionRepository solicitudes;
    private final TipoColaboracionRepository tipos;
    private final HistorialSolicitudRepository historial;

    public VinculacionService(SolicitudColaboracionRepository solicitudes,
                              TipoColaboracionRepository tipos,
                              HistorialSolicitudRepository historial) {
        this.solicitudes = solicitudes;
        this.tipos = tipos;
        this.historial = historial;
    }

    @Transactional(readOnly = true)
    public List<TipoResponse> listarTipos() {
        return tipos.findByActivoTrueOrderByNombreAsc().stream()
                .map(TipoResponse::from)
                .toList();
    }

    @Transactional
    public SolicitudResponse crear(Jwt jwt, SolicitudRequest request) {
        String email = blankToNull(request.email());
        String telefono = blankToNull(request.telefono());
        if (email == null && telefono == null) {
            throw ApiException.badRequest("Debes informar al menos un correo o un telefono de contacto.");
        }

        TipoColaboracion tipo = tipos.findById(request.tipoColaboracionId())
                .filter(TipoColaboracion::isActivo)
                .orElseThrow(() -> ApiException.badRequest("El tipo de colaboracion no existe o no esta activo."));

        SolicitudColaboracion solicitud = new SolicitudColaboracion();
        solicitud.setUserId(JwtSupport.userId(jwt));
        solicitud.setNombreContacto(request.nombreContacto().trim());
        solicitud.setOrganizacion(blankToNull(request.organizacion()));
        solicitud.setEmail(email);
        solicitud.setTelefono(telefono);
        solicitud.setTipoColaboracion(tipo);
        solicitud.setProgramaId(request.programaId());
        solicitud.setProductoId(request.productoId());
        solicitud.setMensaje(request.mensaje().trim());
        solicitud.setAceptaPrivacidad(request.aceptaPrivacidad());
        solicitud.setEstado(EstadoSolicitud.RECIBIDA);
        solicitud = solicitudes.save(solicitud);

        registrarHistorial(solicitud, null, EstadoSolicitud.RECIBIDA, "Solicitud recibida.", null, null);
        return SolicitudResponse.from(solicitud);
    }

    @Transactional(readOnly = true)
    public List<SolicitudResponse> listarMias(Jwt jwt) {
        return solicitudes.findByUserIdOrderByFechaCreacionDesc(JwtSupport.userId(jwt)).stream()
                .map(SolicitudResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SolicitudResponse> listarTodas(EstadoSolicitud estado) {
        List<SolicitudColaboracion> result = estado == null
                ? solicitudes.findAllByOrderByFechaCreacionDesc()
                : solicitudes.findByEstadoOrderByFechaCreacionDesc(estado);
        return result.stream().map(SolicitudResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public SolicitudResponse obtener(Long id, Jwt jwt) {
        return SolicitudResponse.from(requireVisible(id, jwt));
    }

    @Transactional(readOnly = true)
    public List<HistorialResponse> historial(Long id, Jwt jwt) {
        requireVisible(id, jwt);
        return historial.findBySolicitudIdOrderByFechaCambioAsc(id).stream()
                .map(HistorialResponse::from)
                .toList();
    }

    @Transactional
    public SolicitudResponse cambiarEstado(Long id, Jwt jwt, EstadoRequest request) {
        SolicitudColaboracion solicitud = solicitudes.findById(id)
                .orElseThrow(() -> ApiException.notFound("La solicitud no existe."));

        EstadoSolicitud anterior = solicitud.getEstado();
        EstadoSolicitud nuevo = request.estado();
        if (anterior == nuevo) {
            throw ApiException.badRequest("La solicitud ya esta en estado " + nuevo + ".");
        }
        if (!TRANSICIONES.getOrDefault(anterior, Set.of()).contains(nuevo)) {
            throw ApiException.badRequest("No se puede pasar de " + anterior + " a " + nuevo + ".");
        }

        solicitud.setEstado(nuevo);
        solicitudes.save(solicitud);
        registrarHistorial(solicitud, anterior, nuevo, blankToNull(request.observacion()),
                JwtSupport.userId(jwt), JwtSupport.email(jwt));
        return SolicitudResponse.from(solicitud);
    }

    @Transactional
    public void eliminar(Long id) {
        SolicitudColaboracion solicitud = solicitudes.findById(id)
                .orElseThrow(() -> ApiException.notFound("La solicitud no existe."));
        historial.deleteBySolicitudId(id);
        solicitudes.delete(solicitud);
    }

    private SolicitudColaboracion requireVisible(Long id, Jwt jwt) {
        SolicitudColaboracion solicitud = solicitudes.findById(id)
                .orElseThrow(() -> ApiException.notFound("La solicitud no existe."));
        if (!JwtSupport.canViewAll(jwt) && !solicitud.getUserId().equals(JwtSupport.userId(jwt))) {
            throw ApiException.forbidden("No puedes acceder a una solicitud de otro usuario.");
        }
        return solicitud;
    }

    private void registrarHistorial(SolicitudColaboracion solicitud,
                                    EstadoSolicitud anterior,
                                    EstadoSolicitud nuevo,
                                    String observacion,
                                    Long gestorId,
                                    String gestorEmail) {
        HistorialSolicitud entry = new HistorialSolicitud();
        entry.setSolicitud(solicitud);
        entry.setEstadoAnterior(anterior);
        entry.setEstadoNuevo(nuevo);
        entry.setObservacion(observacion);
        entry.setUsuarioGestorId(gestorId);
        entry.setUsuarioGestorEmail(gestorEmail);
        historial.save(entry);
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
