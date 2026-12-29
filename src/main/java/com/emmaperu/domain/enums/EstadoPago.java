package com.emmaperu.domain.enums;

/**
 * Estado del pago o intento de pago de una inscripción.
 * Permite controlar la conciliación en el módulo administrativo de Pagos.
 * Los reembolsos no forman parte del alcance actual.
 */
public enum EstadoPago {
    PENDIENTE,
    APROBADO,
    RECHAZADO,
    CANCELADO
}
