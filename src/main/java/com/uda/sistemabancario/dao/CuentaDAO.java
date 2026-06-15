package com.uda.sistemabancario.dao;

import com.uda.sistemabancario.db.ConexionBD;
import com.uda.sistemabancario.model.CajaAhorro;
import com.uda.sistemabancario.model.Cliente;
import com.uda.sistemabancario.model.Cuenta;
import com.uda.sistemabancario.model.GeneraInteres;
import com.uda.sistemabancario.model.PlazoFijo;
import com.uda.sistemabancario.model.enums.TipoCuenta;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla Cuenta.
 *
 * Muestra polimorfismo tambien en la persistencia: al leer, segun la columna
 * tipo_cuenta reconstruye un CajaAhorro o un PlazoFijo.
 */
public class CuentaDAO {

    public Cuenta insertar(Cuenta cuenta) {
        String sql = "INSERT INTO Cuenta (id_cliente, saldo_actual, tipo_cuenta, tasa_interes) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, cuenta.getCliente().getIdCliente());
            ps.setBigDecimal(2, cuenta.consultarSaldo());
            ps.setString(3, cuenta.getTipoCuenta().name());

            // tasa_interes solo aplica a las cuentas que generan interes (PlazoFijo)
            if (cuenta instanceof GeneraInteres) {
                GeneraInteres gi = (GeneraInteres) cuenta;
                ps.setBigDecimal(4, gi.getTasaInteres());
            } else {
                ps.setNull(4, Types.DECIMAL);
            }

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    cuenta.setIdCuenta(rs.getInt(1));
                }
            }
            return cuenta;
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar cuenta: " + e.getMessage(), e);
        }
    }

    public void actualizarSaldo(Cuenta cuenta) {
        String sql = "UPDATE Cuenta SET saldo_actual = ? WHERE id_cuenta = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBigDecimal(1, cuenta.consultarSaldo());
            ps.setInt(2, cuenta.getIdCuenta());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar saldo: " + e.getMessage(), e);
        }
    }

    public List<Cuenta> listarPorCliente(Cliente cliente) {
        String sql = "SELECT id_cuenta, saldo_actual, tipo_cuenta, tasa_interes "
                + "FROM Cuenta WHERE id_cliente = ?";
        List<Cuenta> cuentas = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cliente.getIdCliente());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    cuentas.add(mapear(rs, cliente));
                }
            }
            return cuentas;
        } catch (SQLException e) {
            throw new RuntimeException("Error al listar cuentas: " + e.getMessage(), e);
        }
    }

    /** Reconstruye la subclase concreta segun tipo_cuenta. */
    private Cuenta mapear(ResultSet rs, Cliente cliente) throws SQLException {
        TipoCuenta tipo = TipoCuenta.valueOf(rs.getString("tipo_cuenta"));
        BigDecimal saldo = rs.getBigDecimal("saldo_actual");

        Cuenta cuenta;
        if (tipo == TipoCuenta.PLAZO_FIJO) {
            cuenta = new PlazoFijo(cliente, saldo, rs.getBigDecimal("tasa_interes"));
        } else {
            cuenta = new CajaAhorro(cliente, saldo);
        }
        cuenta.setIdCuenta(rs.getInt("id_cuenta"));
        return cuenta;
    }
}
