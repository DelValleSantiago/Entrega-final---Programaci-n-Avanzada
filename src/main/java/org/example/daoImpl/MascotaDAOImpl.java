package org.example.daoImpl;

import org.example.config.DatabaseConfig;
import org.example.dao.DAOException;
import org.example.dao.MascotaDAO;
import org.example.model.Mascota;
import org.example.model.MascotaFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MascotaDAOImpl implements MascotaDAO {

    public static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS MASCOTA (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                nombre VARCHAR(100) NOT NULL,
                especie VARCHAR(50) NOT NULL,
                fecha_nacimiento DATE NOT NULL,
                peso DOUBLE NOT NULL CHECK (peso > 0)
            )""";

    private static final String SELECT_BASE =
            "SELECT id, nombre, especie, fecha_nacimiento, peso FROM MASCOTA";

    public MascotaDAOImpl() {
        crearTablaSiNoExiste();
    }

    @Override
    public void guardar(Mascota mascota) {
        String sql = "INSERT INTO MASCOTA (nombre, especie, fecha_nacimiento, peso) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, mascota.getNombre());
            ps.setString(2, mascota.getEspecie());
            ps.setDate(3, Date.valueOf(mascota.getFechaNacimiento()));
            ps.setDouble(4, mascota.getPeso());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    mascota.setId(keys.getLong(1));
                }
            }

        } catch (SQLException e) {
            throw new DAOException("Error guardando mascota", e);
        }
    }

    @Override
    public void actualizar(Mascota mascota) {
        String sql = "UPDATE MASCOTA SET nombre = ?, especie = ?, fecha_nacimiento = ?, peso = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, mascota.getNombre());
            ps.setString(2, mascota.getEspecie());
            ps.setDate(3, Date.valueOf(mascota.getFechaNacimiento()));
            ps.setDouble(4, mascota.getPeso());
            ps.setLong(5, mascota.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DAOException("Error actualizando mascota", e);
        }
    }

    @Override
    public void eliminar(Long id) {
        String sql = "DELETE FROM MASCOTA WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DAOException("Error eliminando mascota", e);
        }
    }

    @Override
    public Mascota buscarPorId(Long id) {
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
            throw new DAOException("Error buscando mascota", e);
        }

        return null;
    }

    @Override
    public List<Mascota> obtenerTodas() {
        List<Mascota> lista = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BASE + " ORDER BY nombre");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }

        } catch (SQLException e) {
            throw new DAOException("Error obteniendo mascotas", e);
        }

        return lista;
    }

    @Override
    public List<Mascota> buscarPorNombre(String texto) {
        List<Mascota> lista = new ArrayList<>();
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
            throw new DAOException("Error buscando mascotas por nombre", e);
        }

        return lista;
    }

    @Override
    public int contarAdopciones(Long mascotaId) {
        String sql = "SELECT COUNT(*) FROM ADOPCION WHERE mascota_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, mascotaId);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            throw new DAOException("Error contando adopciones de la mascota", e);
        }
    }

    // Convierte la fila actual en la subclase de Mascota que corresponda
    private Mascota mapear(ResultSet rs) throws SQLException {
        return MascotaFactory.crear(
                rs.getLong("id"),
                rs.getString("especie"),
                rs.getString("nombre"),
                rs.getDate("fecha_nacimiento").toLocalDate(),
                rs.getDouble("peso")
        );
    }

    // Cada DAO se asegura de que su tabla exista (así se puede reutilizar solo)
    private void crearTablaSiNoExiste() {
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement()) {

            st.executeUpdate(CREATE_TABLE);

        } catch (SQLException e) {
            throw new DAOException("Error creando la tabla MASCOTA", e);
        }
    }
}
