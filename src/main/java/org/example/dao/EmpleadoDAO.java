package org.example.dao;

import org.example.model.Empleado;

import java.util.List;
import java.util.Optional;

public interface EmpleadoDAO {

    void guardar(Empleado empleado);

    Optional<Empleado> buscarPorUsuarioYPassword(String usuario, String passwordHash);

    boolean existeUsuario(String usuario);

    List<Empleado> obtenerTodos();

    List<Empleado> buscarPorNombre(String texto);
}
