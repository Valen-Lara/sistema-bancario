package com.uda.sistemabancario.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Provee la conexion a la base de datos 'sistemabancario'.
 *
 * Requiere el driver de MySQL (mysql-connector-j) en el classpath.
 * Ajustar USUARIO y CLAVE segun tu instalacion local de MySQL.
 */
public class ConexionBD {

    private static final String URL =
            "jdbc:mysql://localhost:3306/sistemabancario?serverTimezone=America/Argentina/Mendoza";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionBD() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
