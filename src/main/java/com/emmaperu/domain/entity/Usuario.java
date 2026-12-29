package com.emmaperu.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

/**
 * Cuenta de acceso de una persona al portal y al futuro panel administrativo
 * de Emma Perú.
 * <p>
 * Se utiliza en el inicio de sesión y en la autorización por roles. El correo
 * electrónico es el identificador de acceso; {@code username} es el nombre visible
 * de la cuenta. La contraseña se conserva únicamente como hash BCrypt. Los campos
 * de intentos fallidos y bloqueo permiten que la autenticación impida el acceso de
 * cuentas bloqueadas o inactivas; la futura capa de autenticación deberá
 * actualizarlos de forma atómica. Se administra desde el módulo «Usuarios y
 * seguridad» y se relaciona con {@link Rol} mediante la tabla {@code user_roles}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@Entity
@Table(
        name = "users",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_users_username", columnNames = "username"),
                @UniqueConstraint(name = "uk_users_email", columnNames = "email")
        }
)
public class Usuario extends EntidadAuditable {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nombre visible de la cuenta; no se usa como credencial de inicio de sesión.
     */
    @Column(name = "username", nullable = false, length = 50)
    private String username;

    /**
     * Correo electrónico único utilizado como identificador de acceso.
     */
    @Column(name = "email", nullable = false, length = 255)
    private String email;

    /**
     * Hash BCrypt de la contraseña; nunca se almacena la contraseña en claro.
     */
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    /**
     * Indica si la cuenta está habilitada para autenticarse.
     */
    @Column(name = "active", nullable = false)
    private boolean active;

    /**
     * Contador de intentos fallidos de inicio de sesión. Su actualización y la
     * política de desbloqueo quedan pendientes de implementar en la capa de
     * autenticación.
     */
    @Column(name = "failed_attempts", nullable = false)
    private int failedAttempts;

    /**
     * Indica si la cuenta está bloqueada e impide la autenticación.
     */
    @Column(name = "account_locked", nullable = false)
    private boolean accountLocked;

    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id", nullable = false),
            inverseJoinColumns = @JoinColumn(name = "role_id", nullable = false),
            uniqueConstraints = @UniqueConstraint(
                    name = "uk_user_roles_user_role",
                    columnNames = {"user_id", "role_id"}
            ),
            indexes = @Index(name = "idx_user_roles_role_id", columnList = "role_id")
    )
    private Set<Rol> roles = new HashSet<>();
}
