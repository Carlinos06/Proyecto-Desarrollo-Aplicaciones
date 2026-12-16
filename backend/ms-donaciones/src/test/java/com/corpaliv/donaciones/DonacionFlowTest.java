package com.corpaliv.donaciones;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DonacionFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${app.donaciones.webhook-secret}")
    private String webhookSecret;

    @Test
    void crearSinTokenDevuelve401() throws Exception {
        mockMvc.perform(post("/donaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(donacionJson()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void donacionYWebhookFirmado() throws Exception {
        MvcResult created = mockMvc.perform(post("/donaciones")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))
                                .jwt(jwt -> jwt.subject("5").claim("roles", List.of("USER"))))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(donacionJson()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.checkoutUrl").isNotEmpty())
                .andReturn();

        JsonNode json = objectMapper.readTree(created.getResponse().getContentAsString());
        long id = json.get("id").asLong();
        String externalId = json.get("externalId").asText();

        String timestamp = String.valueOf(Instant.now().getEpochSecond());
        String payload = """
                {"eventId":"evt-%d","externalId":"%s","estado":"PAGADA","monto":10000}
                """.formatted(System.nanoTime(), externalId).trim();
        String signature = "sha256=" + hmac(timestamp + "." + payload);

        mockMvc.perform(post("/donaciones/webhook")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Corpaliv-Signature", signature)
                        .header("X-Corpaliv-Timestamp", timestamp)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));

        mockMvc.perform(get("/donaciones/" + id)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))
                                .jwt(jwt -> jwt.subject("5").claim("roles", List.of("USER")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PAGADA"));
    }

    @Test
    void firmaInvalidaDevuelve401() throws Exception {
        String timestamp = String.valueOf(Instant.now().getEpochSecond());
        String payload = """
                {"eventId":"evt-invalid","externalId":"no-existe","estado":"PAGADA","monto":10000}
                """.trim();

        mockMvc.perform(post("/donaciones/webhook")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("X-Corpaliv-Signature", "sha256=invalida")
                        .header("X-Corpaliv-Timestamp", timestamp)
                        .content(payload))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void usuarioNoPuedeVerTodasLasDonaciones() throws Exception {
        mockMvc.perform(get("/donaciones")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))
                                .jwt(jwt -> jwt.subject("5").claim("roles", List.of("USER")))))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/donaciones")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))
                                .jwt(jwt -> jwt.subject("1").claim("roles", List.of("ADMIN")))))
                .andExpect(status().isOk());
    }

    private String donacionJson() {
        return """
                {
                  "nombreDonante": "Donante Demo",
                  "email": "donante@example.com",
                  "rut": "11111111-1",
                  "monto": 10000,
                  "medioPago": "TRANSBANK",
                  "mensaje": "Aporte de prueba",
                  "aceptaTerminos": true
                }
                """;
    }

    private String hmac(String value) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(webhookSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return HexFormat.of().formatHex(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
    }
}
