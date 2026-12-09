package com.stdevsec.servicehub.identity;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

/** Crea personas ficticias. Solo con el perfil "demo"; la contraseña viene de DEMO_PASSWORD. */
@Component
@Profile("demo")
public class DemoUsers implements ApplicationRunner {

    private static final long FONDA_LUPITA = 1L;
    private static final long PAPELERIA_SOL = 2L;

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String password;

    public DemoUsers(UserRepository users, PasswordEncoder passwordEncoder,
            @Value("${app.demo-password}") String password) {
        Assert.hasText(password, "Falta DEMO_PASSWORD");
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        create("admin@example.com", "Alma Administradora", Role.ADMIN, null);
        create("soporte@example.com", "Saúl Soporte", Role.AGENT, null);
        create("lupita@example.com", "Doña Lupita", Role.CUSTOMER, FONDA_LUPITA);
        create("sol@example.com", "Sol Papelera", Role.CUSTOMER, PAPELERIA_SOL);
    }

    private void create(String email, String name, Role role, Long clientId) {
        if (!users.existsByEmail(email)) {
            users.save(new User(email, name, passwordEncoder.encode(password), role, clientId));
        }
    }
}
