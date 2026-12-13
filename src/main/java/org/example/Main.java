package org.example;

import org.example.config.DatosIniciales;
import org.example.dao.DAOFactory;
import org.example.daoImpl.H2DAOFactory;
import org.example.view.EstiloUI;
import org.example.view.LoginFrame;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {

        // Único lugar donde se elige la implementación de persistencia (H2)
        DAOFactory.configurar(new H2DAOFactory());

        // Cada DAO crea su tabla al instanciarse; acá solo se cargan los datos iniciales
        try {
            DatosIniciales.cargarSiEsNecesario();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(null,
                    "No se pudo conectar con la base de datos.\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Aseguramos que Swing se ejecute en el hilo de eventos
        SwingUtilities.invokeLater(() -> {
            EstiloUI.aplicarLookAndFeel();
            new LoginFrame().setVisible(true);
        });
    }
}
