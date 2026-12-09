package com.stdevsec.servicehub.client;

/** Lo que la API muestra de un cliente. */
public record ClientResponse(Long id, String name, String contactEmail, String phone, boolean active) {
}
