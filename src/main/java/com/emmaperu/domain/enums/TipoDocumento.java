package com.emmaperu.domain.enums;

/**
 * Tipo de documento de identidad del participante de una inscripción.
 * Se utiliza en el formulario de datos del wizard de inscripción y se persiste
 * como texto en la columna {@code document_type} de {@code registration_participants}.
 */
public enum TipoDocumento {
    DNI,
    PASAPORTE,
    CEDULA
}
