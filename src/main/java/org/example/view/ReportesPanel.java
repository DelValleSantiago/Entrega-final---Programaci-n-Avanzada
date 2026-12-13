package org.example.view;

import org.example.controller.ReporteController;
import org.example.model.Adopcion;
import org.example.model.ItemReporte;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ReportesPanel extends JPanel implements Refrescable {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ReporteController reporteController;

    private DefaultTableModel modeloTop;
    private DefaultTableModel modeloEmpleados;
    private DefaultTableModel modeloEspecies;
    private DefaultTableModel modeloRango;
    private GraficoBarrasPanel grafico;
    private JSpinner spinnerDesde;
    private JSpinner spinnerHasta;
    private JLabel lblTotalRango;

    public ReportesPanel() {
        this.reporteController = new ReporteController();

        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JTabbedPane reportes = new JTabbedPane(JTabbedPane.LEFT);
        reportes.addTab("Top 3 mascotas", crearPanelTop());
        reportes.addTab("Empleados", crearPanelEmpleados());
        reportes.addTab("Por especie", crearPanelEspecies());
        reportes.addTab("Por fechas", crearPanelRango());

        add(reportes, BorderLayout.CENTER);
        refrescar();
    }

    private JPanel crearPanelTop() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new EmptyBorder(5, 10, 5, 5));
        panel.add(EstiloUI.crearTituloSeccion("Mascotas más adoptadas (Top 3)"), BorderLayout.NORTH);

        modeloTop = EstiloUI.crearModeloTabla("Puesto", "Mascota", "Especie", "Adopciones");
        panel.add(new JScrollPane(EstiloUI.crearTabla(modeloTop)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelEmpleados() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new EmptyBorder(5, 10, 5, 5));
        panel.add(EstiloUI.crearTituloSeccion("Empleados con mayor cantidad de adopciones"), BorderLayout.NORTH);

        modeloEmpleados = EstiloUI.crearModeloTabla("Puesto", "Empleado", "Usuario", "Adopciones");
        panel.add(new JScrollPane(EstiloUI.crearTabla(modeloEmpleados)), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelEspecies() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new EmptyBorder(5, 10, 5, 5));
        panel.add(EstiloUI.crearTituloSeccion("Adopciones por especie"), BorderLayout.NORTH);

        modeloEspecies = EstiloUI.crearModeloTabla("Especie", "Adopciones");
        JScrollPane scrollTabla = new JScrollPane(EstiloUI.crearTabla(modeloEspecies));
        scrollTabla.setPreferredSize(new Dimension(250, 0));

        grafico = new GraficoBarrasPanel("Cantidad de adopciones por especie");

        panel.add(scrollTabla, BorderLayout.WEST);
        panel.add(grafico, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelRango() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(new EmptyBorder(5, 10, 5, 5));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        spinnerDesde = EstiloUI.crearSpinnerFecha();
        spinnerHasta = EstiloUI.crearSpinnerFecha();
        EstiloUI.ponerFecha(spinnerDesde, LocalDate.now().withDayOfMonth(1));
        EstiloUI.ponerFecha(spinnerHasta, LocalDate.now());
        JButton btnBuscar = EstiloUI.crearBotonPrincipal("Generar");

        filtros.add(EstiloUI.crearTituloSeccion("Adopciones entre fechas   "));
        filtros.add(new JLabel("Desde:"));
        filtros.add(spinnerDesde);
        filtros.add(new JLabel("Hasta:"));
        filtros.add(spinnerHasta);
        filtros.add(btnBuscar);

        modeloRango = EstiloUI.crearModeloTabla("ID", "Fecha", "Mascota", "Especie", "Adoptante", "Empleado");
        lblTotalRango = new JLabel(" ");
        lblTotalRango.setFont(EstiloUI.FUENTE_SUBTITULO);

        panel.add(filtros, BorderLayout.NORTH);
        panel.add(new JScrollPane(EstiloUI.crearTabla(modeloRango)), BorderLayout.CENTER);
        panel.add(lblTotalRango, BorderLayout.SOUTH);

        btnBuscar.addActionListener(e -> generarReporteRango());
        return panel;
    }

    @Override
    public void refrescar() {
        try {
            cargarRanking(modeloTop, reporteController.topMascotasMasAdoptadas());
            cargarRanking(modeloEmpleados, reporteController.empleadosConMasAdopciones());

            List<ItemReporte> especies = reporteController.adopcionesPorEspecie();
            modeloEspecies.setRowCount(0);
            for (ItemReporte item : especies) {
                modeloEspecies.addRow(new Object[]{item.getDescripcion(), item.getCantidad()});
            }
            grafico.setDatos(especies);

        } catch (RuntimeException ex) {
            EstiloUI.mostrarError(this, "No se pudieron generar los reportes: " + ex.getMessage());
        }
    }

    private void cargarRanking(DefaultTableModel modelo, List<ItemReporte> datos) {
        modelo.setRowCount(0);
        int puesto = 1;
        for (ItemReporte item : datos) {
            modelo.addRow(new Object[]{puesto++, item.getDescripcion(), item.getDetalle(), item.getCantidad()});
        }
    }

    private void generarReporteRango() {
        try {
            List<Adopcion> adopciones = reporteController.adopcionesEntreFechas(
                    EstiloUI.leerFecha(spinnerDesde),
                    EstiloUI.leerFecha(spinnerHasta)
            );

            modeloRango.setRowCount(0);
            for (Adopcion a : adopciones) {
                modeloRango.addRow(new Object[]{
                        a.getId(),
                        a.getFechaAdopcion().format(FORMATO_FECHA),
                        a.getMascota().getNombre(),
                        a.getMascota().getEspecie(),
                        a.getAdoptante().getNombre(),
                        a.getEmpleado().getNombre()
                });
            }
            lblTotalRango.setText("Total de adopciones en el período: " + adopciones.size());

        } catch (IllegalArgumentException ex) {
            EstiloUI.mostrarAdvertencia(this, ex.getMessage());
        } catch (RuntimeException ex) {
            EstiloUI.mostrarError(this, "No se pudo generar el reporte: " + ex.getMessage());
        }
    }
}
