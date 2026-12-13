package org.example.fakes;

import org.example.dao.EmpleadoDAO;
import org.example.model.Empleado;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmpleadoDAOFake implements EmpleadoDAO {

    private final List<Empleado> empleados = new ArrayList<>();
    private long siguienteId = 1;

    @Override
    public void guardar(Empleado empleado) {
        empleado.setId(siguienteId++);
        empleados.add(empleado);
    }

    @Override
    public Optional<Empleado> buscarPorUsuarioYPassword(String usuario, String passwordHash) {
        return empleados.stream()
                .filter(e -> e.getUsuario().equals(usuario) && e.getPassword().equals(passwordHash))
                .findFirst();
    }

    @Override
    public boolean existeUsuario(String usuario) {
        return empleados.stream().anyMatch(e -> e.getUsuario().equals(usuario));
    }

    @Override
    public List<Empleado> obtenerTodos() {
        return new ArrayList<>(empleados);
    }

    @Override
    public List<Empleado> buscarPorNombre(String texto) {
        return empleados.stream()
                .filter(e -> e.getNombre().toLowerCase().contains(texto.toLowerCase()))
                .toList();
    }
}
