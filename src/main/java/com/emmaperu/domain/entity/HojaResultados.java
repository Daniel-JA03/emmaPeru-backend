package com.emmaperu.domain.entity;

import com.emmaperu.domain.enums.EstadoHojaResultados;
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
import jakarta.persistence.OneToOne;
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
 * Hoja de resultados de un {@link Evento} de Emma Perú.
 * <p>
 * Alimenta la sección pública Resultados. Existe como máximo una hoja por evento,
 * garantizada por la clave única de la FK; las filas individuales se almacenan en
 * {@link ResultadoCompetencia}. Se administra desde el módulo «Resultados», donde
 * se prepara y publica. No se elimina físicamente para conservar el historial.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@Entity
@Table(
        name = "result_sheets",
        uniqueConstraints = @UniqueConstraint(name = "uk_result_sheets_event_id", columnNames = "event_id"),
        indexes = @Index(name = "idx_result_sheets_status", columnList = "status")
)
public class HojaResultados extends EntidadAuditable {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Evento event;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private EstadoHojaResultados status;

    @Column(name = "published_at")
    private Instant publishedAt;
}
