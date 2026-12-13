package org.example.model;

import java.time.LocalDate;
import java.util.List;

public class Gato extends Mascota {

    public Gato(Long id, String nombre, LocalDate fechaNacimiento, double peso) {
        super(id, nombre, fechaNacimiento, peso);
    }

    @Override
    public String getEspecie() {
        return "Gato";
    }

    @Override
    public double getPesoMaximo() {
        return 15;
    }

    @Override
    public int getEdadAdultoMayor() {
        return 10;
    }

    @Override
    protected List<String> getRecomendacionesEspecie() {
        return List.of(
                "Mantener el arenero limpio todos los días.",
                "Enriquecimiento ambiental: rascadores y juguetes.",
                "Castración para evitar escapes y enfermedades."
        );
    }

    @Override
    protected String getRecomendacionAdultoMayor() {
        return "Gato mayor: controlar función renal y aumentar el consumo de agua.";
    }
}
