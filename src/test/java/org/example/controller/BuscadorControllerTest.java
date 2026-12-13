package org.example.controller;

import org.example.fakes.AdoptanteDAOFake;
import org.example.fakes.EmpleadoDAOFake;
import org.example.fakes.MascotaDAOFake;
import org.example.model.Adoptante;
import org.example.model.Empleado;
import org.example.model.Gato;
import org.example.model.ResultadoBusqueda;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BuscadorControllerTest {

    private BuscadorController controller;

    @BeforeEach
    void setUp() {
        AdoptanteDAOFake adoptanteDAO = new AdoptanteDAOFake();
        MascotaDAOFake mascotaDAO = new MascotaDAOFake();
        EmpleadoDAOFake empleadoDAO = new EmpleadoDAOFake();

        adoptanteDAO.guardar(new Adoptante(null, "Mariana Lopez", 30, "Calle 1"));
        mascotaDAO.guardar(new Gato(null, "Mari", LocalDate.now().minusYears(1), 3));
        empleadoDAO.guardar(new Empleado(null, "Marcos Ruiz", "marcos", "x"));
        empleadoDAO.guardar(new Empleado(null, "Pedro Gil", "pedro", "x"));

        controller = new BuscadorController(adoptanteDAO, mascotaDAO, empleadoDAO);
    }

    @Test
    void unificaResultadosDeLasTresEntidades() {
        List<ResultadoBusqueda> resultados = controller.buscar("mar", BuscadorController.TODOS);

        assertEquals(3, resultados.size());
        assertTrue(resultados.stream().anyMatch(r -> r.getTipo().equals(BuscadorController.ADOPTANTE)));
        assertTrue(resultados.stream().anyMatch(r -> r.getTipo().equals(BuscadorController.MASCOTA)));
        assertTrue(resultados.stream().anyMatch(r -> r.getTipo().equals(BuscadorController.EMPLEADO)));
    }

    @Test
    void filtraPorTipoDeEntidad() {
        List<ResultadoBusqueda> resultados = controller.buscar("mar", BuscadorController.EMPLEADO);

        assertEquals(1, resultados.size());
        assertEquals("Marcos Ruiz", resultados.get(0).getNombre());
    }

    @Test
    void exigeAlMenosDosCaracteres() {
        assertThrows(IllegalArgumentException.class, () -> controller.buscar("m", BuscadorController.TODOS));
    }
}
