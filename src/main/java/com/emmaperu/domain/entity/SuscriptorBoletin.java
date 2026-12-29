package com.emmaperu.domain.entity;

import com.emmaperu.domain.enums.EstadoSuscripcion;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Suscripción de un visitante al newsletter de Emma Perú desde el footer público.
 * <p>
 * Alimenta el futuro módulo «Newsletter» del panel administrativo. El correo es
 * único para evitar duplicados y se conserva el estado de la suscripción junto con
 * las fechas de alta y baja. Actualmente no hay doble opt-in ni envío de correos
 * implementado; cualquier ampliación de ese flujo requiere decisión previa.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@Entity
@Table(
        name = "newsletter_subscribers",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_newsletter_subscribers_email",
                columnNames = "email"
        ),
        indexes = @Index(name = "idx_newsletter_subscribers_status", columnList = "status")
)
public class SuscriptorBoletin extends EntidadAuditable {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "email", nullable = false, length = 255)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private EstadoSuscripcion status;

    @Column(name = "subscribed_at", nullable = false)
    private Instant subscribedAt;

    @Column(name = "unsubscribed_at")
    private Instant unsubscribedAt;
}
