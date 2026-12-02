package com.consultorio.vistas;

import com.consultorio.conexion.ConexionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class PersonalPanel extends CrudPanel {

    public PersonalPanel() {
        super("Administración del personal",
                new String[]{"ID", "Categoría", "Rol", "Sexo", "Nombre", "Segundo nombre",
                        "Apellidos", "Preparación", "Nacimiento", "Detalles"},
                new String[]{"Categoría (MED/ENF/ADM/ESP)", "Rol (DOC_GEN/PEDIAT/CARDIO/ENF_JEF/RECEP)",
                        "Sexo (M/F/O)", "Nombre", "Segundo nombre", "Apellidos",
                        "Preparación profesional", "Nacimiento (AAAA-MM-DD)", "Otros detalles"});
    }

    @Override
    protected String consultaListado() {
        return "SELECT staff_id, staff_category_code, role_code, gender, staff_first_name, " +
                "staff_middle_name, staff_last_name, staff_qualifications, staff_birth_date, " +
                "other_staff_details FROM staff ORDER BY staff_id";
    }

    @Override
    protected void insertar(String[] v) throws SQLException {
        String sql = "INSERT INTO staff (staff_category_code, role_code, gender, staff_first_name, " +
                "staff_middle_name, staff_last_name, staff_qualifications, staff_birth_date, other_staff_details) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = ConexionBD.conectar(); PreparedStatement p = c.prepareStatement(sql)) {
            llenar(p, v);
            p.executeUpdate();
        }
    }

    @Override
    protected void modificar(int id, String[] v) throws SQLException {
        String sql = "UPDATE staff SET staff_category_code=?, role_code=?, gender=?, staff_first_name=?, " +
                "staff_middle_name=?, staff_last_name=?, staff_qualifications=?, staff_birth_date=?, " +
                "other_staff_details=? WHERE staff_id=?";
        try (Connection c = ConexionBD.conectar(); PreparedStatement p = c.prepareStatement(sql)) {
            llenar(p, v);
            p.setInt(10, id);
            p.executeUpdate();
        }
    }

    private void llenar(PreparedStatement p, String[] v) throws SQLException {
        p.setString(1, v[0]);
        p.setString(2, v[1]);
        p.setString(3, v[2].isBlank() ? null : v[2].toUpperCase());
        p.setString(4, v[3]);
        p.setString(5, v[4].isBlank() ? null : v[4]);
        p.setString(6, v[5]);
        p.setString(7, v[6]);
        p.setDate(8, v[7].isBlank() ? null : java.sql.Date.valueOf(v[7]));
        p.setString(9, v[8]);
    }

    @Override
    protected void borrar(int id) throws SQLException {
        try (Connection c = ConexionBD.conectar();
             PreparedStatement p = c.prepareStatement("DELETE FROM staff WHERE staff_id=?")) {
            p.setInt(1, id);
            p.executeUpdate();
        }
    }
}
