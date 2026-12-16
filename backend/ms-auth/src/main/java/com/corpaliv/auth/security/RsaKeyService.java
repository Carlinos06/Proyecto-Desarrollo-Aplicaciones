package com.corpaliv.auth.security;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import org.springframework.stereotype.Service;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.UUID;

/**
 * Genera el par RSA al iniciar ms-auth y publica solo la clave publica via JWKS.
 * En produccion conviene cargar la clave desde un keystore o secreto externo.
 */
@Service
public class RsaKeyService {

    private final RSAPublicKey publicKey;
    private final RSAPrivateKey privateKey;
    private final String kid;
    private final JWKSet privateJwkSet;
    private final JWKSet publicJwkSet;

    public RsaKeyService() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            KeyPair pair = generator.generateKeyPair();
            this.publicKey = (RSAPublicKey) pair.getPublic();
            this.privateKey = (RSAPrivateKey) pair.getPrivate();
            this.kid = UUID.randomUUID().toString();

            RSAKey publicRsaKey = new RSAKey.Builder(publicKey)
                    .keyID(kid)
                    .keyUse(KeyUse.SIGNATURE)
                    .algorithm(JWSAlgorithm.RS256)
                    .build();

            RSAKey privateRsaKey = new RSAKey.Builder(publicKey)
                    .privateKey(privateKey)
                    .keyID(kid)
                    .keyUse(KeyUse.SIGNATURE)
                    .algorithm(JWSAlgorithm.RS256)
                    .build();

            this.publicJwkSet = new JWKSet(publicRsaKey);
            this.privateJwkSet = new JWKSet(privateRsaKey);
        } catch (Exception ex) {
            throw new IllegalStateException("No fue posible generar el par de claves RSA.", ex);
        }
    }

    public RSAPublicKey getPublicKey() {
        return publicKey;
    }

    public RSAPrivateKey getPrivateKey() {
        return privateKey;
    }

    public String getKid() {
        return kid;
    }

    public JWKSet getPrivateJwkSet() {
        return privateJwkSet;
    }

    public JWKSet getPublicJwkSet() {
        return publicJwkSet;
    }
}
