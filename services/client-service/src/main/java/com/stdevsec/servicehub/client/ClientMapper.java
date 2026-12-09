package com.stdevsec.servicehub.client;

import java.util.Locale;

/** Convierte entre lo que viaja por la API y lo que se guarda. */
public final class ClientMapper {

    private ClientMapper() {
    }

    /** Copia los datos recibidos; el correo se guarda en minúsculas para detectar repetidos. */
    public static void copy(ClientRequest request, Client client) {
        client.update(request.name().strip(), request.contactEmail().toLowerCase(Locale.ROOT), request.phone());
    }

    public static ClientResponse toResponse(Client client) {
        return new ClientResponse(client.getId(), client.getName(), client.getContactEmail(), client.getPhone(),
                client.isActive());
    }
}
