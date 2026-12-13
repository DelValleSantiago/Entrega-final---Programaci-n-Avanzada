package org.example.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SeguridadTest {

    @Test
    void elHashNoEsLaContraseniaOriginal() {
        String hash = Seguridad.hashear("admin123");

        assertNotEquals("admin123", hash);
        assertEquals(64, hash.length()); // SHA-256 en hexadecimal
    }

    @Test
    void elMismoTextoGeneraElMismoHash() {
        assertEquals(Seguridad.hashear("clave"), Seguridad.hashear("clave"));
        assertNotEquals(Seguridad.hashear("clave"), Seguridad.hashear("Clave"));
    }
}
