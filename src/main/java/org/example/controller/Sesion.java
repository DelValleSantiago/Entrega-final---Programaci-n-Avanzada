package org.example.controller;

import org.example.model.Empleado;

// Guarda el empleado que inició sesión (antes era un Singleton dentro de Empleado)
public class Sesion {

    private static Empleado empleadoActual;

    private Sesion() {
    }

    static void iniciar(Empleado empleado) {
        empleadoActual = empleado;
    }

    public static void cerrar() {
        empleadoActual = null;
    }

    public static boolean hayEmpleadoLogueado() {
        return empleadoActual != null;
    }

    public static Empleado getEmpleadoActual() {
        if (empleadoActual == null) {
            throw new IllegalStateException("No hay un empleado logueado.");
        }
        return empleadoActual;
    }
}
