package com.emmaperu.domain.entity;

import com.emmaperu.domain.enums.TipoDocumento;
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

/**
 * Datos de una persona participante asociada a una {@link Inscripcion} de Emma Perú.
 * <p>
 * Permite identificar a quien interviene en una competencia, incluyendo su documento,
 * contacto, modelo de vehículo y categoría elegida. Se captura en el paso de datos
 * del wizard de Inscripción y se consulta desde el módulo «Inscripciones«. La
 * categoría es opcional en persistencia porque no todos los tipos de entrada
 * (por ejemplo, espectador) compiten; cuando exista, el servicio deberá validar que
 * esté habilitada en el evento. El documento no se repite dentro de la misma
 * inscripción.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@Entity
@Table(
        name = "registration_participants",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_registration_participants_document",
                columnNames = {"registration_id", "document_type", "document_number"}
        ),
        indexes = @Index(
                name = "idx_registration_participants_category_id",
                columnList = "category_id"
        )
)
public class ParticipanteInscripcion extends EntidadAuditable {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "registration_id", nullable = false)
    private Inscripcion registration;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "email", nullable = false, length = 255)
    private String email;

    @Column(name = "phone", nullable = false, length = 30)
    private String phone;

    @Column(name = "country", nullable = false, length = 100)
    private String country;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false, length = 20)
    private TipoDocumento documentType;

    @Column(name = "document_number", nullable = false, length = 30)
    private String documentNumber;

    @Column(name = "car_model", length = 120)
    private String carModel;

    /**
     * Categoría de competencia del participante; opcional para entradas que no compiten.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Categoria category;
}
