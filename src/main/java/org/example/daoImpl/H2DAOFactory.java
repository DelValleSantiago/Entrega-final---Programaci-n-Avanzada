package org.example.daoImpl;

import org.example.dao.AdopcionDAO;
import org.example.dao.AdoptanteDAO;
import org.example.dao.BackupDAO;
import org.example.dao.DAOFactory;
import org.example.dao.EmpleadoDAO;
import org.example.dao.MascotaDAO;
import org.example.dao.ReporteDAO;

// Implementación de la fábrica para la base H2
public class H2DAOFactory extends DAOFactory {

    @Override
    public MascotaDAO crearMascotaDAO() {
        return new MascotaDAOImpl();
    }

    @Override
    public AdoptanteDAO crearAdoptanteDAO() {
        return new AdoptanteDAOImpl();
    }

    @Override
    public EmpleadoDAO crearEmpleadoDAO() {
        return new EmpleadoDAOImpl();
    }

    @Override
    public AdopcionDAO crearAdopcionDAO() {
        return new AdopcionDAOImpl();
    }

    @Override
    public ReporteDAO crearReporteDAO() {
        return new ReporteDAOImpl();
    }

    @Override
    public BackupDAO crearBackupDAO() {
        return new BackupDAOImpl();
    }
}
