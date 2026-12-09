package com.stdevsec.servicehub.identity;

import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** Comprueba quién eres y entrega un token. */
@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokens;
    private final String unknownUserHash;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, TokenService tokens) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.tokens = tokens;
        this.unknownUserHash = passwordEncoder.encode("usuario-inexistente");
    }

    /**
     * Inicia sesión.
     *
     * @throws ApiException 401 con el mismo mensaje si falla el correo o la contraseña,
     *                      para no revelar qué correos existen
     */
    public LoginResponse login(LoginRequest request) {
        var user = users.findByEmailAndActiveTrue(request.email().toLowerCase(Locale.ROOT)).orElse(null);
        // Siempre se compara un hash: así el tiempo de respuesta tampoco revela si el correo existe.
        var hash = user == null ? unknownUserHash : user.getPasswordHash();
        var passwordMatches = passwordEncoder.matches(request.password(), hash);
        if (user == null || !passwordMatches) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos.");
        }
        return tokens.issueFor(user);
    }
}
