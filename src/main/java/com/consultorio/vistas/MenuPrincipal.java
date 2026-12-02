package com.consultorio.vistas;

import javax.swing.*;
import java.awt.*;

public class MenuPrincipal extends JFrame {

    public MenuPrincipal() {
        setTitle("Sistema de Gestión de Consultorio Médico");
        setSize(1150, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JLabel titulo = new JLabel("CONSULTORIO MÉDICO", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 24));
        titulo.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));
        titulo.setForeground(new Color(128, 0, 64));

        JTabbedPane pestañas = new JTabbedPane();
        pestañas.addTab("Pacientes", new PacientesPanel());
        pestañas.addTab("Personal", new PersonalPanel());
        pestañas.addTab("Citas", new CitasPanel());
        pestañas.addTab("Procesos de negocio", new ProcesosPanel());
        pestañas.addTab("Informes", new ReportesPanel());

        add(titulo, BorderLayout.NORTH);
        add(pestañas, BorderLayout.CENTER);
    }
}
