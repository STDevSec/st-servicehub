package com.stdevsec.servicehub.ticket;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Le pregunta a Client Service por su API. Nunca lee su base de datos. */
@Component
public class ClientGateway {

    private final RestClient http;

    public ClientGateway(RestClient.Builder builder, @Value("${app.client-service-url}") String url) {
        this.http = builder.baseUrl(url).build();
    }

    /**
     * Comprueba que el cliente exista y esté activo, con el mismo token de quien hace la petición.
     *
     * @throws ApiException 422 si no existe o está inactivo; 503 si Client Service no responde
     */
    public void requireActive(Long clientId, String token) {
        if (!isActive(clientId, token)) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_CONTENT, "El cliente no existe o está inactivo.");
        }
    }

    private boolean isActive(Long clientId, String token) {
        try {
            var client = http.get().uri("/api/v1/clients/{id}", clientId)
                    .headers(headers -> headers.setBearerAuth(token))
                    .retrieve().body(ClientStatus.class);
            return client != null && client.active();
        } catch (HttpClientErrorException.NotFound exception) {
            return false;
        } catch (RestClientException exception) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No pudimos comprobar el cliente. Intenta en unos minutos.");
        }
    }

    /** Del cliente solo interesa si está activo. */
    private record ClientStatus(boolean active) {
    }
}
