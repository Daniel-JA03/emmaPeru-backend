package com.emmaperu.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Asociación que habilita una {@link Categoria} de competencia dentro de un
 * {@link Evento}.
 * <p>
 * Permite que el Calendario muestre las categorías disponibles de cada evento y
 * que la Inscripción valide que la categoría elegida por el participante esté
 * habilitada. Se administra desde el módulo «Eventos y categorías». Su clave
 * compuesta es {@link CategoriaEventoId}; las relaciones ManyToOne son perezosas
 * y no se exponen colecciones inversas.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@Entity
@Table(
        name = "event_categories",
        indexes = @Index(name = "idx_event_categories_category_id", columnList = "category_id")
)
public class CategoriaEvento extends EntidadAuditable {

    @EqualsAndHashCode.Include
    @EmbeddedId
    private CategoriaEventoId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("eventId")
    @JoinColumn(name = "event_id", nullable = false)
    private Evento event;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("categoryId")
    @JoinColumn(name = "category_id", nullable = false)
    private Categoria category;

    @Column(name = "active", nullable = false)
    private boolean active;
}
