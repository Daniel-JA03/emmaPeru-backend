package com.emmaperu.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@Entity
@Table(
        name = "members",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_members_slug", columnNames = "slug"),
                @UniqueConstraint(name = "uk_members_badge_code", columnNames = "badge_code")
        },
        indexes = @Index(
                name = "idx_members_active_role_city",
                columnList = "active, role, city"
        )
)
public class Miembro extends EntidadAuditable {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "slug", nullable = false, length = 150)
    private String slug;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "role", nullable = false, length = 30)
    private String role;

    @Column(name = "city", nullable = false, length = 100)
    private String city;

    @Column(name = "specialty", length = 200)
    private String specialty;

    @Column(name = "member_since", nullable = false, columnDefinition = "smallint unsigned")
    private Short memberSince;

    @Column(name = "badge_code", nullable = false, length = 30)
    private String badgeCode;

    @Column(name = "verified", nullable = false)
    private boolean verified;

    @Column(name = "active", nullable = false)
    private boolean active;
}
