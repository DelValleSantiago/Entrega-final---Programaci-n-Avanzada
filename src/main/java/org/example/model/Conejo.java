package org.example.model;

import java.time.LocalDate;
import java.util.List;

public class Conejo extends Mascota {

    public Conejo(Long id, String nombre, LocalDate fechaNacimiento, double peso) {
        super(id, nombre, fechaNacimiento, peso);
    }

    @Override
    public String getEspecie() {
        return "Conejo";
    }

    @Override
    public double getPesoMaximo() {
        return 10;
    }

    @Override
    public int getEdadAdultoMayor() {
        return 5;
    }

    @Override
    protected List<String> getRecomendacionesEspecie() {
        return List.of(
                "Heno disponible todo el día para el desgaste de los dientes.",
                "Jaula amplia y al menos 3 horas diarias fuera de ella.",
                "Evitar alimentos con mucha azúcar."
        );
    }
}
