package com.stdevsec.servicehub.identity;

import java.time.Instant;

/** Token de acceso y los datos que la pantalla necesita mostrar. */
public record LoginResponse(String accessToken, Instant expiresAt, Long userId, String name, Role role,
        Long clientId) {
}
