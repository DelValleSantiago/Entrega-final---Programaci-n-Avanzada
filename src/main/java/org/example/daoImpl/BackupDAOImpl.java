package org.example.daoImpl;

import org.example.config.DatabaseConfig;
import org.example.dao.BackupDAO;
import org.example.dao.DAOException;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BackupDAOImpl implements BackupDAO {

    // Orden respetando las claves foráneas
    private static final List<String> TABLAS = List.of("EMPLEADO", "ADOPTANTE", "MASCOTA", "ADOPCION");

    // La estructura de cada tabla la define su propio DAO
    private static final List<String> SENTENCIAS_CREACION = List.of(
            EmpleadoDAOImpl.CREATE_TABLE,
            AdoptanteDAOImpl.CREATE_TABLE,
            MascotaDAOImpl.CREATE_TABLE,
            AdopcionDAOImpl.CREATE_TABLE
    );

    public BackupDAOImpl() {
        new AdopcionDAOImpl(); // asegura que existan todas las tablas
    }

    @Override
    public int generarBackup(File archivo) {
        int totalRegistros = 0;
        List<String> tablas = TABLAS;

        try (Connection conn = DatabaseConfig.getConnection();
             PrintWriter out = new PrintWriter(new FileWriter(archivo, StandardCharsets.UTF_8))) {

            String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
            out.println("-- Backup completo - Centro de Adopción");
            out.println("-- Generado el " + fecha);
            out.println();

            // 1) Se borran las tablas en orden inverso por las claves foráneas
            for (int i = tablas.size() - 1; i >= 0; i--) {
                out.println("DROP TABLE IF EXISTS " + tablas.get(i) + ";");
            }
            out.println();

            // 2) Estructura
            for (String create : SENTENCIAS_CREACION) {
                out.println(create + ";");
                out.println();
            }

            // 3) Datos de cada tabla
            for (String tabla : tablas) {
                out.println("-- Datos de " + tabla);
                totalRegistros += escribirInserts(conn, tabla, out);
                out.println();
            }

        } catch (SQLException e) {
            throw new DAOException("Error leyendo la base de datos para el backup", e);
        } catch (IOException e) {
            throw new DAOException("Error escribiendo el archivo de backup", e);
        }

        return totalRegistros;
    }

    private int escribirInserts(Connection conn, String tabla, PrintWriter out) throws SQLException {
        int cantidad = 0;
        long maxId = 0;

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM " + tabla + " ORDER BY id")) {

            ResultSetMetaData meta = rs.getMetaData();
            int columnas = meta.getColumnCount();

            StringBuilder nombresColumnas = new StringBuilder();
            for (int i = 1; i <= columnas; i++) {
                if (i > 1) nombresColumnas.append(", ");
                nombresColumnas.append(meta.getColumnName(i).toLowerCase());
            }

            while (rs.next()) {
                StringBuilder valores = new StringBuilder();
                for (int i = 1; i <= columnas; i++) {
                    if (i > 1) valores.append(", ");
                    valores.append(formatearValor(rs.getObject(i)));
                }

                out.println("INSERT INTO " + tabla + " (" + nombresColumnas + ") VALUES (" + valores + ");");
                maxId = Math.max(maxId, rs.getLong("id"));
                cantidad++;
            }
        }

        // Para que los próximos id sigan desde el último que había
        out.println("ALTER TABLE " + tabla + " ALTER COLUMN id RESTART WITH " + (maxId + 1) + ";");

        return cantidad;
    }

    private String formatearValor(Object valor) {
        if (valor == null) {
            return "NULL";
        }
        if (valor instanceof Number) {
            return valor.toString();
        }
        // Texto y fechas van entre comillas simples (se escapan las comillas internas)
        return "'" + valor.toString().replace("'", "''") + "'";
    }
}
