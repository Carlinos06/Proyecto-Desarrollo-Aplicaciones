package com.corpaliv.contenidos;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ContenidoSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contenidoPublicoEsAccesibleSinToken() throws Exception {
        mockMvc.perform(get("/contenidos/public/programas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].nombre").isNotEmpty());
    }

    @Test
    void crearContenidoSinTokenDevuelve401() throws Exception {
        mockMvc.perform(post("/contenidos/admin/programas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(programaJson()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void crearContenidoConRolUserDevuelve403() throws Exception {
        mockMvc.perform(post("/contenidos/admin/programas")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))
                                .jwt(jwt -> jwt.subject("1").claim("roles", List.of("USER"))))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(programaJson()))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminPuedeCrearContenido() throws Exception {
        mockMvc.perform(post("/contenidos/admin/programas")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))
                                .jwt(jwt -> jwt.subject("1").claim("roles", List.of("ADMIN"))))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(programaJson()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Programa de prueba"));
    }

    private String programaJson() {
        return """
                {
                  "nombre": "Programa de prueba",
                  "resumen": "Resumen de prueba",
                  "descripcion": "Descripcion de prueba",
                  "estadoPublicacion": "PUBLICADO"
                }
                """;
    }
}
