package org.example.daoImpl;

import org.example.config.DatabaseConfig;
import org.example.dao.AdoptanteDAO;
import org.example.dao.DAOException;
import org.example.model.Adoptante;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdoptanteDAOImpl implements AdoptanteDAO {

    public static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS ADOPTANTE (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                nombre VARCHAR(100) NOT NULL,
                edad INT NOT NULL CHECK (edad >= 18),
                direccion VARCHAR(200) NOT NULL
            )""";

    private static final String SELECT_BASE = "SELECT id, nombre, edad, direccion FROM ADOPTANTE";

    public AdoptanteDAOImpl() {
        crearTablaSiNoExiste();
    }

    @Override
    public void guardar(Adoptante adoptante) {
        String sql = "INSERT INTO ADOPTANTE (nombre, edad, direccion) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, adoptante.getNombre());
            ps.setInt(2, adoptante.getEdad());
            ps.setString(3, adoptante.getDireccion());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    adoptante.setId(keys.getLong(1));
                }
            }

        } catch (SQLException e) {
            throw new DAOException("Error guardando adoptante", e);
        }
    }

    @Override
    public Adoptante buscarPorId(Long id) {
        String sql = SELECT_BASE + " WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }

        } catch (SQLException e) {
            throw new DAOException("Error buscando adoptante", e);
        }

        return null;
    }

    @Override
    public List<Adoptante> obtenerTodos() {
        List<Adoptante> lista = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BASE + " ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }

        } catch (SQLException e) {
            throw new DAOException("Error obteniendo adoptantes", e);
        }

        return lista;
    }

    @Override
    public List<Adoptante> buscarPorNombre(String texto) {
        List<Adoptante> lista = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE LOWER(nombre) LIKE ? ORDER BY nombre";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + texto.toLowerCase() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }

        } catch (SQLException e) {
            throw new DAOException("Error buscando adoptantes por nombre", e);
        }

        return lista;
    }

    private Adoptante mapear(ResultSet rs) throws SQLException {
        return new Adoptante(
                rs.getLong("id"),
                rs.getString("nombre"),
                rs.getInt("edad"),
                rs.getString("direccion")
        );
    }

    // Cada DAO se asegura de que su tabla exista (así se puede reutilizar solo)
    private void crearTablaSiNoExiste() {
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement()) {

            st.executeUpdate(CREATE_TABLE);

        } catch (SQLException e) {
            throw new DAOException("Error creando la tabla ADOPTANTE", e);
        }
    }
}
