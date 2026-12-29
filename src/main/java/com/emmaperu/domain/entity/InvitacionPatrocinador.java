package com.emmaperu.domain.entity;

import com.emmaperu.domain.enums.EstadoInvitacionPatrocinador;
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
 * Autorización para realizar una inscripción mediante una modalidad patrocinada
 * en un {@link Evento} de Emma Perú.
 * <p>
 * No debe confundirse con {@link Patrocinador}, que es el directorio público de
 * empresas: esta entidad representa un código o invitación con hash, destinatario,
 * usos máximos, vencimiento y estado. Se administra desde el módulo «Invitaciones
 * de patrocinador» y se vincula de forma opcional con una {@link Inscripcion}. La
 * capa de servicios será responsable de generar el código, entregarlo, consumirlo
 * de forma transaccional y actualizar {@code usedCount}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@Entity
@Table(
        name = "sponsor_invitations",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_sponsor_invitations_code_hash",
                columnNames = "code_hash"
        ),
        indexes = @Index(name = "idx_sponsor_invitations_event_id", columnList = "event_id")
)
public class InvitacionPatrocinador extends EntidadAuditable {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Evento event;

    /**
     * Hash del código entregado; el código original no se almacena en claro.
     */
    @Column(name = "code_hash", nullable = false, length = 255)
    private String codeHash;

    @Column(name = "recipient_email", length = 255)
    private String recipientEmail;

    @Column(name = "max_uses", nullable = false)
    private Integer maxUses;

    /**
     * Cantidad de usos consumidos; debe actualizarse de forma transaccional en servicio.
     */
    @Builder.Default
    @Column(name = "used_count", nullable = false)
    private Integer usedCount = 0;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private EstadoInvitacionPatrocinador status;

    @Column(name = "revoked_at")
    private Instant revokedAt;
}
