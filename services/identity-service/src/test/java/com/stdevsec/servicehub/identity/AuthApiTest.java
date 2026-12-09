package com.stdevsec.servicehub.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest(properties = "app.demo-password=" + AuthApiTest.PASSWORD)
@AutoConfigureMockMvc
@ActiveProfiles("demo")
@Import(TestcontainersConfiguration.class)
class AuthApiTest {

    static final String PASSWORD = "solo-para-pruebas";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private TokenService tokens;

    @Autowired
    private UserRepository users;

    @Autowired
    private RSAKey key;

    @Test
    void conDatosCorrectosEntregaUnToken() throws Exception {
        login("Lupita@Example.com", PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.role").value("CUSTOMER"))
                .andExpect(jsonPath("$.clientId").value(1));
    }

    @Test
    void elTokenLlevaFirmaRolYCliente() throws Exception {
        var user = users.findByEmailAndActiveTrue("lupita@example.com").orElseThrow();
        var token = SignedJWT.parse(tokens.issueFor(user).accessToken());

        assertThat(token.verify(new RSASSAVerifier(key.toPublicJWK()))).isTrue();
        assertThat(token.getJWTClaimsSet().getStringClaim("role")).isEqualTo("CUSTOMER");
        assertThat(token.getJWTClaimsSet().getLongClaim("clientId")).isEqualTo(1);
        assertThat(token.getJWTClaimsSet().getExpirationTime()).isInTheFuture();
    }

    @Test
    void correoYContrasenaIncorrectosRespondenIgual() throws Exception {
        for (var email : new String[] {"lupita@example.com", "nadie@example.com"}) {
            login(email, "incorrecta")
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.detail").value("Correo o contraseña incorrectos."));
        }
    }

    @Test
    void sinDatosExplicaCadaCampo() throws Exception {
        login("", "")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").value("Escribe tu correo"))
                .andExpect(jsonPath("$.errors.password").value("Escribe tu contraseña"));
    }

    @Test
    void publicaSoloLaLlavePublica() throws Exception {
        mvc.perform(get("/.well-known/jwks.json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.keys[0].n").isNotEmpty())
                .andExpect(jsonPath("$.keys[0].d").doesNotExist());
    }

    @Test
    void loDemasEstaCerrado() throws Exception {
        mvc.perform(get("/api/v1/users")).andExpect(status().isForbidden());
    }

    private ResultActions login(String email, String password) throws Exception {
        return mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password)));
    }
}
