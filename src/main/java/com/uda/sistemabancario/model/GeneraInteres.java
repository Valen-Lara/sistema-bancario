package com.uda.sistemabancario.model;

import java.math.BigDecimal;

/**
 * Capacidad de generar interes sobre el saldo.
 *
 * La implementan las cuentas que tienen tasa_interes (PlazoFijo). De nuevo,
 * separamos la capacidad en una interfaz para no obligar a las cuentas que no
 * generan interes a implementar un metodo que no les corresponde.
 */
public interface GeneraInteres {

    /** Tasa de interes anual expresada como porcentaje (ej: 45.00 = 45%). Mapea tasa_interes. */
    BigDecimal getTasaInteres();

    /**
     * Aplica el interes sobre el saldo actual, lo acredita y devuelve el monto generado.
     */
    BigDecimal aplicarInteres();
}
