package com.stdevsec.servicehub.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Size;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

/** Usa los clientes ficticios 1 y 2 del perfil "demo". Cada prueba deshace sus cambios. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
@Transactional
@Import(TestcontainersConfiguration.class)
class ClientApiTest {

    private static final String URL = "/api/v1/clients";

    @Autowired
    private MockMvc mvc;

    @Test
    void sinTokenResponde401() throws Exception {
        mvc.perform(get(URL)).andExpect(status().isUnauthorized());
    }

    @Test
    void elPersonalCreaYEdita() throws Exception {
        mvc.perform(post(URL).with(agent()).contentType(MediaType.APPLICATION_JSON)
                        .content(json("Taller Luna", "LUNA@example.com")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.contactEmail").value("luna@example.com"));
        mvc.perform(put(URL + "/1").with(agent()).contentType(MediaType.APPLICATION_JSON)
                        .content(json("Fonda Nueva", "lupita@example.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Fonda Nueva"));
    }

    @Test
    void unCorreoRepetidoResponde409() throws Exception {
        mvc.perform(post(URL).with(agent()).contentType(MediaType.APPLICATION_JSON)
                        .content(json("Otra fonda", "lupita@example.com")))
                .andExpect(status().isConflict());
    }

    @Test
    void sinNombreResponde400() throws Exception {
        mvc.perform(post(URL).with(agent()).contentType(MediaType.APPLICATION_JSON)
                        .content(json(" ", "nuevo@example.com")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("Escribe el nombre"));
    }

    @Test
    void unClienteSoloVeSusDatos() throws Exception {
        mvc.perform(get(URL + "/1").with(customer(1L))).andExpect(status().isOk());
        mvc.perform(get(URL + "/2").with(customer(1L))).andExpect(status().isForbidden());
        mvc.perform(get(URL).with(customer(1L))).andExpect(status().isForbidden());
        mvc.perform(delete(URL + "/1").with(customer(1L))).andExpect(status().isForbidden());
    }

    @Test
    void eliminarSoloDesactiva() throws Exception {
        mvc.perform(delete(URL + "/2").with(agent())).andExpect(status().isNoContent());
        mvc.perform(get(URL + "/2").with(agent())).andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void losLimitesDeLaApiCoincidenConLaBase() throws Exception {
        for (var field : ClientRequest.class.getDeclaredFields()) {
            var column = Client.class.getDeclaredField(field.getName()).getAnnotation(Column.class);
            assertThat(field.getAnnotation(Size.class).max()).as(field.getName()).isEqualTo(column.length());
        }
    }

    private static String json(String name, String email) {
        return "{\"name\":\"%s\",\"contactEmail\":\"%s\"}".formatted(name, email);
    }

    private static RequestPostProcessor agent() {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_AGENT"));
    }

    private static RequestPostProcessor customer(Long clientId) {
        return jwt().jwt(token -> token.claim("clientId", clientId))
                .authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER"));
    }
}
