package com.emmaperu.domain.repository;

import com.emmaperu.domain.entity.Usuario;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IUsuarioRepository extends JpaRepository<Usuario, Long> {

    /**
     * Busca una cuenta por correo electrónico, que es el identificador de acceso.
     * Carga los roles en la misma consulta para que la autenticación pueda leerlos
     * fuera de una transacción abierta.
     */
    @EntityGraph(attributePaths = "roles")
    Optional<Usuario> findByEmail(String email);

    Optional<Usuario> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}
