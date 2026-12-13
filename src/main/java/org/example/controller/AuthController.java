package org.example.controller;

import org.example.dao.DAOFactory;
import org.example.dao.EmpleadoDAO;
import org.example.model.Empleado;
import org.example.util.Seguridad;

import java.util.Optional;

public class AuthController {

    private final EmpleadoDAO empleadoDAO;

    // Constructor por defecto: pide los DAOs a la fábrica (no conoce las implementaciones)
    public AuthController() {
        this(DAOFactory.getInstancia().crearEmpleadoDAO());
    }

    // Constructor con inyección de dependencias (se usa en los tests)
    public AuthController(EmpleadoDAO empleadoDAO) {
        this.empleadoDAO = empleadoDAO;
    }

    public boolean login(String usuario, String password) {
        if (usuario == null || usuario.isBlank() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Ingrese usuario y contraseña.");
        }

        Optional<Empleado> emp = empleadoDAO.buscarPorUsuarioYPassword(
                usuario.trim(), Seguridad.hashear(password));

        emp.ifPresent(Sesion::iniciar);
        return emp.isPresent();
    }

    public void cerrarSesion() {
        Sesion.cerrar();
    }

    public void registrar(String nombre, String usuario, String password, String confirmacion) {
        nombre = nombre == null ? "" : nombre.trim();
        usuario = usuario == null ? "" : usuario.trim();

        if (nombre.isEmpty() || usuario.isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Todos los campos son obligatorios.");
        }
        if (!nombre.matches("[\\p{L} ]{3,100}")) {
            throw new IllegalArgumentException("El nombre solo puede tener letras y espacios (mínimo 3).");
        }
        if (!usuario.matches("[a-zA-Z0-9_]{4,20}")) {
            throw new IllegalArgumentException("El usuario debe tener entre 4 y 20 caracteres (letras, números o _).");
        }
        if (password.length() < 6) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres.");
        }
        if (!password.equals(confirmacion)) {
            throw new IllegalArgumentException("Las contraseñas no coinciden.");
        }
        if (empleadoDAO.existeUsuario(usuario)) {
            throw new IllegalArgumentException("El usuario \"" + usuario + "\" ya existe.");
        }

        empleadoDAO.guardar(new Empleado(null, nombre, usuario, Seguridad.hashear(password)));
    }
}
