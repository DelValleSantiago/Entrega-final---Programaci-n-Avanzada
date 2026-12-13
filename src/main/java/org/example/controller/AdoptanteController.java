package org.example.controller;

import org.example.dao.AdoptanteDAO;
import org.example.dao.DAOFactory;
import org.example.model.Adoptante;

import java.util.List;

public class AdoptanteController {

    private final AdoptanteDAO adoptanteDAO;

    // Constructor por defecto: pide los DAOs a la fábrica (no conoce las implementaciones)
    public AdoptanteController() {
        this(DAOFactory.getInstancia().crearAdoptanteDAO());
    }

    // Constructor con inyección de dependencias (se usa en los tests)
    public AdoptanteController(AdoptanteDAO adoptanteDAO) {
        this.adoptanteDAO = adoptanteDAO;
    }

    public Adoptante registrarAdoptante(String nombre, int edad, String direccion) {
        nombre = nombre == null ? "" : nombre.trim();
        direccion = direccion == null ? "" : direccion.trim();

        if (nombre.isEmpty() || direccion.isEmpty()) {
            throw new IllegalArgumentException("Todos los campos deben completarse.");
        }
        if (!nombre.matches("[\\p{L} ]{3,100}")) {
            throw new IllegalArgumentException("El nombre solo puede tener letras y espacios (mínimo 3).");
        }
        if (edad < 18 || edad > 120) {
            throw new IllegalArgumentException("El adoptante debe ser mayor de edad (18 a 120 años).");
        }
        if (direccion.length() < 5 || direccion.length() > 200) {
            throw new IllegalArgumentException("La dirección debe tener entre 5 y 200 caracteres.");
        }

        Adoptante adoptante = new Adoptante(null, nombre, edad, direccion);
        adoptanteDAO.guardar(adoptante);
        return adoptante;
    }

    public List<Adoptante> listarAdoptantes() {
        return adoptanteDAO.obtenerTodos();
    }
}
