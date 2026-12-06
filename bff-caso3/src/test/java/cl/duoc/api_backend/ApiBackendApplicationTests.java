package cl.duoc.api_backend;

import java.net.URI;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.*;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "microservicio.shipments.url=http://shipments")
@AutoConfigureMockMvc
class ApiBackendApplicationTests {
    @Autowired MockMvc api;
    @MockitoBean JwtDecoder decoder;
    @MockitoBean RestTemplate upstream;

    @BeforeEach
    void tokens() {
        for (String role : List.of("Cliente", "Despachador", "Admin")) {
            when(decoder.decode(role)).thenReturn(Jwt.withTokenValue(role).header("alg", "RS256")
                    .subject("persona").claim("roles", List.of(role))
                    .claim("preferred_username", "yamil+eft@example.org").build());
        }
    }

    @Test
    void clienteSoloRecibeSusPedidosAunqueSoliciteOtroCorreo() throws Exception {
        URI expected = URI.create("http://shipments/api/shipments?email=yamil%2Beft%40example.org");
        when(upstream.exchange(eq(expected), eq(HttpMethod.GET), any(HttpEntity.class), eq(Object.class)))
                .thenReturn(ResponseEntity.ok(List.of()));
        api.perform(get("/api/shipments?email=otro@example.org").header("Authorization", "Bearer Cliente"))
                .andExpect(status().isOk());
        verify(upstream).exchange(eq(expected), eq(HttpMethod.GET), any(HttpEntity.class), eq(Object.class));
    }

    @Test
    void rechazaOperacionesSinPermiso() throws Exception {
        api.perform(get("/api/shipments")).andExpect(status().isUnauthorized());
        api.perform(delete("/api/shipments/1").header("Authorization", "Bearer Despachador")).andExpect(status().isForbidden());
        api.perform(patch("/api/shipments/1/status?status=ACEPTADO").header("Authorization", "Bearer Cliente"))
                .andExpect(status().isForbidden());
        api.perform(post("/api/catalog/services").header("Authorization", "Bearer Cliente"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(upstream);
    }

    @Test
    void administradorPuedeEliminar() throws Exception {
        when(upstream.exchange(eq("http://shipments/api/shipments/1"), eq(HttpMethod.DELETE),
                any(HttpEntity.class), eq(Object.class))).thenReturn(ResponseEntity.noContent().build());
        api.perform(delete("/api/shipments/1").header("Authorization", "Bearer Admin")).andExpect(status().isOk());
    }
}
