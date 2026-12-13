package org.example.view;

import org.example.controller.AuthController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RegistroEmpleadoDialog extends JDialog {

    private final AuthController authController;

    private JTextField txtNombre;
    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmacion;

    public RegistroEmpleadoDialog(JFrame padre) {
        super(padre, "Registrar Empleado", true);
        this.authController = new AuthController();

        setSize(420, 320);
        setResizable(false);
        setLocationRelativeTo(padre);

        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        add(EstiloUI.crearEncabezado("Nuevo empleado", null), BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(new EmptyBorder(15, 25, 5, 25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        txtNombre = new JTextField(15);
        txtUsuario = new JTextField(15);
        txtPassword = new JPasswordField(15);
        txtConfirmacion = new JPasswordField(15);

        EstiloUI.agregarCampo(formulario, gbc, 0, "Nombre completo:", txtNombre);
        EstiloUI.agregarCampo(formulario, gbc, 1, "Usuario:", txtUsuario);
        EstiloUI.agregarCampo(formulario, gbc, 2, "Contraseña:", txtPassword);
        EstiloUI.agregarCampo(formulario, gbc, 3, "Repetir contraseña:", txtConfirmacion);
        add(formulario, BorderLayout.CENTER);

        JButton btnRegistrar = EstiloUI.crearBotonPrincipal("Registrar");
        JButton btnCancelar = EstiloUI.crearBoton("Cancelar");

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        botones.add(btnCancelar);
        botones.add(btnRegistrar);
        add(botones, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnRegistrar);

        btnRegistrar.addActionListener(e -> registrar());
        btnCancelar.addActionListener(e -> dispose());
    }

    private void registrar() {
        String nombre = txtNombre.getText();
        String usuario = txtUsuario.getText();
        String password = new String(txtPassword.getPassword());
        String confirmacion = new String(txtConfirmacion.getPassword());

        // Validación rápida en la vista: campos vacíos
        if (nombre.isBlank() || usuario.isBlank() || password.isEmpty() || confirmacion.isEmpty()) {
            EstiloUI.mostrarAdvertencia(this, "Todos los campos son obligatorios.");
            return;
        }

        try {
            authController.registrar(nombre, usuario, password, confirmacion);
            EstiloUI.mostrarInfo(this, "Empleado registrado con éxito.");
            dispose();

        } catch (IllegalArgumentException ex) {
            EstiloUI.mostrarAdvertencia(this, ex.getMessage());
        } catch (RuntimeException ex) {
            EstiloUI.mostrarError(this, "No se pudo registrar el empleado: " + ex.getMessage());
        }
    }
}
