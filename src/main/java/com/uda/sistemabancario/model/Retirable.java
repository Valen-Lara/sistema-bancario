package com.uda.sistemabancario.model;

import java.math.BigDecimal;

/**
 * Capacidad de retirar dinero.
 *
 * Solo la implementan las cuentas que REALMENTE permiten retiros (CajaAhorro).
 * Asi cualquier referencia de tipo Retirable garantiza que el retiro funciona,
 * y nunca tenemos que lanzar "operacion no soportada" -> se respeta LSP.
 */
public interface Retirable {
    void retirar(BigDecimal monto);
}
