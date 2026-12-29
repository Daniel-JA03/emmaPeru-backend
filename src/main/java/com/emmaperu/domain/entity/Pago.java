package com.emmaperu.domain.entity;

import com.emmaperu.domain.enums.EstadoPago;
import com.emmaperu.domain.enums.MetodoPago;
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
 * Pago o intento de pago de una {@link Inscripcion} de Emma Perú.
 * <p>
 * Permite controlar el método, estado, importe, moneda y referencias de la pasarela,
 * así como la conciliación desde el módulo interno «Pagos» del administrador. No
 * almacena datos sensibles de tarjeta. Una inscripción no puede tener más de un pago
 * aprobado: la columna generada {@code approved_registration_id} es única y solo se
 * completa cuando el estado es aprobado. Las referencias del proveedor y la clave de
 * idempotencia son únicas. No se elimina físicamente para conservar trazabilidad.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@Entity
@Table(
        name = "payments",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_payments_provider_reference",
                        columnNames = "provider_reference"
                ),
                @UniqueConstraint(
                        name = "uk_payments_idempotency_key",
                        columnNames = "idempotency_key"
                ),
                @UniqueConstraint(
                        name = "uk_payments_approved_registration",
                        columnNames = "approved_registration_id"
                )
        },
        indexes = {
                @Index(name = "idx_payments_registration_status", columnList = "registration_id, status"),
                @Index(name = "idx_payments_status", columnList = "status")
        }
)
public class Pago extends EntidadAuditable {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "registration_id", nullable = false)
    private Inscripcion registration;

    @Column(name = "provider", length = 30)
    private String provider;

    @Enumerated(EnumType.STRING)
    @Column(name = "method", nullable = false, length = 20)
    private MetodoPago method;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private EstadoPago status;

    @Column(name = "provider_status", length = 50)
    private String providerStatus;

    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "currency", nullable = false, length = 3, columnDefinition = "char(3)")
    private String currency;

    @Column(name = "provider_reference", length = 100)
    private String providerReference;

    @Column(name = "idempotency_key", nullable = false, length = 100)
    private String idempotencyKey;

    /**
     * Columna generada en base de datos: toma el valor de registration_id solo cuando
     * status = 'APROBADO' y NULL en cualquier otro caso. Su UNIQUE garantiza un único
     * pago aprobado por inscripción. Es de solo lectura desde JPA.
     */
    @Column(name = "approved_registration_id", insertable = false, updatable = false)
    private Long approvedRegistrationId;

    @Column(name = "paid_at")
    private Instant paidAt;

    @Column(name = "refunded_at")
    private Instant refundedAt;
}
