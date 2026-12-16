package com.corpaliv.donaciones.controller;

import com.corpaliv.donaciones.dto.DonacionDtos.DonacionRequest;
import com.corpaliv.donaciones.dto.DonacionDtos.DonacionResponse;
import com.corpaliv.donaciones.dto.DonacionDtos.ResumenResponse;
import com.corpaliv.donaciones.model.EstadoDonacion;
import com.corpaliv.donaciones.service.DonacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/donaciones")
public class DonacionController {

    private final DonacionService service;

    public DonacionController(DonacionService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DonacionResponse crear(@AuthenticationPrincipal Jwt jwt,
                                  @Valid @RequestBody DonacionRequest request) {
        return service.crear(jwt, request);
    }

    @GetMapping("/mis")
    public List<DonacionResponse> misDonaciones(@AuthenticationPrincipal Jwt jwt) {
        return service.listarMias(jwt);
    }

    @GetMapping
    public List<DonacionResponse> listar(@RequestParam(required = false) EstadoDonacion estado) {
        return service.listarTodas(estado);
    }

    @GetMapping("/resumen")
    public ResumenResponse resumen() {
        return service.resumen();
    }

    @GetMapping("/{id}")
    public DonacionResponse obtener(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return service.obtener(id, jwt);
    }

    @PostMapping("/{id}/simular-pago")
    public DonacionResponse simularPago(@PathVariable Long id) {
        return service.simularPago(id);
    }

    @PostMapping(value = "/webhook", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, String> webhook(@RequestBody String rawBody,
                                       @RequestHeader(value = "X-Corpaliv-Signature", required = false) String signature,
                                       @RequestHeader(value = "X-Corpaliv-Timestamp", required = false) String timestamp) {
        service.procesarWebhook(rawBody, signature, timestamp);
        return Map.of("status", "ok");
    }
}
