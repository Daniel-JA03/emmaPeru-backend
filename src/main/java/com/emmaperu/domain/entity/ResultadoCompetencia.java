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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Categoria category;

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
