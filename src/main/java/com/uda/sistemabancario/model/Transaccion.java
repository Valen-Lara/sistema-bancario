package com.uda.sistemabancario.model;

import com.uda.sistemabancario.model.enums.TipoMovimiento;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad que representa un movimiento sobre una cuenta.
 *
 * Mapea la tabla Transaccion:
 *   id_transaccion   -> idTransaccion
 *   id_cuenta        -> cuenta (relacion con Cuenta)
 *   tipo_movimiento  -> tipoMovimiento  ENUM('DEPOSITO','RETIRO','INTERES')
 *   monto            -> monto
 *   fecha_hora       -> fechaHora  (DEFAULT CURRENT_TIMESTAMP)
 */
public class Transaccion {

    private int idTransaccion;
    private Cuenta cuenta;
    private TipoMovimiento tipoMovimiento;
    private BigDecimal monto;
    private LocalDateTime fechaHora;

    public Transaccion(Cuenta cuenta, TipoMovimiento tipoMovimiento, BigDecimal monto) {
        this.cuenta = cuenta;
        this.tipoMovimiento = tipoMovimiento;
        this.monto = monto;
        this.fechaHora = LocalDateTime.now();
    }

    public int getIdTransaccion() {
        return idTransaccion;
    }

    public void setIdTransaccion(int idTransaccion) {
        this.idTransaccion = idTransaccion;
    }

    public Cuenta getCuenta() {
        return cuenta;
    }

    public TipoMovimiento getTipoMovimiento() {
        return tipoMovimiento;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    @Override
    public String toString() {
        return "Transaccion{id=" + idTransaccion
                + ", tipo=" + tipoMovimiento
                + ", monto=" + monto
                + ", fecha=" + fechaHora + "}";
    }
}
