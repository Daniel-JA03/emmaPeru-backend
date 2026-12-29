package com.emmaperu.domain.entity;

import com.emmaperu.domain.enums.EstadoPublicacion;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

import java.time.Instant;

/**
 * Crónica o reportaje de una actividad realizada por Emma Perú.
 * <p>
 * Alimenta la sección pública «Crónicas de eventos» y los contenidos narrativos
 * destacados de Inicio. Puede asociarse de forma opcional a un {@link Evento}, lo
 * que permite publicar crónicas de capacitaciones u otras actividades sin evento.
 * Se administra desde el módulo «Crónicas de eventos», con estados de borrador,
 * publicado y archivado. Los campos de métricas y {@code highlights} (JSON) son
 * informativos; la existencia de resultados se deriva de la hoja publicada y no se
 * almacena aquí. Permite varias crónicas por evento y no se elimina físicamente.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@Entity
@Table(
        name = "event_reports",
        uniqueConstraints = @UniqueConstraint(name = "uk_event_reports_slug", columnNames = "slug"),
        indexes = {
                @Index(name = "idx_event_reports_event_id", columnList = "event_id"),
                @Index(name = "idx_event_reports_status_published", columnList = "status, published_at"),
                @Index(name = "idx_event_reports_city", columnList = "city")
        }
)
public class CronicaEvento extends EntidadAuditable {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Evento relacionado, si la crónica corresponde a una fecha de competencia.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id")
    private Evento event;

    @Column(name = "slug", nullable = false, length = 180)
    private String slug;

    @Column(name = "tag", length = 100)
    private String tag;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "city", nullable = false, length = 100)
    private String city;

    @Column(name = "venue", length = 200)
    private String venue;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "summary", nullable = false, columnDefinition = "text")
    private String summary;

    @Column(name = "full_report", nullable = false, columnDefinition = "longtext")
    private String fullReport;

    /**
     * Puntos destacados en formato JSON; la API futura los expondrá como lista.
     */
    @Column(name = "highlights", columnDefinition = "json")
    private String highlights;

    @Column(name = "cars_count")
    private Integer carsCount;

    @Column(name = "categories_count")
    private Integer categoriesCount;

    @Column(name = "judges_count")
    private Integer judgesCount;

    @Column(name = "featured", nullable = false)
    private boolean featured;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private EstadoPublicacion status;

    @Column(name = "published_at")
    private Instant publishedAt;
}
