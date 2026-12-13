package org.example.controller;

import org.example.dao.BackupDAO;
import org.example.dao.DAOFactory;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BackupController {

    private final BackupDAO backupDAO;

    // Constructor por defecto: pide los DAOs a la fábrica (no conoce las implementaciones)
    public BackupController() {
        this(DAOFactory.getInstancia().crearBackupDAO());
    }

    // Constructor con inyección de dependencias (se usa en los tests)
    public BackupController(BackupDAO backupDAO) {
        this.backupDAO = backupDAO;
    }

    public String getNombreSugerido() {
        return "backup_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".sql";
    }

    // Devuelve la cantidad de registros exportados
    public int generarBackup(File archivo) {
        if (archivo == null) {
            throw new IllegalArgumentException("Debe elegir un archivo de destino.");
        }
        if (!archivo.getName().toLowerCase().endsWith(".sql")) {
            archivo = new File(archivo.getParentFile(), archivo.getName() + ".sql");
        }
        return backupDAO.generarBackup(archivo);
    }
}
