package org.example.model;

import java.time.LocalDate;
import java.util.List;

public class Perro extends Mascota {

    public Perro(Long id, String nombre, LocalDate fechaNacimiento, double peso) {
        super(id, nombre, fechaNacimiento, peso);
    }

    @Override
    public String getEspecie() {
        return "Perro";
    }

    @Override
    public double getPesoMaximo() {
        return 100;
    }

    @Override
    public int getEdadAdultoMayor() {
        return 8;
    }

    @Override
    protected List<String> getRecomendacionesEspecie() {
        return List.of(
                "Paseos diarios y actividad física acorde a su tamaño.",
                "Desparasitación interna y externa (pulgas y garrapatas).",
                "Alimentación balanceada según su peso."
        );
    }

    @Override
    protected String getRecomendacionCachorro() {
        return "Cachorro: completar el plan de vacunas antes de salir a la calle y empezar la socialización.";
    }
}
