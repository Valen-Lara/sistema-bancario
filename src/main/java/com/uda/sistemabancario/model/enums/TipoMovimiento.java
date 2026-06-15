package com.uda.sistemabancario.model.enums;

/**
 * Tipos de movimiento de una transaccion.
 * Se corresponde con: tipo_movimiento ENUM('DEPOSITO', 'RETIRO', 'INTERES') de la tabla Transaccion.
 */
public enum TipoMovimiento {
    DEPOSITO,
    RETIRO,
    INTERES,
    TRANSFERENCIA,
    PAGO_SERVICIO,
    PRESTAMO,
    INVERSION_BOLSA
}
