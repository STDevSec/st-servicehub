package com.stdevsec.servicehub.identity;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/** Crea tokens firmados. Los demás servicios los comprueban con la llave pública. */
@Service
public class TokenService {

    private static final String ISSUER = "st-servicehub";
    private static final String AUDIENCE = "st-servicehub-api";

    private final JwtEncoder encoder;
    private final Duration timeToLive;

    public TokenService(JwtEncoder encoder, @Value("${app.token-ttl}") Duration timeToLive) {
        this.encoder = encoder;
        this.timeToLive = timeToLive;
    }

    /** Emite el token con el rol y, si aplica, el cliente al que pertenece la persona. */
    public LoginResponse issueFor(User user) {
        var now = Instant.now();
        var expiresAt = now.plus(timeToLive);
        var claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .audience(List.of(AUDIENCE))
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiresAt(expiresAt)
                .claim("role", user.getRole().name());
        if (user.getClientId() != null) {
            claims.claim("clientId", user.getClientId());
        }
        var token = encoder.encode(JwtEncoderParameters.from(claims.build())).getTokenValue();
        return new LoginResponse(token, expiresAt, user.getId(), user.getName(), user.getRole(), user.getClientId());
    }
}
