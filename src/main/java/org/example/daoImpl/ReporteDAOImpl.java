package org.example.daoImpl;

import org.example.config.DatabaseConfig;
import org.example.dao.DAOException;
import org.example.dao.ReporteDAO;
import org.example.model.ItemReporte;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReporteDAOImpl implements ReporteDAO {

    public ReporteDAOImpl() {
        // Los reportes leen de todas las tablas: el DAO de adopciones
        // se encarga de que existan (junto con las tablas relacionadas)
        new AdopcionDAOImpl();
    }

    @Override
    public List<ItemReporte> mascotasMasAdoptadas(int limite) {
        String sql = """
                SELECT m.nombre, m.especie, COUNT(a.id) AS cantidad
                FROM ADOPCION a
                JOIN MASCOTA m ON a.mascota_id = m.id
                GROUP BY m.id, m.nombre, m.especie
                ORDER BY cantidad DESC, m.nombre
                FETCH FIRST ? ROWS ONLY
                """;

        List<ItemReporte> lista = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, limite);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new ItemReporte(
                            rs.getString("nombre"),
                            rs.getString("especie"),
                            rs.getInt("cantidad")
                    ));
                }
            }

        } catch (SQLException e) {
            throw new DAOException("Error generando reporte de mascotas más adoptadas", e);
        }

        return lista;
    }

    @Override
    public List<ItemReporte> empleadosConMasAdopciones() {
        String sql = """
                SELECT e.nombre, e.usuario, COUNT(a.id) AS cantidad
                FROM ADOPCION a
                JOIN EMPLEADO e ON a.empleado_id = e.id
                GROUP BY e.id, e.nombre, e.usuario
                ORDER BY cantidad DESC, e.nombre
                """;

        List<ItemReporte> lista = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new ItemReporte(
                        rs.getString("nombre"),
                        rs.getString("usuario"),
                        rs.getInt("cantidad")
                ));
            }

        } catch (SQLException e) {
            throw new DAOException("Error generando reporte de empleados", e);
        }

        return lista;
    }

    @Override
    public List<ItemReporte> adopcionesPorEspecie() {
        String sql = """
                SELECT m.especie, COUNT(a.id) AS cantidad
                FROM ADOPCION a
                JOIN MASCOTA m ON a.mascota_id = m.id
                GROUP BY m.especie
                ORDER BY cantidad DESC, m.especie
                """;

        List<ItemReporte> lista = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new ItemReporte(rs.getString("especie"), rs.getInt("cantidad")));
            }

        } catch (SQLException e) {
            throw new DAOException("Error generando reporte de adopciones por especie", e);
        }

        return lista;
    }
}
