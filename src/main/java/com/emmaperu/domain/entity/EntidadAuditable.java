package com.emmaperu.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.Getter;

import java.time.Instant;

/**
 * Clase base de auditoría para las entidades persistentes de Emma Perú.
 * <p>
 * Centraliza las marcas de creación y última actualización en UTC, evitando
 * duplicar columnas de auditoría en cada entidad. No representa por sí sola una
 * sección pública ni un módulo administrativo; su gestión es transversal al backend.
 * Las entidades que no heredan de esta clase ({@link Rol} y
 * {@link EventoWebhookPago}) usan marcas propias o son catálogos simples.
 */
@Getter
@MappedSuperclass
public abstract class EntidadAuditable {

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
