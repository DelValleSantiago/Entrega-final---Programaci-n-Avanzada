package org.example.controller;

import org.example.fakes.AdopcionDAOFake;
import org.example.fakes.AdoptanteDAOFake;
import org.example.fakes.MascotaDAOFake;
import org.example.model.Adoptante;
import org.example.model.Empleado;
import org.example.model.Mascota;
import org.example.model.Perro;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AdopcionControllerTest {

    private AdopcionDAOFake adopcionDAO;
    private AdopcionController controller;
    private Adoptante adoptante;
    private Mascota mascota;

    @BeforeEach
    void setUp() {
        adopcionDAO = new AdopcionDAOFake();
        AdoptanteDAOFake adoptanteDAO = new AdoptanteDAOFake();
        MascotaDAOFake mascotaDAO = new MascotaDAOFake();
        controller = new AdopcionController(adopcionDAO, adoptanteDAO, mascotaDAO);

        adoptante = new Adoptante(null, "Juan Perez", 30, "Av. Siempre Viva 742");
        adoptanteDAO.guardar(adoptante);
        mascota = new Perro(null, "Firulais", LocalDate.now().minusYears(2), 10);
        mascotaDAO.guardar(mascota);

        Sesion.iniciar(new Empleado(1L, "Administrador", "admin", "x"));
    }

    @AfterEach
    void tearDown() {
        Sesion.cerrar();
    }

    @Test
    void registraLaAdopcionYDevuelveElTicket() {
        String ticket = controller.registrarAdopcion(adoptante, mascota, LocalDate.now());

        assertEquals(1, adopcionDAO.obtenerTodas().size());
        assertTrue(ticket.contains("Juan Perez"));
        assertTrue(ticket.contains("Firulais"));
        assertTrue(ticket.contains("Paseos")); // incluye las recomendaciones del perro
    }

    @Test
    void noPermiteFechaFutura() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.registrarAdopcion(adoptante, mascota, LocalDate.now().plusDays(1)));
    }

    @Test
    void noPermiteFechaAnteriorAlNacimiento() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.registrarAdopcion(adoptante, mascota, LocalDate.now().minusYears(5)));
    }

    @Test
    void noPermiteAdopcionSinMascota() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.registrarAdopcion(adoptante, null, LocalDate.now()));
    }

    @Test
    void sinEmpleadoLogueadoNoSePuedeRegistrar() {
        Sesion.cerrar();

        assertThrows(IllegalStateException.class,
                () -> controller.registrarAdopcion(adoptante, mascota, LocalDate.now()));
    }
}
