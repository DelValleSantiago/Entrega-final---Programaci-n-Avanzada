package org.example.fakes;

import org.example.dao.AdopcionDAO;
import org.example.model.Adopcion;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AdopcionDAOFake implements AdopcionDAO {

    private final List<Adopcion> adopciones = new ArrayList<>();

    @Override
    public void guardar(Adopcion adopcion) {
        adopciones.add(adopcion);
    }

    @Override
    public List<Adopcion> obtenerTodas() {
        return new ArrayList<>(adopciones);
    }

    @Override
    public List<Adopcion> obtenerPorRangoFechas(LocalDate desde, LocalDate hasta) {
        return adopciones.stream()
                .filter(a -> !a.getFechaAdopcion().isBefore(desde) && !a.getFechaAdopcion().isAfter(hasta))
                .toList();
    }
}
