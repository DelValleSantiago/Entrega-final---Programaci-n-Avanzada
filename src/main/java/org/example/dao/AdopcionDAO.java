package org.example.dao;

import org.example.model.Adopcion;

import java.time.LocalDate;
import java.util.List;

public interface AdopcionDAO {

    void guardar(Adopcion adopcion);

    List<Adopcion> obtenerTodas();

    List<Adopcion> obtenerPorRangoFechas(LocalDate desde, LocalDate hasta);
}
