package com.consultorio.vistas;

import com.consultorio.conexion.ConexionBD;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

public class ProcesosPanel extends JPanel {

    public ProcesosPanel() {
        setLayout(new BorderLayout(10, 10));
        JLabel titulo = new JLabel("Procesos de negocio del consultorio");
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        titulo.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        add(titulo, BorderLayout.NORTH);

        JPanel contenido = new JPanel(new GridLayout(3, 1, 10, 10));
        contenido.setBorder(BorderFactory.createEmptyBorder(12, 20, 20, 20));

        JButton consulta = new JButton("Registrar consulta clínica");
        JButton asignacion = new JButton("Asignar personal a paciente");
        JButton estado = new JButton("Cambiar estado de una cita");

        consulta.setToolTipText("Guarda signos vitales, diagnóstico y receta en una transacción.");
        asignacion.setToolTipText("Finaliza la asignación activa e inserta la nueva asignación en una transacción.");

        contenido.add(consulta);
        contenido.add(asignacion);
        contenido.add(estado);
        add(contenido, BorderLayout.CENTER);

        consulta.addActionListener(e -> registrarConsulta());
        asignacion.addActionListener(e -> asignarPersonal());
        estado.addActionListener(e -> cambiarEstadoCita());
    }

    private void registrarConsulta() {
        JTextField paciente = new JTextField();
        JTextField personal = new JTextField();
        JTextField signos = new JTextField();
        JTextField diagnostico = new JTextField();
        JTextField receta = new JTextField();

        Object[] formulario = {
                "ID del paciente:", paciente,
                "ID del personal que registra:", personal,
                "Signos vitales:", signos,
                "Diagnóstico:", diagnostico,
                "Tratamiento / receta:", receta
        };

        int opcion = JOptionPane.showConfirmDialog(this, formulario,
                "Registrar consulta clínica", JOptionPane.OK_CANCEL_OPTION);
        if (opcion != JOptionPane.OK_OPTION) return;

        String sql = "INSERT INTO patient_records " +
                "(patient_id, component_code, updated_by_staff_id, update_date, patient_record_component_details) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection c = ConexionBD.conectar()) {
            c.setAutoCommit(false);

            try (PreparedStatement p = c.prepareStatement(sql)) {
                insertarRegistro(p, paciente.getText(), personal.getText(), "SIGNOS", signos.getText());
                insertarRegistro(p, paciente.getText(), personal.getText(), "DIAG", diagnostico.getText());
                insertarRegistro(p, paciente.getText(), personal.getText(), "RECETA", receta.getText());
                c.commit();
                JOptionPane.showMessageDialog(this, "Consulta registrada correctamente.");
            } catch (Exception ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void insertarRegistro(PreparedStatement p, String paciente, String personal,
                                  String componente, String detalle) throws SQLException {
        p.setInt(1, Integer.parseInt(paciente.trim()));
        p.setString(2, componente);
        p.setInt(3, Integer.parseInt(personal.trim()));
        p.setDate(4, java.sql.Date.valueOf(LocalDate.now()));
        p.setString(5, detalle);
        p.executeUpdate();
    }

    private void asignarPersonal() {
        JTextField paciente = new JTextField();
        JTextField personal = new JTextField();
        JTextField detalle = new JTextField();

        Object[] formulario = {
                "ID del paciente:", paciente,
                "ID del personal:", personal,
                "Detalles de la asignación:", detalle
        };

        int opcion = JOptionPane.showConfirmDialog(this, formulario,
                "Asignar personal", JOptionPane.OK_CANCEL_OPTION);
        if (opcion != JOptionPane.OK_OPTION) return;

        String cerrar = "UPDATE staff_patient_associations SET association_end_date = CURRENT_DATE " +
                "WHERE patient_id = ? AND association_end_date IS NULL";
        String insertar = "INSERT INTO staff_patient_associations " +
                "(patient_id, staff_id, association_start_date, association_details) " +
                "VALUES (?, ?, CURRENT_DATE, ?)";

        try (Connection c = ConexionBD.conectar()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement p = c.prepareStatement(cerrar)) {
                    p.setInt(1, Integer.parseInt(paciente.getText().trim()));
                    p.executeUpdate();
                }
                try (PreparedStatement p = c.prepareStatement(insertar)) {
                    p.setInt(1, Integer.parseInt(paciente.getText().trim()));
                    p.setInt(2, Integer.parseInt(personal.getText().trim()));
                    p.setString(3, detalle.getText());
                    p.executeUpdate();
                }
                c.commit();
                JOptionPane.showMessageDialog(this, "Asignación registrada correctamente.");
            } catch (Exception ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void cambiarEstadoCita() {
        JTextField id = new JTextField();
        String[] estados = {"PROG", "CONF", "COMP", "CANC", "NO_ASIS"};
        JComboBox<String> estado = new JComboBox<>(estados);

        Object[] formulario = {"ID de la cita:", id, "Nuevo estado:", estado};
        int opcion = JOptionPane.showConfirmDialog(this, formulario,
                "Actualizar estado de cita", JOptionPane.OK_CANCEL_OPTION);
        if (opcion != JOptionPane.OK_OPTION) return;

        String sql = "UPDATE appointments SET appointment_status_code=? WHERE appointment_id=?";
        try (Connection c = ConexionBD.conectar(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, estado.getSelectedItem().toString());
            p.setInt(2, Integer.parseInt(id.getText().trim()));
            int filas = p.executeUpdate();
            JOptionPane.showMessageDialog(this, filas > 0 ? "Estado actualizado." : "No se encontró esa cita.");
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void mostrarError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
