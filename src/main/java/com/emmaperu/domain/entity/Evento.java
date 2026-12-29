package com.emmaperu.domain.entity;

import com.emmaperu.domain.enums.EstadoEvento;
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
 * Evento de competencia o actividad de Emma Perú.
 * <p>
 * Alimenta la sección pública Calendario, los próximos eventos de Inicio y es la
 * base del proceso de Inscripción, de los tipos de entrada y de las hojas de
 * Resultados. Se administra desde el módulo «Eventos» del panel administrativo.
 * <p>
 * El estado {@code status} es editorial o administrativo. La disponibilidad de
 * inscripción no se almacena en esta entidad: se deriva de que el evento esté
 * publicado, de la ventana formada por {@code registrationOpensAt} y
 * {@code registrationClosesAt} y de las reglas de cupo que se definan. Un evento
 * publicado no implica necesariamente inscripciones abiertas; si las fechas no
 * están definidas, la regla deberá establecerse antes de implementar el servicio.
 * Se relaciona con categorías mediante {@link CategoriaEvento} y con entradas
 * mediante {@link TipoEntradaEvento}; no mantiene colecciones inversas.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@Entity
@Table(
        name = "events",
        uniqueConstraints = @UniqueConstraint(name = "uk_events_slug", columnNames = "slug"),
        indexes = {
                @Index(name = "idx_events_status_start_at", columnList = "status, start_at"),
                @Index(name = "idx_events_city", columnList = "city"),
                @Index(name = "idx_events_start_at", columnList = "start_at")
        }
)
public class Evento extends EntidadAuditable {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "slug", nullable = false, length = 150)
    private String slug;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "round_label", length = 100)
    private String roundLabel;

    @Column(name = "start_at", nullable = false)
    private Instant startAt;

    @Column(name = "end_at")
    private Instant endAt;

    /**
     * Inicio de la ventana de inscripción; nulo mientras no se haya definido.
     */
    @Column(name = "registration_opens_at")
    private Instant registrationOpensAt;

    /**
     * Fin de la ventana de inscripción; nulo mientras no se haya definido.
     */
    @Column(name = "registration_closes_at")
    private Instant registrationClosesAt;

    @Column(name = "city", nullable = false, length = 100)
    private String city;

    @Column(name = "country", nullable = false, length = 100)
    private String country;

    @Column(name = "venue", length = 200)
    private String venue;

    @Column(name = "address", length = 255)
    private String address;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "capacity")
    private Integer capacity;

    /**
     * Estado editorial o administrativo del evento; no sustituye el cálculo de
     * disponibilidad de inscripción basado en fechas y reglas de cupo.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private EstadoEvento status;
}
