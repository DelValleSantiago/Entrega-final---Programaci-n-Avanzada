package org.example.controller;

import org.example.dao.AdopcionDAO;
import org.example.dao.DAOFactory;
import org.example.dao.ReporteDAO;
import org.example.model.Adopcion;
import org.example.model.ItemReporte;

import java.time.LocalDate;
import java.util.List;

public class ReporteController {

    private static final int TOP_MASCOTAS = 3;

    private final ReporteDAO reporteDAO;
    private final AdopcionDAO adopcionDAO;

    // Constructor por defecto: pide los DAOs a la fábrica (no conoce las implementaciones)
    public ReporteController() {
        this(
                DAOFactory.getInstancia().crearReporteDAO(),
                DAOFactory.getInstancia().crearAdopcionDAO()
        );
    }

    // Constructor con inyección de dependencias (se usa en los tests)
    public ReporteController(ReporteDAO reporteDAO, AdopcionDAO adopcionDAO) {
        this.reporteDAO = reporteDAO;
        this.adopcionDAO = adopcionDAO;
    }

    public List<ItemReporte> topMascotasMasAdoptadas() {
        return reporteDAO.mascotasMasAdoptadas(TOP_MASCOTAS);
    }

    public List<ItemReporte> empleadosConMasAdopciones() {
        return reporteDAO.empleadosConMasAdopciones();
    }

    public List<ItemReporte> adopcionesPorEspecie() {
        return reporteDAO.adopcionesPorEspecie();
    }

    public List<Adopcion> adopcionesEntreFechas(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) {
            throw new IllegalArgumentException("Debe indicar las dos fechas.");
        }
        if (desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha \"desde\" no puede ser posterior a la fecha \"hasta\".");
        }
        return adopcionDAO.obtenerPorRangoFechas(desde, hasta);
    }
}
