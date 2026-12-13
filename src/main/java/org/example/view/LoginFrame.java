package org.example.view;

import org.example.controller.AuthController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final AuthController authController;

    private JTextField txtUsuario;
    private JPasswordField txtPassword;

    public LoginFrame() {
        this.authController = new AuthController();

        setTitle("Login - Centro de Adopción");
        setSize(420, 280);
        setResizable(false);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        add(EstiloUI.crearEncabezado("Centro de Adopción", "Iniciar sesión"), BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(new EmptyBorder(20, 30, 10, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);

        txtUsuario = new JTextField(15);
        txtPassword = new JPasswordField(15);

        EstiloUI.agregarCampo(formulario, gbc, 0, "Usuario:", txtUsuario);
        EstiloUI.agregarCampo(formulario, gbc, 1, "Contraseña:", txtPassword);
        add(formulario, BorderLayout.CENTER);

        JButton btnIngresar = EstiloUI.crearBotonPrincipal("Ingresar");
        JButton btnRegistrar = EstiloUI.crearBoton("Registrar empleado");

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        botones.add(btnRegistrar);
        botones.add(btnIngresar);
        add(botones, BorderLayout.SOUTH);

        // Enter en el formulario = Ingresar
        getRootPane().setDefaultButton(btnIngresar);

        btnIngresar.addActionListener(e -> ingresar());
        btnRegistrar.addActionListener(e -> new RegistroEmpleadoDialog(this).setVisible(true));
    }

    private void ingresar() {
        String usuario = txtUsuario.getText();
        String password = new String(txtPassword.getPassword());

        // Validación rápida en la vista: campos vacíos
        if (usuario.isBlank() || password.isEmpty()) {
            EstiloUI.mostrarAdvertencia(this, "Ingrese usuario y contraseña.");
            return;
        }

        try {
            if (authController.login(usuario, password)) {
                new MenuPrincipalFrame().setVisible(true);
                dispose();
            } else {
                EstiloUI.mostrarError(this, "Usuario o contraseña incorrectos.");
                txtPassword.setText("");
            }
        } catch (IllegalArgumentException ex) {
            EstiloUI.mostrarAdvertencia(this, ex.getMessage());
        } catch (RuntimeException ex) {
            EstiloUI.mostrarError(this, "No se pudo iniciar sesión: " + ex.getMessage());
        }
    }
}
