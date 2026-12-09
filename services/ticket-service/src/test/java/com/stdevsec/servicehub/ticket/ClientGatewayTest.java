package com.stdevsec.servicehub.ticket;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.ResponseCreator;
import org.springframework.web.client.RestClient;

class ClientGatewayTest {

    @Test
    void unClienteActivoPasa() {
        var gateway = respondingWith(withSuccess("{\"id\":1,\"active\":true}", MediaType.APPLICATION_JSON));
        assertDoesNotThrow(() -> gateway.requireActive(1L, "token"));
    }

    @Test
    void unClienteInactivoOInexistenteResponde422() {
        assertStatus(HttpStatus.UNPROCESSABLE_CONTENT,
                withSuccess("{\"id\":1,\"active\":false}", MediaType.APPLICATION_JSON));
        assertStatus(HttpStatus.UNPROCESSABLE_CONTENT, withStatus(HttpStatus.NOT_FOUND));
    }

    @Test
    void siClientServiceFallaResponde503() {
        assertStatus(HttpStatus.SERVICE_UNAVAILABLE, withStatus(HttpStatus.INTERNAL_SERVER_ERROR));
    }

    private static void assertStatus(HttpStatus expected, ResponseCreator response) {
        var gateway = respondingWith(response);
        var exception = assertThrows(ApiException.class, () -> gateway.requireActive(1L, "token"));
        assertThat(exception.getStatus()).isEqualTo(expected);
    }

    private static ClientGateway respondingWith(ResponseCreator response) {
        var builder = RestClient.builder();
        MockRestServiceServer.bindTo(builder).build()
                .expect(requestTo("http://clients/api/v1/clients/1"))
                .andExpect(header("Authorization", "Bearer token"))
                .andRespond(response);
        return new ClientGateway(builder, "http://clients");
    }
}
