package com.stdevsec.servicehub.ticket;

import org.springframework.security.oauth2.jwt.Jwt;

/** Quién hace la petición. Sale del token ya comprobado, nunca del cuerpo de la petición. */
public record CurrentUser(Long id, String role, Long clientId) {

    private static final String CUSTOMER = "CUSTOMER";

    public static CurrentUser from(Jwt token) {
        return new CurrentUser(Long.valueOf(token.getSubject()), token.getClaimAsString("role"),
                token.getClaim("clientId"));
    }

    public boolean isCustomer() {
        return CUSTOMER.equals(role);
    }
}
