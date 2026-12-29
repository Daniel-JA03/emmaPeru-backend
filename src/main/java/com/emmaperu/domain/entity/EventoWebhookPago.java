package com.emmaperu.domain.entity;

import com.emmaperu.domain.enums.EstadoEventoWebhook;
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
 * Evento recibido desde una pasarela de pagos y registrado por Emma Perú.
 * <p>
 * Es un componente interno del módulo «Pagos», no una sección pública. Permite
 * persistir la notificación antes de procesarla, validar idempotencia por proveedor
 * y evento externo, conciliar eventos cuyo pago aún no se identifica y registrar
 * errores o reintentos. El payload completo no se almacena, solo su hash, para evitar
 * conservar datos sensibles. No se elimina físicamente para mantener auditoría.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@Entity
@Table(
        name = "payment_webhook_events",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_payment_webhook_events_provider_event",
                columnNames = {"provider", "provider_event_id"}
        ),
        indexes = {
                @Index(
                        name = "idx_payment_webhook_events_provider_ref",
                        columnList = "provider, provider_reference"
                ),
                @Index(
                        name = "idx_payment_webhook_events_status_received",
                        columnList = "status, received_at"
                ),
                @Index(name = "idx_payment_webhook_events_payment_id", columnList = "payment_id")
        }
)
public class EventoWebhookPago {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Pago identificado, si pudo conciliarse; puede ser nulo para eventos pendientes.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id")
    private Pago payment;

    @Column(name = "provider", nullable = false, length = 30)
    private String provider;

    @Column(name = "provider_event_id", nullable = false, length = 100)
    private String providerEventId;

    @Column(name = "provider_reference", length = 100)
    private String providerReference;

    @Column(name = "event_type", length = 50)
    private String eventType;

    @Column(name = "payload_hash", length = 128)
    private String payloadHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private EstadoEventoWebhook status;

    @Column(name = "error_message", length = 500)
    private String errorMessage;

    @Builder.Default
    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;

    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    @Column(name = "processed_at")
    private Instant processedAt;
}
