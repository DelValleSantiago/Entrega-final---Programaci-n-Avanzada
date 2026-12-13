package org.example.controller;

import org.example.dao.ReporteDAO;
import org.example.fakes.AdopcionDAOFake;
import org.example.model.Adopcion;
import org.example.model.Adoptante;
import org.example.model.Empleado;
import org.example.model.ItemReporte;
import org.example.model.Perro;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReporteControllerTest {

    private int limitePedido;
    private ReporteController controller;
    private AdopcionDAOFake adopcionDAO;

    @BeforeEach
    void setUp() {
        ReporteDAO reporteDAO = new ReporteDAO() {
            @Override
            public List<ItemReporte> mascotasMasAdoptadas(int limite) {
                limitePedido = limite;
                return List.of();
            }

            @Override
            public List<ItemReporte> empleadosConMasAdopciones() {
                return List.of();
            }

            @Override
            public List<ItemReporte> adopcionesPorEspecie() {
                return List.of(new ItemReporte("Perro", 3));
            }
        };

        adopcionDAO = new AdopcionDAOFake();
        controller = new ReporteController(reporteDAO, adopcionDAO);
    }

    @Test
    void elTopDeMascotasPideTresResultados() {
        controller.topMascotasMasAdoptadas();

        assertEquals(3, limitePedido);
    }

    @Test
    void devuelveLasAdopcionesPorEspecie() {
        assertEquals(3, controller.adopcionesPorEspecie().get(0).getCantidad());
    }

    @Test
    void filtraAdopcionesPorRangoDeFechas() {
        Empleado e = new Empleado(1L, "Admin", "admin", "x");
        Adoptante a = new Adoptante(1L, "Juan Perez", 30, "Calle 1");
        Perro p = new Perro(1L, "Firulais", LocalDate.of(2020, 1, 1), 10);
        adopcionDAO.guardar(new Adopcion(e, a, p, LocalDate.of(2025, 1, 10)));
        adopcionDAO.guardar(new Adopcion(e, a, p, LocalDate.of(2025, 6, 10)));

        List<Adopcion> resultado = controller.adopcionesEntreFechas(
                LocalDate.of(2025, 1, 1), LocalDate.of(2025, 3, 1));

        assertEquals(1, resultado.size());
    }

    @Test
    void noPermiteRangoInvertido() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.adopcionesEntreFechas(LocalDate.of(2025, 5, 1), LocalDate.of(2025, 1, 1)));
    }
}
