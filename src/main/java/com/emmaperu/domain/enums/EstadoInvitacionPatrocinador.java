package com.emmaperu.domain.enums;

/**
 * Estado de una invitación de patrocinador para inscribirse en un evento.
 * Permite controlar su vigencia y consumo desde el módulo de Invitaciones.
 */
public enum EstadoInvitacionPatrocinador {
    ACTIVA,
    REVOCADA,
    EXPIRADA,
    AGOTADA
}
