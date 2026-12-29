package com.emmaperu.domain.entity;

import com.emmaperu.domain.enums.EstadoMensajeContacto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Mensaje enviado por un visitante desde el formulario de la sección Contacto.
 * <p>
 * Almacena los datos de contacto, el asunto y el texto recibido para su atención
 * desde el futuro módulo «Mensajes de contacto» del panel administrativo. Los
 * datos personales no deben registrarse en logs. El envío real de correo no está
 * implementado; esta entidad solo conserva la consulta.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@Entity
@Table(
        name = "contact_messages",
        indexes = @Index(
                name = "idx_contact_messages_status_created",
                columnList = "status, created_at"
        )
)
public class MensajeContacto extends EntidadAuditable {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "email", nullable = false, length = 255)
    private String email;

    @Column(name = "subject", length = 200)
    private String subject;

    @Column(name = "message", nullable = false, columnDefinition = "text")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private EstadoMensajeContacto status;
}
