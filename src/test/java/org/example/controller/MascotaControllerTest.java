package org.example.controller;

import org.example.fakes.MascotaDAOFake;
import org.example.model.Gato;
import org.example.model.Mascota;
import org.example.model.Perro;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class MascotaControllerTest {

    private MascotaDAOFake mascotaDAO;
    private MascotaController controller;

    @BeforeEach
    void setUp() {
        mascotaDAO = new MascotaDAOFake();
        controller = new MascotaController(mascotaDAO); // se inyecta el DAO falso
    }

    @Test
    void registraUnaMascotaValidaConLaSubclaseCorrecta() {
        Mascota m = controller.registrarMascota("Firulais", "Perro", LocalDate.now().minusYears(2), "12,5");

        assertNotNull(m.getId());
        assertInstanceOf(Perro.class, m);
        assertEquals(12.5, m.getPeso());
        assertEquals(1, controller.listarMascotas().size());
    }

    @Test
    void noPermiteNombreVacio() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.registrarMascota("  ", "Perro", LocalDate.now().minusYears(1), "10"));
    }

    @Test
    void noPermiteNombreConNumeros() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.registrarMascota("Firu2", "Perro", LocalDate.now().minusYears(1), "10"));
    }

    @Test
    void noPermitePesoNoNumerico() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.registrarMascota("Michi", "Gato", LocalDate.now().minusYears(1), "abc"));
    }

    @Test
    void noPermitePesoMayorAlMaximoDeLaEspecie() {
        // 20 kg es válido para un perro pero no para un gato
        assertDoesNotThrow(
                () -> controller.registrarMascota("Rex", "Perro", LocalDate.now().minusYears(1), "20"));
        assertThrows(IllegalArgumentException.class,
                () -> controller.registrarMascota("Michi", "Gato", LocalDate.now().minusYears(1), "20"));
    }

    @Test
    void noPermiteFechaDeNacimientoFutura() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.registrarMascota("Michi", "Gato", LocalDate.now().plusDays(1), "4"));
    }

    @Test
    void modificaUnaMascotaYPuedeCambiarDeEspecie() {
        Mascota m = controller.registrarMascota("Michi", "Perro", LocalDate.now().minusYears(1), "4");

        controller.modificarMascota(m.getId(), "Michi", "Gato", LocalDate.now().minusYears(1), "4");

        assertInstanceOf(Gato.class, mascotaDAO.buscarPorId(m.getId()));
    }

    @Test
    void noModificaUnaMascotaInexistente() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.modificarMascota(99L, "Michi", "Gato", LocalDate.now().minusYears(1), "4"));
    }

    @Test
    void eliminaUnaMascotaSinAdopciones() {
        Mascota m = controller.registrarMascota("Michi", "Gato", LocalDate.now().minusYears(1), "4");

        controller.eliminarMascota(m.getId());

        assertTrue(controller.listarMascotas().isEmpty());
    }

    @Test
    void noEliminaUnaMascotaConAdopciones() {
        Mascota m = controller.registrarMascota("Michi", "Gato", LocalDate.now().minusYears(1), "4");
        mascotaDAO.simularAdopciones(m.getId(), 2);

        assertThrows(IllegalStateException.class, () -> controller.eliminarMascota(m.getId()));
        assertEquals(1, controller.listarMascotas().size());
    }
}
