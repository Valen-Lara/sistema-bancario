package com.uda.sistemabancario.service;

import com.uda.sistemabancario.model.Cuenta;
import com.uda.sistemabancario.model.GeneraInteres;
import com.uda.sistemabancario.model.Retirable;
import com.uda.sistemabancario.model.Transaccion;
import com.uda.sistemabancario.model.enums.TipoMovimiento;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class BancoService {

    private final List<Transaccion> historial = new ArrayList<>();

    // ===================== OPERACIONES EXISTENTES =====================

    public Transaccion depositar(Cuenta cuenta, BigDecimal monto) {
        cuenta.depositar(monto);
        return registrar(cuenta, TipoMovimiento.DEPOSITO, monto);
    }

    public Transaccion retirar(Retirable cuenta, BigDecimal monto) {
        cuenta.retirar(monto);
        return registrar((Cuenta) cuenta, TipoMovimiento.RETIRO, monto);
    }

    public Transaccion aplicarInteres(GeneraInteres cuenta) {
        BigDecimal interes = cuenta.aplicarInteres();
        return registrar((Cuenta) cuenta, TipoMovimiento.INTERES, interes);
    }

    // ===================== NUEVAS FUNCIONALIDADES =====================

    /**
     * Transfiere dinero de una cuenta retirable a cualquier otra cuenta.
     * Cobra comision al origen segun la membresia del titular.
     * Con membresia BLACK la comision es 0%.
     */
    public Transaccion transferir(Retirable origen, Cuenta destino, BigDecimal monto) {
        BigDecimal comision   = calcularComision((Cuenta) origen, monto);
        BigDecimal totalDebito = monto.add(comision);
        origen.retirar(totalDebito);
        destino.depositar(monto);
        return registrar((Cuenta) origen, TipoMovimiento.TRANSFERENCIA, monto);
    }

    /**
     * Invierte en una accion de bolsa simulada.
     * Cobra comision segun la membresia del titular.
     * Con membresia BLACK la comision es 0%.
     */
    public Transaccion invertirEnBolsa(Retirable cuenta, String accion, BigDecimal montoTotal) {
        BigDecimal comision   = calcularComision((Cuenta) cuenta, montoTotal);
        BigDecimal totalDebito = montoTotal.add(comision);
        cuenta.retirar(totalDebito);
        return registrar((Cuenta) cuenta, TipoMovimiento.INVERSION_BOLSA, montoTotal);
    }

    /**
     * Paga un servicio (luz, agua, gas, etc.) debitando el monto de la cuenta.
     * No cobra comision adicional.
     */
    public Transaccion pagarServicio(Retirable cuenta, String servicio, BigDecimal monto) {
        cuenta.retirar(monto);
        return registrar((Cuenta) cuenta, TipoMovimiento.PAGO_SERVICIO, monto);
    }

    /**
     * Acredita un prestamo en la cuenta del cliente.
     * El monto se deposita directamente sin comision.
     */
    public Transaccion solicitarPrestamo(Cuenta cuenta, BigDecimal monto) {
        cuenta.depositar(monto);
        return registrar(cuenta, TipoMovimiento.PRESTAMO, monto);
    }

    /**
     * Calcula la comision sobre un monto segun la membresia del titular de la cuenta.
     * Expuesto como publico para que la GUI pueda mostrarlo antes de confirmar.
     */
    public BigDecimal calcularComision(Cuenta cuenta, BigDecimal monto) {
        double tasa = cuenta.getCliente().getMembresia().getComision();
        return monto.multiply(BigDecimal.valueOf(tasa))
                    .setScale(2, RoundingMode.HALF_UP);
    }

    // ===================== HISTORIAL =====================

    private Transaccion registrar(Cuenta cuenta, TipoMovimiento tipo, BigDecimal monto) {
        Transaccion t = new Transaccion(cuenta, tipo, monto);
        historial.add(t);
        return t;
    }

    public List<Transaccion> getHistorial() {
        return historial;
    }
}
