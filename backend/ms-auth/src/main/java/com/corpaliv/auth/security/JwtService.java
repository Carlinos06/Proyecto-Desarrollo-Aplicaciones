package com.corpaliv.auth.security;

import com.corpaliv.auth.config.JwtProperties;
import com.corpaliv.auth.model.User;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class JwtService {

    private final JwtProperties properties;
    private final RsaKeyService keys;
    private final JwtEncoder encoder;

    public JwtService(JwtProperties properties, RsaKeyService keys) {
        this.properties = properties;
        this.keys = keys;
        this.encoder = new NimbusJwtEncoder(new ImmutableJWKSet<>(keys.getPrivateJwkSet()));
    }

    public String generateAccessToken(User user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(properties.issuer())
                .subject(String.valueOf(user.getId()))
                .audience(List.of(properties.audience()))
                .issuedAt(now)
                .expiresAt(now.plusSeconds(properties.accessTokenSeconds()))
                .id(UUID.randomUUID().toString())
                .claim("email", user.getEmail())
                .claim("nombre", user.getNombre())
                .claim("roles", List.of(user.getRol().name()))
                .build();

        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256)
                .keyId(keys.getKid())
                .build();

        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public long accessTokenSeconds() {
        return properties.accessTokenSeconds();
    }
}
