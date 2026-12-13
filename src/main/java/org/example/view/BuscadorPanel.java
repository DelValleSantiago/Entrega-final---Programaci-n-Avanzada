package org.example.view;

import org.example.controller.BuscadorController;
import org.example.model.ResultadoBusqueda;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

// La vista solo muestra los resultados, la búsqueda la hace el controlador
public class BuscadorPanel extends JPanel {

    private final BuscadorController buscadorController;

    private JTextField txtBusqueda;
    private JComboBox<String> comboTipo;
    private DefaultTableModel modeloResultados;
    private JLabel lblCantidad;

    public BuscadorPanel() {
        this.buscadorController = new BuscadorController();

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        initComponents();
    }

    private void initComponents() {
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        txtBusqueda = new JTextField(30);
        comboTipo = new JComboBox<>(buscadorController.getTipos());
        JButton btnBuscar = EstiloUI.crearBotonPrincipal("Buscar");

        barra.add(EstiloUI.crearTituloSeccion("Buscador global   "));
        barra.add(new JLabel("Nombre:"));
        barra.add(txtBusqueda);
        barra.add(new JLabel("Buscar en:"));
        barra.add(comboTipo);
        barra.add(btnBuscar);

        modeloResultados = EstiloUI.crearModeloTabla("Tipo", "ID", "Nombre", "Detalle");
        JTable tabla = EstiloUI.crearTabla(modeloResultados);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(40);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(180);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(400);

        lblCantidad = new JLabel(" ");
        lblCantidad.setFont(EstiloUI.FUENTE_NORMAL);

        add(barra, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(lblCantidad, BorderLayout.SOUTH);

        btnBuscar.addActionListener(e -> buscar());
        txtBusqueda.addActionListener(e -> buscar()); // Enter en el campo de texto
    }

    private void buscar() {
        // Validación rápida en la vista: campo vacío
        if (txtBusqueda.getText().isBlank()) {
            EstiloUI.mostrarAdvertencia(this, "Ingrese un nombre para buscar.");
            return;
        }

        try {
            List<ResultadoBusqueda> resultados = buscadorController.buscar(
                    txtBusqueda.getText(), (String) comboTipo.getSelectedItem());

            modeloResultados.setRowCount(0);
            for (ResultadoBusqueda r : resultados) {
                modeloResultados.addRow(new Object[]{r.getTipo(), r.getId(), r.getNombre(), r.getDetalle()});
            }
            lblCantidad.setText(resultados.isEmpty()
                    ? "No se encontraron resultados."
                    : "Resultados encontrados: " + resultados.size());

        } catch (IllegalArgumentException ex) {
            EstiloUI.mostrarAdvertencia(this, ex.getMessage());
        } catch (RuntimeException ex) {
            EstiloUI.mostrarError(this, "No se pudo realizar la búsqueda: " + ex.getMessage());
        }
    }
}
