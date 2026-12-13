package org.example.model;

import java.time.LocalDate;
import java.util.List;

public class Ave extends Mascota {

    public Ave(Long id, String nombre, LocalDate fechaNacimiento, double peso) {
        super(id, nombre, fechaNacimiento, peso);
    }

    @Override
    public String getEspecie() {
        return "Ave";
    }

    @Override
    public double getPesoMaximo() {
        return 3;
    }

    @Override
    public int getEdadAdultoMayor() {
        return 8;
    }

    @Override
    protected List<String> getRecomendacionesEspecie() {
        return List.of(
                "Limpiar la jaula y cambiar el agua todos los días.",
                "Ubicarla lejos de corrientes de aire y del sol directo.",
                "Dieta variada con semillas, frutas y verduras."
        );
    }

    @Override
    protected String getRecomendacionCachorro() {
        return "Pichón: alimentación especial varias veces por día.";
    }
}
