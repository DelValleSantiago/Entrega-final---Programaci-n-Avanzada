package org.example.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MascotaTest {

    @Test
    void cadaSubclaseDevuelveSuEspecie() {
        assertEquals("Perro", new Perro(1L, "Firulais", LocalDate.now().minusYears(3), 10).getEspecie());
        assertEquals("Gato", new Gato(2L, "Michi", LocalDate.now().minusYears(3), 4).getEspecie());
        assertEquals("Conejo", new Conejo(3L, "Tambor", LocalDate.now().minusYears(3), 2).getEspecie());
        assertEquals("Ave", new Ave(4L, "Piolin", LocalDate.now().minusYears(3), 0.1).getEspecie());
    }

    @Test
    void lasRecomendacionesDependenDeLaEspecie() {
        Mascota perro = new Perro(1L, "Firulais", LocalDate.now().minusYears(3), 10);
        Mascota gato = new Gato(2L, "Michi", LocalDate.now().minusYears(3), 4);

        List<String> recPerro = perro.obtenerRecomendaciones();
        List<String> recGato = gato.obtenerRecomendaciones();

        assertTrue(recPerro.stream().anyMatch(r -> r.contains("Paseos")));
        assertTrue(recGato.stream().anyMatch(r -> r.contains("arenero")));
        assertNotEquals(recPerro, recGato);
    }

    @Test
    void unaMascotaTieneVariasRecomendaciones() {
        Mascota conejo = new Conejo(1L, "Tambor", LocalDate.now().minusYears(2), 2);

        // 2 generales + 3 propias de la especie
        assertEquals(5, conejo.obtenerRecomendaciones().size());
    }

    @Test
    void unCachorroRecibeRecomendacionExtra() {
        Mascota cachorro = new Perro(1L, "Luna", LocalDate.now().minusMonths(4), 5);

        assertTrue(cachorro.esCachorro());
        assertTrue(cachorro.obtenerRecomendaciones().stream().anyMatch(r -> r.startsWith("Cachorro")));
    }

    @Test
    void unGatoMayorRecibeSuRecomendacionPropia() {
        Mascota gatoMayor = new Gato(1L, "Garfield", LocalDate.now().minusYears(12), 6);

        assertTrue(gatoMayor.esAdultoMayor());
        assertTrue(gatoMayor.obtenerRecomendaciones().stream().anyMatch(r -> r.startsWith("Gato mayor")));
    }

    @Test
    void elPesoMaximoDependeDeLaEspecie() {
        assertTrue(new Perro(null, "A", LocalDate.now(), 1).getPesoMaximo()
                > new Ave(null, "B", LocalDate.now(), 1).getPesoMaximo());
    }

    @Test
    void laFabricaCreaLaSubclaseCorrecta() {
        assertInstanceOf(Perro.class, MascotaFactory.crear(1L, "Perro", "A", LocalDate.now(), 1));
        assertInstanceOf(Gato.class, MascotaFactory.crear(1L, "gato", "A", LocalDate.now(), 1));
        assertInstanceOf(Conejo.class, MascotaFactory.crear(1L, "CONEJO", "A", LocalDate.now(), 1));
        assertInstanceOf(Ave.class, MascotaFactory.crear(1L, "Ave", "A", LocalDate.now(), 1));
    }

    @Test
    void laFabricaRechazaEspeciesDesconocidas() {
        assertThrows(IllegalArgumentException.class,
                () -> MascotaFactory.crear(1L, "Dinosaurio", "Rex", LocalDate.now(), 1));
    }
}
