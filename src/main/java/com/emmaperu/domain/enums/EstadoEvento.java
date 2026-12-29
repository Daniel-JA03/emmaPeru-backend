package com.emmaperu.domain.enums;

/**
 * Estado editorial o administrativo de un evento de Emma Perú.
 * No indica por sí solo si las inscripciones están abiertas: esa disponibilidad
 * se deriva del estado publicado, las fechas de inscripción y las reglas de cupo.
 */
public enum EstadoEvento {
    BORRADOR,
    PUBLICADO,
    CANCELADO
}
