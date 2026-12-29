package com.emmaperu.domain.enums;

/**
 * Método de pago seleccionado por el usuario al pagar una inscripción.
 * Corresponde a las opciones activas del wizard de inscripción (tarjeta o Yape).
 * No representa datos de tarjeta; el procesamiento real queda en la pasarela.
 */
public enum MetodoPago {
    TARJETA,
    YAPE
}
