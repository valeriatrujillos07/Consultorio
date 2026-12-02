package com.consultorio.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    // Cambia estos datos por los de tu PostgreSQL.
    private static final String URL = "jdbc:postgresql://localhost:5432/consultorio";
    private static final String USUARIO = "postgres";
    private static final String CONTRASENA = "valeria";

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }
}
