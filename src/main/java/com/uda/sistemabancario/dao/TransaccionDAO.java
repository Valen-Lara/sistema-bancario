package com.uda.sistemabancario.dao;

import com.uda.sistemabancario.db.ConexionBD;
import com.uda.sistemabancario.model.Transaccion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Acceso a datos de la tabla Transaccion.
 */
public class TransaccionDAO {

    public Transaccion insertar(Transaccion transaccion) {
        String sql = "INSERT INTO Transaccion (id_cuenta, tipo_movimiento, monto) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, transaccion.getCuenta().getIdCuenta());
            ps.setString(2, transaccion.getTipoMovimiento().name());
            ps.setBigDecimal(3, transaccion.getMonto());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    transaccion.setIdTransaccion(rs.getInt(1));
                }
            }
            return transaccion;
        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar transaccion: " + e.getMessage(), e);
        }
    }
}
