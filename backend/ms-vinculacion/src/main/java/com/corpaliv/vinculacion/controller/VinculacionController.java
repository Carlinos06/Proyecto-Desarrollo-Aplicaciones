package com.corpaliv.vinculacion.controller;

import com.corpaliv.vinculacion.dto.VinculacionDtos.EstadoRequest;
import com.corpaliv.vinculacion.dto.VinculacionDtos.HistorialResponse;
import com.corpaliv.vinculacion.dto.VinculacionDtos.SolicitudRequest;
import com.corpaliv.vinculacion.dto.VinculacionDtos.SolicitudResponse;
import com.corpaliv.vinculacion.dto.VinculacionDtos.TipoResponse;
import com.corpaliv.vinculacion.model.EstadoSolicitud;
import com.corpaliv.vinculacion.service.VinculacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/vinculaciones")
public class VinculacionController {

    private final VinculacionService service;

    public VinculacionController(VinculacionService service) {
        this.service = service;
    }

    @GetMapping("/tipos")
    public List<TipoResponse> tipos() {
        return service.listarTipos();
    }

    @PostMapping("/solicitudes")
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitudResponse crear(@AuthenticationPrincipal Jwt jwt,
                                   @Valid @RequestBody SolicitudRequest request) {
        return service.crear(jwt, request);
    }

    @GetMapping("/solicitudes/mis")
    public List<SolicitudResponse> misSolicitudes(@AuthenticationPrincipal Jwt jwt) {
        return service.listarMias(jwt);
    }

    @GetMapping("/solicitudes")
    public List<SolicitudResponse> listar(@RequestParam(required = false) EstadoSolicitud estado) {
        return service.listarTodas(estado);
    }

    @GetMapping("/solicitudes/{id}")
    public SolicitudResponse obtener(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return service.obtener(id, jwt);
    }

    @GetMapping("/solicitudes/{id}/historial")
    public List<HistorialResponse> historial(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return service.historial(id, jwt);
    }

    @PatchMapping("/solicitudes/{id}/estado")
    public SolicitudResponse cambiarEstado(@AuthenticationPrincipal Jwt jwt,
                                           @PathVariable Long id,
                                           @Valid @RequestBody EstadoRequest request) {
        return service.cambiarEstado(id, jwt, request);
    }

    @DeleteMapping("/solicitudes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
