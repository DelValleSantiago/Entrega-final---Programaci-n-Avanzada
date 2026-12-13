package org.example.controller;

import org.example.fakes.EmpleadoDAOFake;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthControllerTest {

    private EmpleadoDAOFake empleadoDAO;
    private AuthController controller;

    @BeforeEach
    void setUp() {
        empleadoDAO = new EmpleadoDAOFake();
        controller = new AuthController(empleadoDAO);
    }

    @AfterEach
    void tearDown() {
        Sesion.cerrar();
    }

    @Test
    void registraYLuegoPuedeIniciarSesion() {
        controller.registrar("Santiago Del Valle", "santi", "secreto1", "secreto1");

        assertTrue(controller.login("santi", "secreto1"));
        assertTrue(Sesion.hayEmpleadoLogueado());
        assertEquals("santi", Sesion.getEmpleadoActual().getUsuario());
    }

    @Test
    void laContraseniaNoSeGuardaEnTextoPlano() {
        controller.registrar("Santiago Del Valle", "santi", "secreto1", "secreto1");

        assertNotEquals("secreto1", empleadoDAO.obtenerTodos().get(0).getPassword());
    }

    @Test
    void loginIncorrectoNoIniciaSesion() {
        controller.registrar("Santiago Del Valle", "santi", "secreto1", "secreto1");

        assertFalse(controller.login("santi", "otraClave"));
        assertFalse(Sesion.hayEmpleadoLogueado());
    }

    @Test
    void noPermiteUsuarioRepetido() {
        controller.registrar("Santiago Del Valle", "santi", "secreto1", "secreto1");

        assertThrows(IllegalArgumentException.class,
                () -> controller.registrar("Otro Nombre", "santi", "secreto2", "secreto2"));
    }

    @Test
    void lasContraseniasDebenCoincidir() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.registrar("Santiago Del Valle", "santi", "secreto1", "secreto2"));
    }
}
