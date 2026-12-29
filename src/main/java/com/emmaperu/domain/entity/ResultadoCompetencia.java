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
 * Resultado individual publicado dentro de una {@link HojaResultados} de Emma Perú.
 * <p>
 * Alimenta la sección pública Resultados y el detalle de las crónicas. Conserva la
 * posición, división, puntajes y una copia histórica del nombre del competidor,
 * vehículo, equipo y categoría, de modo que el resultado no cambie si luego se
 * editan los datos del participante. Se administra desde el módulo «Resultados».
 * La relación con {@link ParticipanteInscripcion} es opcional para permitir cargas
 * manuales o históricas; cuando exista, debe pertenecer a una inscripción del mismo
 * evento de la hoja. No se elimina físicamente.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@Entity
@Table(
        name = "competition_results",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_competition_results_sheet_division_position",
                        columnNames = {"result_sheet_id", "division", "position"}
                ),
                @UniqueConstraint(
                        name = "uk_competition_results_sheet_participant",
                        columnNames = {"result_sheet_id", "registration_participant_id"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_competition_results_participant_id",
                        columnList = "registration_participant_id"
                ),
                @Index(name = "idx_competition_results_category_id", columnList = "category_id")
        }
)
public class ResultadoCompetencia extends EntidadAuditable {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "result_sheet_id", nullable = false)
    private HojaResultados resultSheet;

    /**
     * Participante de una inscripción del evento; opcional para resultados manuales.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "registration_participant_id")
    private ParticipanteInscripcion registrationParticipant;

    @Column(name = "position", nullable = false)
    private Integer position;

    @Column(name = "competitor_name", nullable = false, length = 150)
    private String competitorName;

    @Column(name = "vehicle", length = 120)
    private String vehicle;

    @Column(name = "team", length = 150)
    private String team;

    /**
     * Categoría de referencia del resultado; opcional para filas históricas.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Categoria category;

    /**
     * Nombre de categoría congelado al publicar el resultado.
     */
    @Column(name = "category_name", length = 100)
    private String categoryName;

    @Column(name = "division", nullable = false, length = 150)
    private String division;

    @Column(name = "sound_score", precision = 6, scale = 2)
    private BigDecimal soundScore;

    @Column(name = "install_score", precision = 6, scale = 2)
    private BigDecimal installScore;

    @Column(name = "total_score", nullable = false, precision = 6, scale = 2)
    private BigDecimal totalScore;
}
