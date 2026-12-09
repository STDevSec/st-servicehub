package com.stdevsec.servicehub.client;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** Reglas de los clientes. */
@Service
public class ClientService {

    private final ClientRepository clients;

    public ClientService(ClientRepository clients) {
        this.clients = clients;
    }

    public List<ClientResponse> findAll() {
        return clients.findTop100ByOrderByNameAsc().stream().map(ClientMapper::toResponse).toList();
    }

    /** @throws ApiException 404 si no existe */
    public ClientResponse findById(Long id) {
        return ClientMapper.toResponse(get(id));
    }

    /** @throws ApiException 409 si el correo ya existe */
    public ClientResponse create(ClientRequest request) {
        return save(new Client(), request);
    }

    /** @throws ApiException 404 si no existe; 409 si el correo ya es de otro cliente */
    public ClientResponse update(Long id, ClientRequest request) {
        return save(get(id), request);
    }

    /** Desactiva al cliente; ya no podrá abrir tickets. */
    public void deactivate(Long id) {
        var client = get(id);
        client.deactivate();
        clients.save(client);
    }

    private ClientResponse save(Client client, ClientRequest request) {
        ClientMapper.copy(request, client);
        try {
            // La base de datos decide si el correo se repite: funciona aunque lleguen dos a la vez.
            return ClientMapper.toResponse(clients.saveAndFlush(client));
        } catch (DataIntegrityViolationException exception) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existe un cliente con ese correo.");
        }
    }

    private Client get(Long id) {
        return clients.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No encontramos ese cliente."));
    }
}
