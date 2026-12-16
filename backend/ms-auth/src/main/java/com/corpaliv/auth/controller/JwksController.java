package com.corpaliv.auth.controller;

import com.corpaliv.auth.security.RsaKeyService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
public class JwksController {

    private final RsaKeyService keys;

    public JwksController(RsaKeyService keys) {
        this.keys = keys;
    }

    @GetMapping({"/.well-known/jwks.json", "/auth/jwks.json"})
    public ResponseEntity<Map<String, Object>> jwks() {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(5, TimeUnit.MINUTES).cachePublic())
                .body(keys.getPublicJwkSet().toJSONObject());
    }
}
