package com.corpaliv.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GatewayApplicationTests {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void healthEsPublico() {
        webTestClient.get()
                .uri("/actuator/health")
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void vinculacionSinTokenDevuelve401() {
        webTestClient.get()
                .uri("/vinculaciones/solicitudes")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void contenidoPublicoSinTokenNoEsBloqueadoPorElGateway() {
        webTestClient.get()
                .uri("/contenidos/public/programas")
                .exchange()
                // Sin el microservicio levantado el gateway falla al enrutar (5xx),
                // pero la peticion no debe ser rechazada con 401 por seguridad.
                .expectStatus().is5xxServerError();
    }
}
