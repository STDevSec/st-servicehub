package com.stdevsec.servicehub.ticket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

/** Base de datos real; Client Service simulado. Cada prueba deshace sus cambios. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Import(TestcontainersConfiguration.class)
class TicketApiTest {

    private static final String URL = "/api/v1/tickets";
    private static final long LUPITA = 1L;
    private static final long SOL = 2L;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private TicketRepository tickets;

    @MockitoBean
    private ClientGateway clients;

    @Test
    void sinTokenResponde401() throws Exception {
        mvc.perform(get(URL)).andExpect(status().isUnauthorized());
    }

    @Test
    void elClienteSaleDelTokenYNoDeLaPeticion() throws Exception {
        mvc.perform(json(post(URL), """
                        {"title":"No funciona mi impresora","description":"No prende","priority":"HIGH","clientId":2}
                        """).with(customer(LUPITA)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.clientId").value(LUPITA));
        verify(clients).requireActive(eq(LUPITA), any());
    }

    @Test
    void sinTituloSeRechazaYNoSeGuarda() throws Exception {
        var before = tickets.count();
        mvc.perform(json(post(URL), "{\"title\":\" \",\"description\":\"x\",\"priority\":\"LOW\"}")
                        .with(customer(LUPITA)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").value("Escribe un título para continuar"));
        assertThat(tickets.count()).isEqualTo(before);
    }

    @Test
    void unTicketAjenoNoSeMuestra() throws Exception {
        var url = URL + "/" + newTicket(SOL).getId();
        mvc.perform(get(url).with(customer(LUPITA))).andExpect(status().isNotFound());
        mvc.perform(get(url + "/comments").with(customer(LUPITA))).andExpect(status().isNotFound());
        mvc.perform(json(post(url + "/comments"), "{\"body\":\"hola\"}").with(customer(LUPITA)))
                .andExpect(status().isNotFound());
        mvc.perform(get(URL).with(customer(LUPITA))).andExpect(jsonPath("$").isEmpty());
        mvc.perform(get(url).with(customer(SOL))).andExpect(status().isOk());
    }

    @Test
    void soloElPersonalAtiendeTickets() throws Exception {
        var url = URL + "/" + newTicket(LUPITA).getId();
        mvc.perform(json(patch(url + "/status"), "{\"status\":\"IN_PROGRESS\"}").with(customer(LUPITA)))
                .andExpect(status().isForbidden());
        mvc.perform(put(url + "/assignee/me").with(customer(LUPITA))).andExpect(status().isForbidden());
        mvc.perform(put(url + "/assignee/me").with(agent()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assigneeId").value(9));
        mvc.perform(json(patch(url + "/status"), "{\"status\":\"IN_PROGRESS\"}").with(agent()))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }

    @Test
    void unCambioDeEstadoInvalidoResponde409() throws Exception {
        var url = URL + "/" + newTicket(LUPITA).getId() + "/status";
        mvc.perform(json(patch(url), "{\"status\":\"CLOSED\"}").with(agent())).andExpect(status().isConflict());
    }

    @Test
    void clienteYSoportePuedenComentar() throws Exception {
        var url = URL + "/" + newTicket(LUPITA).getId() + "/comments";
        mvc.perform(json(post(url), "{\"body\":\"Sigue igual\"}").with(customer(LUPITA)))
                .andExpect(status().isCreated());
        mvc.perform(json(post(url), "{\"body\":\"Voy para allá\"}").with(agent())).andExpect(status().isCreated());
        mvc.perform(get(url).with(customer(LUPITA)))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].authorRole").value("AGENT"));
    }

    @Test
    void losLimitesDeLaApiCoincidenConLaBase() throws Exception {
        assertSameLimit(CreateTicketRequest.class, Ticket.class, "title");
        assertSameLimit(CreateTicketRequest.class, Ticket.class, "description");
        assertSameLimit(CommentRequest.class, TicketComment.class, "body");
    }

    private static void assertSameLimit(Class<?> request, Class<?> entity, String field) throws Exception {
        var api = request.getDeclaredField(field).getAnnotation(Size.class).max();
        var database = entity.getDeclaredField(field).getAnnotation(Column.class).length();
        assertThat(api).as(field).isEqualTo(database);
    }

    private Ticket newTicket(Long clientId) {
        return tickets.save(new Ticket("Título", "Descripción", TicketPriority.LOW, clientId, 5L));
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private static RequestPostProcessor agent() {
        return jwt().jwt(token -> token.subject("9").claim("role", "AGENT"))
                .authorities(new SimpleGrantedAuthority("ROLE_AGENT"));
    }

    private static RequestPostProcessor customer(Long clientId) {
        return jwt().jwt(token -> token.subject("5").claim("role", "CUSTOMER").claim("clientId", clientId))
                .authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER"));
    }
}
