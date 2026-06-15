package com.uda.sistemabancario.model;

import com.uda.sistemabancario.model.enums.TipoCuenta;
import java.math.BigDecimal;

/**
 * Caja de Ahorro.
 *
 * Permite depositar (heredado de Cuenta) y retirar (implementa Retirable).
 * Es totalmente sustituible por Cuenta: cualquier operacion declarada en Cuenta
 * (depositar, consultarSaldo) funciona sin sorpresas. LSP OK.
 */
public class CajaAhorro extends Cuenta implements Retirable {

    public CajaAhorro(Cliente cliente) {
        super(cliente);
    }

    public CajaAhorro(Cliente cliente, BigDecimal saldoInicial) {
        super(cliente, saldoInicial);
    }

    @Override
    public TipoCuenta getTipoCuenta() {
        return TipoCuenta.CAJA_AHORRO;
    }

    @Override
    public void retirar(BigDecimal monto) {
        validarMontoPositivo(monto);
        if (saldoActual.compareTo(monto) < 0) {
            throw new IllegalStateException("Saldo insuficiente. Saldo: " + saldoActual + ", retiro: " + monto);
        }
        this.saldoActual = this.saldoActual.subtract(monto);
    }
}
