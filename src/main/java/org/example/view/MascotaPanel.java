package org.example.view;

import org.example.controller.MascotaController;
import org.example.model.Mascota;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// ABM de mascotas: formulario a la izquierda y listado a la derecha
public class MascotaPanel extends JPanel implements Refrescable {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final MascotaController mascotaController;

    private List<Mascota> mascotas = new ArrayList<>();
    private Long idSeleccionado = null;

    private JLabel lblId;
    private JTextField txtNombre;
    private JComboBox<String> comboEspecie;
    private JSpinner spinnerFecha;
    private JTextField txtPeso;
    private JTextArea txtRecomendaciones;
    private JButton btnEliminar;

    private DefaultTableModel modeloTabla;
    private JTable tabla;

    public MascotaPanel() {
        this.mascotaController = new MascotaController();

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        add(crearFormulario(), BorderLayout.WEST);
        add(crearListado(), BorderLayout.CENTER);

        limpiarFormulario();
        refrescar();
    }

    private JPanel crearFormulario() {
        JPanel contenedor = new JPanel(new BorderLayout(5, 5));
        contenedor.setPreferredSize(new Dimension(360, 0));

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createTitledBorder("Datos de la mascota"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        lblId = new JLabel("-");
        txtNombre = new JTextField(15);
        comboEspecie = new JComboBox<>(mascotaController.getEspecies());
        spinnerFecha = EstiloUI.crearSpinnerFecha();
        txtPeso = new JTextField(15);

        EstiloUI.agregarCampo(formulario, gbc, 0, "ID:", lblId);
        EstiloUI.agregarCampo(formulario, gbc, 1, "Nombre:", txtNombre);
        EstiloUI.agregarCampo(formulario, gbc, 2, "Especie:", comboEspecie);
        EstiloUI.agregarCampo(formulario, gbc, 3, "Fecha nacimiento:", spinnerFecha);
        EstiloUI.agregarCampo(formulario, gbc, 4, "Peso (kg):", txtPeso);

        JButton btnNuevo = EstiloUI.crearBoton("Nuevo");
        JButton btnGuardar = EstiloUI.crearBotonPrincipal("Guardar");
        btnEliminar = EstiloUI.crearBoton("Eliminar");

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        botones.add(btnNuevo);
        botones.add(btnGuardar);
        botones.add(btnEliminar);

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        formulario.add(botones, gbc);

        txtRecomendaciones = new JTextArea(10, 20);
        txtRecomendaciones.setEditable(false);
        txtRecomendaciones.setLineWrap(true);
        txtRecomendaciones.setWrapStyleWord(true);
        txtRecomendaciones.setFont(EstiloUI.FUENTE_NORMAL);

        JScrollPane scrollRec = new JScrollPane(txtRecomendaciones);
        scrollRec.setBorder(BorderFactory.createTitledBorder("Recomendaciones de cuidado"));

        contenedor.add(formulario, BorderLayout.NORTH);
        contenedor.add(scrollRec, BorderLayout.CENTER);

        btnNuevo.addActionListener(e -> {
            tabla.clearSelection();
            limpiarFormulario();
        });
        btnGuardar.addActionListener(e -> guardar());
        btnEliminar.addActionListener(e -> eliminar());

        return contenedor;
    }

    private JPanel crearListado() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.add(EstiloUI.crearTituloSeccion("Listado de mascotas"), BorderLayout.NORTH);

        modeloTabla = EstiloUI.crearModeloTabla("ID", "Nombre", "Especie", "Fecha Nac.", "Edad", "Peso (kg)");
        tabla = EstiloUI.crearTabla(modeloTabla);

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarSeleccionada();
            }
        });

        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return panel;
    }

    @Override
    public void refrescar() {
        try {
            mascotas = mascotaController.listarMascotas();
        } catch (RuntimeException ex) {
            EstiloUI.mostrarError(this, "No se pudieron cargar las mascotas: " + ex.getMessage());
            return;
        }

        modeloTabla.setRowCount(0);
        for (Mascota m : mascotas) {
            modeloTabla.addRow(new Object[]{
                    m.getId(),
                    m.getNombre(),
                    m.getEspecie(),
                    m.getFechaNacimiento().format(FORMATO_FECHA),
                    m.getEdadAnios() + " años",
                    m.getPeso()
            });
        }
        seleccionarPorId(idSeleccionado);
    }

    private void cargarSeleccionada() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            return;
        }

        // Se convierte el índice por si la tabla está ordenada
        Mascota m = mascotas.get(tabla.convertRowIndexToModel(fila));

        idSeleccionado = m.getId();
        lblId.setText(String.valueOf(m.getId()));
        txtNombre.setText(m.getNombre());
        comboEspecie.setSelectedItem(m.getEspecie());
        EstiloUI.ponerFecha(spinnerFecha, m.getFechaNacimiento());
        txtPeso.setText(String.valueOf(m.getPeso()));
        btnEliminar.setEnabled(true);

        mostrarRecomendaciones(m);
    }

    // Cada subclase de Mascota arma sus propias recomendaciones
    private void mostrarRecomendaciones(Mascota m) {
        StringBuilder sb = new StringBuilder();
        sb.append(m.getNombre()).append(" (").append(m.getEspecie()).append(", ")
                .append(m.getEdadAnios()).append(" años)\n\n");
        for (String r : m.obtenerRecomendaciones()) {
            sb.append("• ").append(r).append("\n");
        }
        txtRecomendaciones.setText(sb.toString());
        txtRecomendaciones.setCaretPosition(0);
    }

    private void guardar() {
        String nombre = txtNombre.getText();
        String especie = (String) comboEspecie.getSelectedItem();
        LocalDate fecha = EstiloUI.leerFecha(spinnerFecha);
        String peso = txtPeso.getText();

        // Validación rápida en la vista: campos vacíos
        if (nombre.isBlank() || peso.isBlank()) {
            EstiloUI.mostrarAdvertencia(this, "Complete el nombre y el peso de la mascota.");
            return;
        }

        try {
            Mascota guardada;
            if (idSeleccionado == null) {
                guardada = mascotaController.registrarMascota(nombre, especie, fecha, peso);
                EstiloUI.mostrarInfo(this, "Mascota registrada con éxito.");
            } else {
                guardada = mascotaController.modificarMascota(idSeleccionado, nombre, especie, fecha, peso);
                EstiloUI.mostrarInfo(this, "Mascota modificada con éxito.");
            }

            idSeleccionado = guardada.getId();
            refrescar();

        } catch (IllegalArgumentException ex) {
            EstiloUI.mostrarAdvertencia(this, ex.getMessage());
        } catch (RuntimeException ex) {
            EstiloUI.mostrarError(this, "No se pudo guardar la mascota: " + ex.getMessage());
        }
    }

    private void eliminar() {
        if (idSeleccionado == null) {
            EstiloUI.mostrarAdvertencia(this, "Debe seleccionar una mascota de la tabla.");
            return;
        }

        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Seguro que desea eliminar a " + txtNombre.getText() + "?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            mascotaController.eliminarMascota(idSeleccionado);
            EstiloUI.mostrarInfo(this, "Mascota eliminada.");
            limpiarFormulario();
            refrescar();

        } catch (IllegalArgumentException | IllegalStateException ex) {
            EstiloUI.mostrarAdvertencia(this, ex.getMessage());
        } catch (RuntimeException ex) {
            EstiloUI.mostrarError(this, "No se pudo eliminar la mascota: " + ex.getMessage());
        }
    }

    private void limpiarFormulario() {
        idSeleccionado = null;
        lblId.setText("(nueva)");
        txtNombre.setText("");
        comboEspecie.setSelectedIndex(0);
        EstiloUI.ponerFecha(spinnerFecha, LocalDate.now());
        txtPeso.setText("");
        txtRecomendaciones.setText("Seleccione una mascota para ver sus recomendaciones.");
        btnEliminar.setEnabled(false);
        txtNombre.requestFocusInWindow();
    }

    private void seleccionarPorId(Long id) {
        if (id == null) {
            return;
        }
        for (int i = 0; i < mascotas.size(); i++) {
            if (id.equals(mascotas.get(i).getId())) {
                int filaVista = tabla.convertRowIndexToView(i);
                tabla.setRowSelectionInterval(filaVista, filaVista);
                tabla.scrollRectToVisible(tabla.getCellRect(filaVista, 0, true));
                return;
            }
        }
        // Si ya no existe (por ejemplo, fue eliminada) se limpia el formulario
        limpiarFormulario();
    }
}
