package com.uda.sistemabancario.model;

import com.uda.sistemabancario.model.enums.TipoCuenta;
import java.math.BigDecimal;

/**
 * Clase base abstracta para toda cuenta bancaria.
 *
 * Mapea la tabla Cuenta:
 *   id_cuenta     -> idCuenta
 *   id_cliente    -> cliente (relacion con Cliente)
 *   saldo_actual  -> saldoActual
 *   tipo_cuenta   -> getTipoCuenta() (lo resuelve cada subclase)
 *   tasa_interes  -> solo existe en las cuentas que generan interes (PlazoFijo)
 *
 * --- DISEÑO ORIENTADO A LSP (Principio de Sustitucion de Liskov) ---
 * En esta clase base SOLO ponemos operaciones que TODAS las subclases pueden
 * cumplir sin romper su contrato: depositar y consultar saldo.
 *
 * NO se declara aca el metodo retirar(): un Plazo Fijo no permite retiros antes
 * del vencimiento. Si lo pusieramos en la base, PlazoFijo tendria que lanzar una
 * excepcion del tipo "operacion no soportada", y eso ROMPERIA LSP, porque un
 * PlazoFijo dejaria de ser sustituible por una Cuenta.
 *
 * El retiro se modela aparte con la interfaz Retirable, que implementan unicamente
 * las cuentas que realmente pueden retirar dinero.
 */
public abstract class Cuenta {

    protected int idCuenta;
    protected Cliente cliente;
    protected BigDecimal saldoActual;

    protected Cuenta(Cliente cliente) {
        this(cliente, BigDecimal.ZERO);
    }

    protected Cuenta(Cliente cliente, BigDecimal saldoInicial) {
        this.cliente = cliente;
        this.saldoActual = saldoInicial.setScale(2, java.math.RoundingMode.HALF_UP);
    }

    /**
     * Operacion comun a TODAS las cuentas: cualquier cuenta puede recibir un deposito.
     * Por eso vive en la clase base y es seguro llamarla sobre cualquier subtipo (LSP).
     */
    public void depositar(BigDecimal monto) {
        validarMontoPositivo(monto);
        this.saldoActual = this.saldoActual.add(monto);
    }

    public BigDecimal consultarSaldo() {
        return saldoActual;
    }

    /** Cada subclase declara que tipo de cuenta es (mapea a la columna tipo_cuenta). */
    public abstract TipoCuenta getTipoCuenta();

    /** Validacion reutilizable por las subclases. */
    protected void validarMontoPositivo(BigDecimal monto) {
        if (monto == null || monto.signum() <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero.");
        }
    }

    public int getIdCuenta() {
        return idCuenta;
    }

    public void setIdCuenta(int idCuenta) {
        this.idCuenta = idCuenta;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    @Override
    public String toString() {
        return getTipoCuenta() + "{id=" + idCuenta
                + ", titular='" + (cliente != null ? cliente.getNombreCompleto() : "-") + "'"
                + ", saldo=" + saldoActual + "}";
    }
}
