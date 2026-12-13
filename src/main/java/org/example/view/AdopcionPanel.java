package org.example.view;

import org.example.controller.AdopcionController;
import org.example.controller.AdoptanteController;
import org.example.controller.MascotaController;
import org.example.model.Adopcion;
import org.example.model.Adoptante;
import org.example.model.Mascota;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

// Registro de adopciones e historial
public class AdopcionPanel extends JPanel implements Refrescable {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final AdopcionController adopcionController;
    private final AdoptanteController adoptanteController;
    private final MascotaController mascotaController;

    private JComboBox<Adoptante> comboAdoptante;
    private JComboBox<Mascota> comboMascota;
    private JSpinner spinnerFecha;
    private JTextArea txtRecomendaciones;
    private DefaultTableModel modeloHistorial;

    public AdopcionPanel() {
        this.adopcionController = new AdopcionController();
        this.adoptanteController = new AdoptanteController();
        this.mascotaController = new MascotaController();

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        add(crearFormulario(), BorderLayout.WEST);
        add(crearHistorial(), BorderLayout.CENTER);

        refrescar();
    }

    private JPanel crearFormulario() {
        JPanel contenedor = new JPanel(new BorderLayout(5, 5));
        contenedor.setPreferredSize(new Dimension(380, 0));

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createTitledBorder("Registrar adopción"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        comboAdoptante = new JComboBox<>();
        comboMascota = new JComboBox<>();
        spinnerFecha = EstiloUI.crearSpinnerFecha();

        EstiloUI.agregarCampo(formulario, gbc, 0, "Adoptante:", comboAdoptante);
        EstiloUI.agregarCampo(formulario, gbc, 1, "Mascota:", comboMascota);
        EstiloUI.agregarCampo(formulario, gbc, 2, "Fecha adopción:", spinnerFecha);

        JButton btnRegistrar = EstiloUI.crearBotonPrincipal("Registrar adopción");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        formulario.add(btnRegistrar, gbc);

        txtRecomendaciones = new JTextArea(10, 20);
        txtRecomendaciones.setEditable(false);
        txtRecomendaciones.setLineWrap(true);
        txtRecomendaciones.setWrapStyleWord(true);
        txtRecomendaciones.setFont(EstiloUI.FUENTE_NORMAL);

        JScrollPane scrollRec = new JScrollPane(txtRecomendaciones);
        scrollRec.setBorder(BorderFactory.createTitledBorder("Recomendaciones para la mascota"));

        contenedor.add(formulario, BorderLayout.NORTH);
        contenedor.add(scrollRec, BorderLayout.CENTER);

        comboMascota.addActionListener(e -> mostrarRecomendaciones());
        btnRegistrar.addActionListener(e -> registrar());

        return contenedor;
    }

    private JPanel crearHistorial() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.add(EstiloUI.crearTituloSeccion("Historial de adopciones"), BorderLayout.NORTH);

        modeloHistorial = EstiloUI.crearModeloTabla("ID", "Fecha", "Mascota", "Especie", "Adoptante", "Empleado");
        JTable tabla = EstiloUI.crearTabla(modeloHistorial);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return panel;
    }

    // Recarga combos e historial: si se modificó o eliminó una mascota se ve acá al instante
    @Override
    public void refrescar() {
        try {
            Adoptante adoptanteAnterior = (Adoptante) comboAdoptante.getSelectedItem();
            Mascota mascotaAnterior = (Mascota) comboMascota.getSelectedItem();

            List<Adoptante> adoptantes = adoptanteController.listarAdoptantes();
            List<Mascota> mascotas = mascotaController.listarMascotas();

            comboAdoptante.setModel(new DefaultComboBoxModel<>(adoptantes.toArray(new Adoptante[0])));
            comboMascota.setModel(new DefaultComboBoxModel<>(mascotas.toArray(new Mascota[0])));

            // Se mantiene la selección anterior si todavía existe
            if (adoptanteAnterior != null && adoptantes.contains(adoptanteAnterior)) {
                comboAdoptante.setSelectedItem(adoptanteAnterior);
            }
            if (mascotaAnterior != null && mascotas.contains(mascotaAnterior)) {
                comboMascota.setSelectedItem(mascotaAnterior);
            }
            mostrarRecomendaciones();

            cargarHistorial();

        } catch (RuntimeException ex) {
            EstiloUI.mostrarError(this, "No se pudieron cargar los datos: " + ex.getMessage());
        }
    }

    private void cargarHistorial() {
        modeloHistorial.setRowCount(0);
        for (Adopcion a : adopcionController.listarAdopciones()) {
            modeloHistorial.addRow(new Object[]{
                    a.getId(),
                    a.getFechaAdopcion().format(FORMATO_FECHA),
                    a.getMascota().getNombre(),
                    a.getMascota().getEspecie(),
                    a.getAdoptante().getNombre(),
                    a.getEmpleado().getNombre()
            });
        }
    }

    private void mostrarRecomendaciones() {
        Mascota m = (Mascota) comboMascota.getSelectedItem();
        if (m == null) {
            txtRecomendaciones.setText("No hay mascotas cargadas.");
            return;
        }
        txtRecomendaciones.setText(m.recomendarCuidado());
        txtRecomendaciones.setCaretPosition(0);
    }

    private void registrar() {
        // Validación rápida en la vista: que haya algo seleccionado
        if (comboAdoptante.getSelectedItem() == null || comboMascota.getSelectedItem() == null) {
            EstiloUI.mostrarAdvertencia(this, "Debe seleccionar adoptante y mascota.");
            return;
        }

        try {
            String ticket = adopcionController.registrarAdopcion(
                    (Adoptante) comboAdoptante.getSelectedItem(),
                    (Mascota) comboMascota.getSelectedItem(),
                    EstiloUI.leerFecha(spinnerFecha)
            );

            JTextArea areaTicket = new JTextArea(ticket);
            areaTicket.setEditable(false);
            areaTicket.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            JOptionPane.showMessageDialog(this, new JScrollPane(areaTicket),
                    "Ticket de Adopción", JOptionPane.INFORMATION_MESSAGE);

            EstiloUI.ponerFecha(spinnerFecha, LocalDate.now());
            cargarHistorial();

        } catch (IllegalArgumentException ex) {
            EstiloUI.mostrarAdvertencia(this, ex.getMessage());
        } catch (RuntimeException ex) {
            EstiloUI.mostrarError(this, "No se pudo registrar la adopción: " + ex.getMessage());
        }
    }
}
