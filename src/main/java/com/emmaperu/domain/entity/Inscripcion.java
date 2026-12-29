package com.emmaperu.domain.entity;

import com.emmaperu.domain.enums.EstadoInscripcion;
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

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Inscripción de un {@link Usuario} a un {@link Evento} de Emma Perú.
 * <p>
 * Es la entidad central del wizard de Inscripción y conserva los datos económicos
 * del proceso (precio unitario, subtotal, tarifa de servicio, total y moneda) como
 * snapshots históricos, además del estado, la expiración de la reserva y la
 * confirmación. Se administra desde el módulo «Inscripciones». Se relaciona con
 * usuario, evento, tipo de entrada y, opcionalmente, una invitación de patrocinador;
 * los participantes se asocian mediante {@link ParticipanteInscripcion}.
 * <p>
 * El tipo de entrada y las categorías elegidas deben pertenecer o estar habilitados
 * para el evento; esa validación y el cálculo de importes corresponden a la futura
 * capa de servicios. No se elimina físicamente para conservar historial.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@Entity
@Table(
        name = "registrations",
        uniqueConstraints = @UniqueConstraint(name = "uk_registrations_code", columnNames = "code"),
        indexes = {
                @Index(name = "idx_registrations_user_id", columnList = "user_id"),
                @Index(name = "idx_registrations_event_status", columnList = "event_id, status"),
                @Index(name = "idx_registrations_status_expires", columnList = "status, reservation_expires_at"),
                @Index(name = "idx_registrations_sponsor_invitation_id", columnList = "sponsor_invitation_id")
        }
)
public class Inscripcion extends EntidadAuditable {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, length = 20)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private Usuario user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Evento event;

    /**
     * Tipo de entrada elegido; debe pertenecer al evento de esta inscripción.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_type_id", nullable = false)
    private TipoEntradaEvento ticketType;

    /**
     * Invitación de patrocinador que autoriza esta inscripción, si corresponde.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sponsor_invitation_id")
    private InvitacionPatrocinador sponsorInvitation;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "subtotal", nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "service_fee_rate", nullable = false, precision = 5, scale = 4)
    private BigDecimal serviceFeeRate;

    @Column(name = "service_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal serviceFee;

    @Column(name = "total", nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Column(name = "currency", nullable = false, length = 3, columnDefinition = "char(3)")
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private EstadoInscripcion status;

    @Column(name = "reservation_expires_at")
    private Instant reservationExpiresAt;

    @Column(name = "confirmed_at")
    private Instant confirmedAt;
}
