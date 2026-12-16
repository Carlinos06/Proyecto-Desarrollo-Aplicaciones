package com.corpaliv.vinculacion;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class VinculacionFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void tiposEsPublico() throws Exception {
        mockMvc.perform(get("/vinculaciones/tipos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].codigo").isNotEmpty());
    }

    @Test
    void crearSinTokenDevuelve401() throws Exception {
        mockMvc.perform(post("/vinculaciones/solicitudes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(solicitudJson()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void usuarioCreaYGestorCambiaEstado() throws Exception {
        MvcResult created = mockMvc.perform(post("/vinculaciones/solicitudes")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))
                                .jwt(jwt -> jwt.subject("5")
                                        .claim("email", "usuario@corpaliv.cl")
                                        .claim("roles", List.of("USER"))))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(solicitudJson()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("RECIBIDA"))
                .andReturn();

        JsonNode json = objectMapper.readTree(created.getResponse().getContentAsString());
        long id = json.get("id").asLong();

        mockMvc.perform(get("/vinculaciones/solicitudes")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))
                                .jwt(jwt -> jwt.subject("5").claim("roles", List.of("USER")))))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/vinculaciones/solicitudes")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_GESTOR"))
                                .jwt(jwt -> jwt.subject("2").claim("roles", List.of("GESTOR")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        mockMvc.perform(patch("/vinculaciones/solicitudes/" + id + "/estado")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_GESTOR"))
                                .jwt(jwt -> jwt.subject("2")
                                        .claim("email", "gestor@corpaliv.cl")
                                        .claim("roles", List.of("GESTOR"))))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"estado":"EN_REVISION","observacion":"Se inicia revision."}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("EN_REVISION"));

        mockMvc.perform(get("/vinculaciones/solicitudes/" + id)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))
                                .jwt(jwt -> jwt.subject("6").claim("roles", List.of("USER")))))
                .andExpect(status().isForbidden());
    }

    @Test
    void auditorSoloPuedeLeerYNoModificar() throws Exception {
        MvcResult created = mockMvc.perform(post("/vinculaciones/solicitudes")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))
                                .jwt(jwt -> jwt.subject("5")
                                        .claim("email", "usuario@corpaliv.cl")
                                        .claim("roles", List.of("USER"))))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(solicitudJson()))
                .andExpect(status().isCreated())
                .andReturn();
        long id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        // AUDITOR (cuarto rol): puede listar y consultar cualquier solicitud.
        mockMvc.perform(get("/vinculaciones/solicitudes")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_AUDITOR"))
                                .jwt(jwt -> jwt.subject("4").claim("roles", List.of("AUDITOR")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        mockMvc.perform(get("/vinculaciones/solicitudes/" + id)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_AUDITOR"))
                                .jwt(jwt -> jwt.subject("4").claim("roles", List.of("AUDITOR")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));

        // ...pero no puede cambiar estado ni eliminar.
        mockMvc.perform(patch("/vinculaciones/solicitudes/" + id + "/estado")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_AUDITOR"))
                                .jwt(jwt -> jwt.subject("4")
                                        .claim("email", "auditor@corpaliv.cl")
                                        .claim("roles", List.of("AUDITOR"))))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"estado":"EN_REVISION","observacion":"No autorizado."}
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/vinculaciones/solicitudes/" + id)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_AUDITOR"))
                                .jwt(jwt -> jwt.subject("4").claim("roles", List.of("AUDITOR")))))
                .andExpect(status().isForbidden());
    }

    @Test
    void gestorNoPuedeEliminarYAdminSi() throws Exception {
        MvcResult created = mockMvc.perform(post("/vinculaciones/solicitudes")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))
                                .jwt(jwt -> jwt.subject("5")
                                        .claim("email", "usuario@corpaliv.cl")
                                        .claim("roles", List.of("USER"))))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(solicitudJson()))
                .andExpect(status().isCreated())
                .andReturn();
        long id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(delete("/vinculaciones/solicitudes/" + id)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_GESTOR"))
                                .jwt(jwt -> jwt.subject("2").claim("roles", List.of("GESTOR")))))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/vinculaciones/solicitudes/" + id)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))
                                .jwt(jwt -> jwt.subject("1").claim("roles", List.of("ADMIN")))))
                .andExpect(status().isNoContent());
    }

    private String solicitudJson() {
        return """
                {
                  "nombreContacto": "Maria Demo",
                  "organizacion": "Empresa Demo",
                  "email": "maria@example.com",
                  "telefono": "912345678",
                  "tipoColaboracionId": 1,
                  "mensaje": "Quiero colaborar con un voluntariado.",
                  "aceptaPrivacidad": true
                }
                """;
    }
}
