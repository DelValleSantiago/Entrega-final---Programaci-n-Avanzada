package org.example.dao;

import java.io.File;

public interface BackupDAO {

    // Genera un archivo .sql con la estructura y los datos de todas las tablas
    int generarBackup(File archivo);
}
