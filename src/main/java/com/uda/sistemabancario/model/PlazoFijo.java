package com.uda.sistemabancario.model;

import com.uda.sistemabancario.model.enums.TipoCuenta;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Plazo Fijo.
 *
 * Acepta deposito al constituirse (heredado de Cuenta) y genera interes
 * (implementa GeneraInteres). NO implementa Retirable: un plazo fijo no permite
 * retirar dinero antes del vencimiento.
 *
 * --- CLAVE LSP ---
 * Justamente por eso NO heredamos un metodo retirar() de la clase base. Si lo
 * hicieramos, aca tendriamos que escribir algo como:
 *
 *     public void retirar(BigDecimal m) { throw new UnsupportedOperationException(); }
 *
 * y eso violaria LSP: un PlazoFijo dejaria de comportarse como una Cuenta valida.
 * Al no tener retirar(), PlazoFijo SIGUE siendo 100% sustituible por Cuenta.
 */
public class PlazoFijo extends Cuenta implements GeneraInteres {

    private BigDecimal tasaInteres; // porcentaje anual, ej: 45.00

    public PlazoFijo(Cliente cliente, BigDecimal saldoInicial, BigDecimal tasaInteres) {
        super(cliente, saldoInicial);
        this.tasaInteres = tasaInteres;
    }

    @Override
    public TipoCuenta getTipoCuenta() {
        return TipoCuenta.PLAZO_FIJO;
    }

    @Override
    public BigDecimal getTasaInteres() {
        return tasaInteres;
    }

    public void setTasaInteres(BigDecimal tasaInteres) {
        this.tasaInteres = tasaInteres;
    }

    @Override
    public BigDecimal aplicarInteres() {
        BigDecimal interes = saldoActual
                .multiply(tasaInteres)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        this.saldoActual = this.saldoActual.add(interes);
        return interes;
    }
}
