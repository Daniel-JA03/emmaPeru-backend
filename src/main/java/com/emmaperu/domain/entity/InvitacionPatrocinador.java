package com.emmaperu.domain.entity;

import com.emmaperu.domain.enums.SponsorInvitationStatus;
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

    @Column(name = "code_hash", nullable = false, length = 255)
    private String codeHash;

    @Column(name = "recipient_email", length = 255)
    private String recipientEmail;

    @Column(name = "max_uses", nullable = false)
    private Integer maxUses;

    @Builder.Default
    @Column(name = "used_count", nullable = false)
    private Integer usedCount = 0;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SponsorInvitationStatus status;

    @Column(name = "revoked_at")
    private Instant revokedAt;
}
