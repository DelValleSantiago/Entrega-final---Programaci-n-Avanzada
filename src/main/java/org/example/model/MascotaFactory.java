package org.example.model;

import java.time.LocalDate;

public class MascotaFactory {

    public static final String[] ESPECIES = {"Perro", "Gato", "Conejo", "Ave"};

    private MascotaFactory() {
    }

    // Crea la subclase que corresponde según la especie
    public static Mascota crear(Long id, String especie, String nombre, LocalDate fechaNacimiento, double peso) {
        if (especie == null) {
            throw new IllegalArgumentException("La especie es obligatoria.");
        }

        return switch (especie.toLowerCase()) {
            case "perro" -> new Perro(id, nombre, fechaNacimiento, peso);
            case "gato" -> new Gato(id, nombre, fechaNacimiento, peso);
            case "conejo" -> new Conejo(id, nombre, fechaNacimiento, peso);
            case "ave" -> new Ave(id, nombre, fechaNacimiento, peso);
            default -> throw new IllegalArgumentException("Especie no soportada: " + especie);
        };
    }
}
