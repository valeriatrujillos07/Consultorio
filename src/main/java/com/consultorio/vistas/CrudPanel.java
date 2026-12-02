package com.consultorio.vistas;

import com.consultorio.conexion.ConexionBD;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public abstract class CrudPanel extends JPanel {

    protected JTable tabla;
    protected DefaultTableModel modelo;
    protected JTextField[] campos;
    private final String[] etiquetas;

    public CrudPanel(String titulo, String[] columnas, String[] etiquetas) {
        this.etiquetas = etiquetas;
        setLayout(new BorderLayout(10, 10));

        JLabel encabezado = new JLabel(titulo);
        encabezado.setFont(new Font("Arial", Font.BOLD, 20));
        encabezado.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        add(encabezado, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(8, 8));
        JPanel formulario = new JPanel(new GridLayout(etiquetas.length, 2, 6, 6));
        formulario.setBorder(BorderFactory.createTitledBorder("Datos del registro"));

        campos = new JTextField[etiquetas.length];
        for (int i = 0; i < etiquetas.length; i++) {
            formulario.add(new JLabel(etiquetas[i]));
            campos[i] = new JTextField();
            formulario.add(campos[i]);
        }

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton agregar = new JButton("Agregar");
        JButton actualizar = new JButton("Actualizar");
        JButton eliminar = new JButton("Eliminar");
        JButton limpiar = new JButton("Limpiar");
        JButton recargar = new JButton("Recargar");

        botones.add(agregar);
        botones.add(actualizar);
        botones.add(eliminar);
        botones.add(limpiar);
        botones.add(recargar);

        JPanel superior = new JPanel(new BorderLayout());
        superior.add(formulario, BorderLayout.CENTER);
        superior.add(botones, BorderLayout.SOUTH);
        centro.add(superior, BorderLayout.NORTH);

        modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        centro.add(new JScrollPane(tabla), BorderLayout.CENTER);
        centro.setBorder(BorderFactory.createEmptyBorder(0, 12, 12, 12));
        add(centro, BorderLayout.CENTER);

        agregar.addActionListener(e -> ejecutarAgregar());
        actualizar.addActionListener(e -> ejecutarActualizar());
        eliminar.addActionListener(e -> ejecutarEliminar());
        limpiar.addActionListener(e -> limpiarCampos());
        recargar.addActionListener(e -> cargarDatos());

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) {
                int fila = tabla.getSelectedRow();
                for (int i = 0; i < campos.length; i++) {
                    Object valor = modelo.getValueAt(fila, i + 1);
                    campos[i].setText(valor == null ? "" : valor.toString());
                }
            }
        });

        cargarDatos();
    }

    protected abstract String consultaListado();
    protected abstract void insertar(String[] valores) throws SQLException;
    protected abstract void modificar(int id, String[] valores) throws SQLException;
    protected abstract void borrar(int id) throws SQLException;

    protected int obtenerIdSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            throw new IllegalArgumentException("Selecciona un registro de la tabla.");
        }
        return Integer.parseInt(modelo.getValueAt(fila, 0).toString());
    }

    protected String[] obtenerValores() {
        String[] valores = new String[campos.length];
        for (int i = 0; i < campos.length; i++) {
            valores[i] = campos[i].getText().trim();
        }
        return valores;
    }

    public final void cargarDatos() {
        modelo.setRowCount(0);
        try (Connection conexion = ConexionBD.conectar();
             Statement sentencia = conexion.createStatement();
             ResultSet resultado = sentencia.executeQuery(consultaListado())) {

            int cantidadColumnas = resultado.getMetaData().getColumnCount();
            while (resultado.next()) {
                Object[] fila = new Object[cantidadColumnas];
                for (int i = 0; i < cantidadColumnas; i++) {
                    fila[i] = resultado.getObject(i + 1);
                }
                modelo.addRow(fila);
            }
        } catch (SQLException ex) {
            mostrarError(ex);
        }
    }

    private void ejecutarAgregar() {
        try {
            insertar(obtenerValores());
            JOptionPane.showMessageDialog(this, "Registro agregado correctamente.");
            limpiarCampos();
            cargarDatos();
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void ejecutarActualizar() {
        try {
            int id = obtenerIdSeleccionado();
            modificar(id, obtenerValores());
            JOptionPane.showMessageDialog(this, "Registro actualizado correctamente.");
            limpiarCampos();
            cargarDatos();
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void ejecutarEliminar() {
        try {
            int id = obtenerIdSeleccionado();
            int opcion = JOptionPane.showConfirmDialog(this,
                    "¿Seguro que deseas eliminar el registro seleccionado?",
                    "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
            if (opcion == JOptionPane.YES_OPTION) {
                borrar(id);
                JOptionPane.showMessageDialog(this, "Registro eliminado.");
                limpiarCampos();
                cargarDatos();
            }
        } catch (Exception ex) {
            mostrarError(ex);
        }
    }

    private void limpiarCampos() {
        for (JTextField campo : campos) {
            campo.setText("");
        }
        tabla.clearSelection();
    }

    protected void mostrarError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
