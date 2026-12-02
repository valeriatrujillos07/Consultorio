package com.consultorio.vistas;

import com.consultorio.conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PacientesPanel extends CrudPanel {

    public PacientesPanel() {
        super("Administración de pacientes",
                new String[]{"ID", "NSS", "Sexo", "Nacimiento", "Nombre",
                        "Dirección", "Altura", "Peso", "Otros datos"},
                new String[]{"NSS", "Sexo (M/F/O)", "Nacimiento (AAAA-MM-DD)",
                        "Nombre completo", "Dirección", "Altura (cm)", "Peso (kg)",
                        "Otros datos"});
    }

    @Override
    protected String consultaListado() {
        return "SELECT patient_id, nhs_number, gender, date_of_birth, patient_name, " +
                "patient_address, height, weight, other_patient_details FROM patient ORDER BY patient_id";
    }

    @Override
    protected void insertar(String[] v) throws SQLException {
        String sql = "INSERT INTO patient (nhs_number, gender, date_of_birth, patient_name, " +
                "patient_address, height, weight, other_patient_details) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = ConexionBD.conectar(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, v[0]);
            p.setString(2, v[1].isBlank() ? null : v[1].toUpperCase());
            p.setDate(3, java.sql.Date.valueOf(v[2]));
            p.setString(4, v[3]);
            p.setString(5, v[4]);
            p.setBigDecimal(6, v[5].isBlank() ? null : new java.math.BigDecimal(v[5]));
            p.setBigDecimal(7, v[6].isBlank() ? null : new java.math.BigDecimal(v[6]));
            p.setString(8, v[7]);
            p.executeUpdate();
        }
    }

    @Override
    protected void modificar(int id, String[] v) throws SQLException {
        String sql = "UPDATE patient SET nhs_number=?, gender=?, date_of_birth=?, patient_name=?, " +
                "patient_address=?, height=?, weight=?, other_patient_details=? WHERE patient_id=?";
        try (Connection c = ConexionBD.conectar(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, v[0]);
            p.setString(2, v[1].isBlank() ? null : v[1].toUpperCase());
            p.setDate(3, java.sql.Date.valueOf(v[2]));
            p.setString(4, v[3]);
            p.setString(5, v[4]);
            p.setBigDecimal(6, v[5].isBlank() ? null : new java.math.BigDecimal(v[5]));
            p.setBigDecimal(7, v[6].isBlank() ? null : new java.math.BigDecimal(v[6]));
            p.setString(8, v[7]);
            p.setInt(9, id);
            p.executeUpdate();
        }
    }

    @Override
    protected void borrar(int id) throws SQLException {
        try (Connection c = ConexionBD.conectar();
             PreparedStatement p = c.prepareStatement("DELETE FROM patient WHERE patient_id=?")) {
            p.setInt(1, id);
            p.executeUpdate();
        }
    }
}
