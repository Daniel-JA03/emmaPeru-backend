package com.emmaperu.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Integrante del equipo de Emma Perú mostrado en la sección pública «Quién es».
 * <p>
 * Almacena el nombre, cargo, presentación, fotografía y contacto opcional que se
 * publican en la página institucional. Permite ordenar y activar o desactivar
 * integrantes sin modificar el frontend. Será administrado desde el futuro módulo
 * «Equipo de Emma Perú» del panel administrativo. No mantiene relaciones con otras
 * entidades porque el equipo institucional es independiente de usuarios y miembros.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@Entity
@Table(
        name = "team_members",
        indexes = @Index(
                name = "idx_team_members_active_sort",
                columnList = "active, sort_order"
        )
)
public class IntegranteEquipo extends EntidadAuditable {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 150)
    private String nombre;

    @Column(name = "position", nullable = false, length = 150)
    private String cargo;

    @Column(name = "description", nullable = false, columnDefinition = "text")
    private String descripcion;

    @Column(name = "image_url", length = 500)
    private String imagenUrl;

    /**
     * Correo de contacto público del integrante; puede no estar definido.
     */
    @Column(name = "email", length = 255)
    private String email;

    @Column(name = "sort_order", nullable = false)
    private Integer orden;

    @Column(name = "active", nullable = false)
    private boolean activo;
}
