package Webtech.EinkaufsApp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Prüft den Schutz der API mit echten Token: Nur ein gültiges kommt durch.
@WebMvcTest(ItemController.class)
@Import(SecurityConfig.class)
class SecurityConfigTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JwtEncoder jwtEncoder;
    // Der Controller braucht einen Service, ein Mock reicht
    @MockitoBean
    private ItemService service;

    private String bearer(JwtEncoder encoder, Instant expiresAt) {
        var claims = JwtClaimsSet.builder().subject("lina").expiresAt(expiresAt).build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        return "Bearer " + encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    @Test
    void validTokenShouldReturn200() throws Exception {
        String token = bearer(jwtEncoder, Instant.now().plusSeconds(60));
        mockMvc.perform(get("/items").header("Authorization", token))
                .andExpect(status().isOk());
    }

    @Test
    void missingTokenShouldReturn401() throws Exception {
        // Ohne CORS-Header könnte das Frontend den Status 401 gar nicht lesen
        mockMvc.perform(get("/items").header("Origin", "http://localhost:5173"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }

    @Test
    void expiredTokenShouldReturn401() throws Exception {
        String token = bearer(jwtEncoder, Instant.now().minusSeconds(3600));
        mockMvc.perform(get("/items").header("Authorization", token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenSignedWithOtherKeyShouldReturn401() throws Exception {
        var otherKey = new SecretKeySpec("ein-anderes-geheimnis-mit-32-zeichen".getBytes(), "HmacSHA256");
        var otherEncoder = NimbusJwtEncoder.withSecretKey(otherKey).build();
        String token = bearer(otherEncoder, Instant.now().plusSeconds(60));
        mockMvc.perform(get("/items").header("Authorization", token))
                .andExpect(status().isUnauthorized());
    }
}
