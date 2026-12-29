package com.emmaperu.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Modalidad de entrada o participación disponible para un {@link Evento}, como
 * competidor, espectador o invitado de patrocinador.
 * <p>
 * Se muestra durante el proceso de Inscripción con su precio, moneda, ícono y
 * beneficios. Será administrada desde el módulo «Tipos de entrada» del panel.
 * Pertenece a un único evento y su combinación evento-código es única. El campo
 * {@code perks} se almacena como JSON y debe exponerse como lista en la futura API.
 * El precio y la moneda se conservan como datos históricos de la inscripción.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@Entity
@Table(
        name = "event_ticket_types",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_event_ticket_types_event_code",
                columnNames = {"event_id", "code"}
        ),
        indexes = @Index(
                name = "idx_event_ticket_types_event_active_sort",
                columnList = "event_id, active, sort_order"
        )
)
public class TipoEntradaEvento extends EntidadAuditable {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Evento event;

    @Column(name = "code", nullable = false, length = 30)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "currency", nullable = false, length = 3, columnDefinition = "char(3)")
    private String currency;

    @Column(name = "icon", length = 50)
    private String icon;

    /**
     * Lista de beneficios en formato JSON; la API futura la convertirá en arreglo.
     */
    @Column(name = "perks", columnDefinition = "json")
    private String perks;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;

    @Column(name = "active", nullable = false)
    private boolean active;
}
