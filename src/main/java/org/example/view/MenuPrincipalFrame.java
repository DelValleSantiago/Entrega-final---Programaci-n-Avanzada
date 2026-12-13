package org.example.view;

import org.example.controller.AuthController;
import org.example.controller.BackupController;
import org.example.controller.Sesion;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;

public class MenuPrincipalFrame extends JFrame {

    private final BackupController backupController;
    private final AuthController authController;

    private JTabbedPane pestanias;

    public MenuPrincipalFrame() {
        this.backupController = new BackupController();
        this.authController = new AuthController();

        setTitle("Sistema de Adopciones");
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initComponents();
    }

    private void initComponents() {
        setJMenuBar(crearMenu());
        setLayout(new BorderLayout());

        String empleado = "Empleado: " + Sesion.getEmpleadoActual().getNombre();
        add(EstiloUI.crearEncabezado("Centro de Adopción de Mascotas", empleado), BorderLayout.NORTH);

        pestanias = new JTabbedPane();
        pestanias.setFont(EstiloUI.FUENTE_SUBTITULO);
        pestanias.addTab("Mascotas", new MascotaPanel());
        pestanias.addTab("Adoptantes", new AdoptantePanel());
        pestanias.addTab("Adopciones", new AdopcionPanel());
        pestanias.addTab("Reportes", new ReportesPanel());
        pestanias.addTab("Buscador", new BuscadorPanel());

        // Cada vez que se cambia de pestaña se recargan los datos
        pestanias.addChangeListener(e -> refrescarPestaniaActual());

        add(pestanias, BorderLayout.CENTER);
    }

    private JMenuBar crearMenu() {
        JMenuBar barra = new JMenuBar();

        JMenu menuArchivo = new JMenu("Archivo");
        JMenuItem itemBackup = new JMenuItem("Generar backup SQL...");
        JMenuItem itemCerrarSesion = new JMenuItem("Cerrar sesión");
        JMenuItem itemSalir = new JMenuItem("Salir");

        itemBackup.addActionListener(e -> generarBackup());
        itemCerrarSesion.addActionListener(e -> cerrarSesion());
        itemSalir.addActionListener(e -> System.exit(0));

        menuArchivo.add(itemBackup);
        menuArchivo.addSeparator();
        menuArchivo.add(itemCerrarSesion);
        menuArchivo.add(itemSalir);

        barra.add(menuArchivo);
        return barra;
    }

    private void refrescarPestaniaActual() {
        Component actual = pestanias.getSelectedComponent();
        if (actual instanceof Refrescable panel) {
            panel.refrescar();
        }
    }

    private void generarBackup() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar backup");
        chooser.setFileFilter(new FileNameExtensionFilter("Archivos SQL (*.sql)", "sql"));
        chooser.setSelectedFile(new File(backupController.getNombreSugerido()));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try {
            int registros = backupController.generarBackup(chooser.getSelectedFile());
            EstiloUI.mostrarInfo(this, "Backup generado correctamente.\nRegistros exportados: " + registros);
        } catch (IllegalArgumentException ex) {
            EstiloUI.mostrarAdvertencia(this, ex.getMessage());
        } catch (RuntimeException ex) {
            EstiloUI.mostrarError(this, "No se pudo generar el backup: " + ex.getMessage());
        }
    }

    private void cerrarSesion() {
        int opcion = JOptionPane.showConfirmDialog(this, "¿Desea cerrar la sesión?",
                "Cerrar sesión", JOptionPane.YES_NO_OPTION);

        if (opcion == JOptionPane.YES_OPTION) {
            authController.cerrarSesion();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }
}
