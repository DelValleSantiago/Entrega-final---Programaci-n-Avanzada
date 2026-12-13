package org.example.controller;

import org.example.fakes.AdoptanteDAOFake;
import org.example.model.Adoptante;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdoptanteControllerTest {

    private AdoptanteController controller;

    @BeforeEach
    void setUp() {
        controller = new AdoptanteController(new AdoptanteDAOFake());
    }

    @Test
    void registraUnAdoptanteValido() {
        Adoptante a = controller.registrarAdoptante("Juan Perez", 30, "Av. Siempre Viva 742");

        assertNotNull(a.getId());
        assertEquals(1, controller.listarAdoptantes().size());
    }

    @Test
    void noPermiteMenoresDeEdad() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.registrarAdoptante("Juan Perez", 17, "Av. Siempre Viva 742"));
    }

    @Test
    void noPermiteCamposVacios() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.registrarAdoptante("Juan Perez", 30, "   "));
    }
}
