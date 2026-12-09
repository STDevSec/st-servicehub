package com.stdevsec.servicehub.client;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla de clientes. */
public interface ClientRepository extends JpaRepository<Client, Long> {

    // Límite conocido: devuelve máximo 100; agrega paginación cuando haya más.
    List<Client> findTop100ByOrderByNameAsc();
}
