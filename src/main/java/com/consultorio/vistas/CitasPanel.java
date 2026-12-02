package com.consultorio.vistas;

import com.consultorio.conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;

public class CitasPanel extends CrudPanel {

    public CitasPanel() {
        super("Administración de citas",
                new String[]{"ID", "Estado", "ID paciente", "ID personal", "Inicio", "Fin", "Detalles"},
                new String[]{"Estado (PROG/CONF/COMP/CANC/NO_ASIS)", "ID del paciente",
                        "ID del personal médico", "Inicio (AAAA-MM-DD HH:MM:SS)",
                        "Fin (AAAA-MM-DD HH:MM:SS)", "Detalles"});
    }

    @Override
    protected String consultaListado() {
        return "SELECT appointment_id, appointment_status_code, patient_id, staff_id, " +
                "appointment_datetime, appointment_end_datetime, appointment_details " +
                "FROM appointments ORDER BY appointment_datetime";
    }

    @Override
    protected void insertar(String[] v) throws SQLException {
        String sql = "INSERT INTO appointments (appointment_status_code, patient_id, staff_id, " +
                "appointment_datetime, appointment_end_datetime, appointment_details) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = ConexionBD.conectar(); PreparedStatement p = c.prepareStatement(sql)) {
            llenar(p, v);
            p.executeUpdate();
        }
    }

    @Override
    protected void modificar(int id, String[] v) throws SQLException {
        String sql = "UPDATE appointments SET appointment_status_code=?, patient_id=?, staff_id=?, " +
                "appointment_datetime=?, appointment_end_datetime=?, appointment_details=? WHERE appointment_id=?";
        try (Connection c = ConexionBD.conectar(); PreparedStatement p = c.prepareStatement(sql)) {
            llenar(p, v);
            p.setInt(7, id);
            p.executeUpdate();
        }
    }

    private void llenar(PreparedStatement p, String[] v) throws SQLException {
        p.setString(1, v[0]);
        p.setInt(2, Integer.parseInt(v[1]));
        p.setInt(3, Integer.parseInt(v[2]));
        p.setTimestamp(4, Timestamp.valueOf(v[3]));
        p.setTimestamp(5, v[4].isBlank() ? null : Timestamp.valueOf(v[4]));
        p.setString(6, v[5]);
    }

    @Override
    protected void borrar(int id) throws SQLException {
        try (Connection c = ConexionBD.conectar();
             PreparedStatement p = c.prepareStatement("DELETE FROM appointments WHERE appointment_id=?")) {
            p.setInt(1, id);
            p.executeUpdate();
        }
    }
}
