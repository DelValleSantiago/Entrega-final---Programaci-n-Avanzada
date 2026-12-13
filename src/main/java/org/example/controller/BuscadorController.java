package org.example.controller;

import org.example.dao.AdoptanteDAO;
import org.example.dao.DAOFactory;
import org.example.dao.EmpleadoDAO;
import org.example.dao.MascotaDAO;
import org.example.model.Adoptante;
import org.example.model.Empleado;
import org.example.model.Mascota;
import org.example.model.ResultadoBusqueda;

import java.util.ArrayList;
import java.util.List;

public class BuscadorController {

    public static final String TODOS = "Todos";
    public static final String ADOPTANTE = "Adoptante";
    public static final String MASCOTA = "Mascota";
    public static final String EMPLEADO = "Empleado";

    private final AdoptanteDAO adoptanteDAO;
    private final MascotaDAO mascotaDAO;
    private final EmpleadoDAO empleadoDAO;

    // Constructor por defecto: pide los DAOs a la fábrica (no conoce las implementaciones)
    public BuscadorController() {
        this(
                DAOFactory.getInstancia().crearAdoptanteDAO(),
                DAOFactory.getInstancia().crearMascotaDAO(),
                DAOFactory.getInstancia().crearEmpleadoDAO()
        );
    }

    // Constructor con inyección de dependencias (se usa en los tests)
    public BuscadorController(AdoptanteDAO adoptanteDAO, MascotaDAO mascotaDAO, EmpleadoDAO empleadoDAO) {
        this.adoptanteDAO = adoptanteDAO;
        this.mascotaDAO = mascotaDAO;
        this.empleadoDAO = empleadoDAO;
    }

    public String[] getTipos() {
        return new String[]{TODOS, ADOPTANTE, MASCOTA, EMPLEADO};
    }

    // Busca en las tres entidades y junta todo en una sola lista
    public List<ResultadoBusqueda> buscar(String texto, String tipo) {
        texto = texto == null ? "" : texto.trim();

        if (texto.length() < 2) {
            throw new IllegalArgumentException("Ingrese al menos 2 caracteres para buscar.");
        }
        if (tipo == null) {
            tipo = TODOS;
        }

        List<ResultadoBusqueda> resultados = new ArrayList<>();

        if (tipo.equals(TODOS) || tipo.equals(ADOPTANTE)) {
            for (Adoptante a : adoptanteDAO.buscarPorNombre(texto)) {
                resultados.add(new ResultadoBusqueda(ADOPTANTE, a.getId(), a.getNombre(),
                        a.getEdad() + " años - " + a.getDireccion()));
            }
        }

        if (tipo.equals(TODOS) || tipo.equals(MASCOTA)) {
            for (Mascota m : mascotaDAO.buscarPorNombre(texto)) {
                resultados.add(new ResultadoBusqueda(MASCOTA, m.getId(), m.getNombre(),
                        m.getEspecie() + " - " + m.getEdadAnios() + " años - " + m.getPeso() + " kg"));
            }
        }

        if (tipo.equals(TODOS) || tipo.equals(EMPLEADO)) {
            for (Empleado e : empleadoDAO.buscarPorNombre(texto)) {
                resultados.add(new ResultadoBusqueda(EMPLEADO, e.getId(), e.getNombre(),
                        "Usuario: " + e.getUsuario()));
            }
        }

        return resultados;
    }
}
