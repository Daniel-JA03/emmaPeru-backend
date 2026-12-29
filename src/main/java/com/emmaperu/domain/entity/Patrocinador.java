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

/**
 * Empresa patrocinadora o colaboradora que aparece en el directorio público de
 * Patrocinadores de Emma Perú.
 * <p>
 * Alimenta la sección Patrocinadores y puede aportar marcas destacadas a Inicio.
 * Contiene datos de marca, categoría de campaña, país, contacto, enlaces y orden
 * de presentación. Se administra desde el módulo «Patrocinadores». No representa
 * una invitación ni una autorización de inscripción: ese concepto corresponde a
 * {@link InvitacionPatrocinador}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@Entity
@Table(
        name = "sponsors",
        uniqueConstraints = @UniqueConstraint(name = "uk_sponsors_name", columnNames = "name"),
        indexes = @Index(
                name = "idx_sponsors_active_category_sort",
                columnList = "active, category, sort_order"
        )
)
public class Patrocinador extends EntidadAuditable {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "logo_url", nullable = false, length = 500)
    private String logoUrl;

    /**
     * Categoría de campaña mostrada en el directorio, por ejemplo patrocinador oficial.
     */
    @Column(name = "category", nullable = false, length = 100)
    private String category;

    @Column(name = "country", nullable = false, length = 100)
    private String country;

    @Column(name = "address", length = 255)
    private String address;

    @Column(name = "phone", length = 30)
    private String phone;

    @Column(name = "email", length = 255)
    private String email;

    @Column(name = "website_url", length = 500)
    private String websiteUrl;

    @Column(name = "instagram_url", length = 500)
    private String instagramUrl;

    @Column(name = "facebook_url", length = 500)
    private String facebookUrl;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "sort_order", nullable = false)
    private Integer sortOrder;
}
