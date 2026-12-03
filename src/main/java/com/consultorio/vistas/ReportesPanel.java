package com.consultorio.vistas;

import com.consultorio.conexion.ConexionBD;
import net.sf.jasperreports.engine.*;

import javax.swing.*;
import java.awt.*;
import java.io.InputStream;
import java.sql.Connection;

public class ReportesPanel extends JPanel {

    public ReportesPanel() {
        setLayout(new BorderLayout(10, 10));
        JLabel titulo = new JLabel("Informes del consultorio");
        titulo.setFont(new Font("Arial", Font.BOLD, 20));
        titulo.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        add(titulo, BorderLayout.NORTH);

        JPanel botones = new JPanel(new GridLayout(3, 1, 10, 10));
        botones.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JButton pacientes = new JButton("Generar informe de pacientes");
        JButton citas = new JButton("Generar informe de citas");
        JButton personal = new JButton("Generar informe de actividad del personal");

        botones.add(pacientes);
        botones.add(citas);
        botones.add(personal);
        add(botones, BorderLayout.CENTER);

        pacientes.addActionListener(e -> generar("reportes/Pacientes.jrxml", "InformePacientes.pdf"));
        citas.addActionListener(e -> generar("reportes/Citas.jrxml", "InformeCitas.pdf"));
        personal.addActionListener(e -> generar("reportes/Personal.jrxml", "InformePersonal.pdf"));
    }

    private void generar(String recurso, String nombreArchivo) {
        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(new java.io.File(nombreArchivo));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        try (Connection conexion = ConexionBD.conectar();
             InputStream archivo = getClass().getClassLoader().getResourceAsStream(recurso)) {

            if (archivo == null) {
                throw new IllegalStateException("No se encontró la plantilla: " + recurso);
            }

            JasperReport reporte = JasperCompileManager.compileReport(archivo);
            JasperPrint resultado = JasperFillManager.fillReport(reporte, null, conexion);
            JasperExportManager.exportReportToPdfFile(resultado,
                    selector.getSelectedFile().getAbsolutePath());

            JOptionPane.showMessageDialog(this, "Informe PDF generado correctamente.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error al generar informe", JOptionPane.ERROR_MESSAGE);
        }
    }
}
