package com.emmaperu.domain.enums;

/**
 * Estado de procesamiento de un evento recibido desde la pasarela de pagos.
 * Es parte interna del módulo de Pagos y permite reintentos y conciliación.
 */
public enum EstadoEventoWebhook {
    RECIBIDO,
    NO_COINCIDENTE,
    PROCESADO,
    IGNORADO,
    ERROR
}
