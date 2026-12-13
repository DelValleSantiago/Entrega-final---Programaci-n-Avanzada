package org.example.view;

import org.example.controller.AdoptanteController;
import org.example.model.Adoptante;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdoptantePanel extends JPanel implements Refrescable {

    private final AdoptanteController adoptanteController;

    private JTextField txtNombre;
    private JSpinner spinnerEdad;
    private JTextArea txtDireccion;
    private DefaultTableModel modeloTabla;

    public AdoptantePanel() {
        this.adoptanteController = new AdoptanteController();

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        add(crearFormulario(), BorderLayout.WEST);
        add(crearListado(), BorderLayout.CENTER);

        refrescar();
    }

    private JPanel crearFormulario() {
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.setPreferredSize(new Dimension(360, 0));

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createTitledBorder("Nuevo adoptante"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        txtNombre = new JTextField(15);
        spinnerEdad = new JSpinner(new SpinnerNumberModel(18, 18, 120, 1));
        txtDireccion = new JTextArea(3, 15);
        txtDireccion.setLineWrap(true);
        txtDireccion.setWrapStyleWord(true);

        EstiloUI.agregarCampo(formulario, gbc, 0, "Nombre:", txtNombre);
        EstiloUI.agregarCampo(formulario, gbc, 1, "Edad:", spinnerEdad);
        EstiloUI.agregarCampo(formulario, gbc, 2, "Dirección:", new JScrollPane(txtDireccion));

        JButton btnGuardar = EstiloUI.crearBotonPrincipal("Guardar");
        JButton btnLimpiar = EstiloUI.crearBoton("Limpiar");

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        botones.add(btnLimpiar);
        botones.add(btnGuardar);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        formulario.add(botones, gbc);

        contenedor.add(formulario, BorderLayout.NORTH);

        btnGuardar.addActionListener(e -> guardar());
        btnLimpiar.addActionListener(e -> limpiar());

        return contenedor;
    }

    private JPanel crearListado() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.add(EstiloUI.crearTituloSeccion("Listado de adoptantes"), BorderLayout.NORTH);

        modeloTabla = EstiloUI.crearModeloTabla("ID", "Nombre", "Edad", "Dirección");
        JTable tabla = EstiloUI.crearTabla(modeloTabla);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return panel;
    }

    @Override
    public void refrescar() {
        try {
            List<Adoptante> adoptantes = adoptanteController.listarAdoptantes();

            modeloTabla.setRowCount(0);
            for (Adoptante a : adoptantes) {
                modeloTabla.addRow(new Object[]{a.getId(), a.getNombre(), a.getEdad(), a.getDireccion()});
            }
        } catch (RuntimeException ex) {
            EstiloUI.mostrarError(this, "No se pudieron cargar los adoptantes: " + ex.getMessage());
        }
    }

    private void guardar() {
        // Validación rápida en la vista: campos vacíos
        if (txtNombre.getText().isBlank() || txtDireccion.getText().isBlank()) {
            EstiloUI.mostrarAdvertencia(this, "Todos los campos deben completarse.");
            return;
        }

        try {
            adoptanteController.registrarAdoptante(
                    txtNombre.getText(),
                    (int) spinnerEdad.getValue(),
                    txtDireccion.getText()
            );
            EstiloUI.mostrarInfo(this, "Adoptante registrado con éxito.");
            limpiar();
            refrescar();

        } catch (IllegalArgumentException ex) {
            EstiloUI.mostrarAdvertencia(this, ex.getMessage());
        } catch (RuntimeException ex) {
            EstiloUI.mostrarError(this, "No se pudo guardar el adoptante: " + ex.getMessage());
        }
    }

    private void limpiar() {
        txtNombre.setText("");
        spinnerEdad.setValue(18);
        txtDireccion.setText("");
        txtNombre.requestFocusInWindow();
    }
}
