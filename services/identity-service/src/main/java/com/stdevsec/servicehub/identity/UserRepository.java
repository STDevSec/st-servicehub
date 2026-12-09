package com.stdevsec.servicehub.identity;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla de usuarios. */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailAndActiveTrue(String email);

    boolean existsByEmail(String email);
}
