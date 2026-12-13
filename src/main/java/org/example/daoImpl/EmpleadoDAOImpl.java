package org.example.daoImpl;

import org.example.config.DatabaseConfig;
import org.example.dao.DAOException;
import org.example.dao.EmpleadoDAO;
import org.example.model.Empleado;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmpleadoDAOImpl implements EmpleadoDAO {

    public static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS EMPLEADO (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                usuario VARCHAR(50) NOT NULL UNIQUE,
                password VARCHAR(100) NOT NULL,
                nombre VARCHAR(100) NOT NULL
            )""";

    public EmpleadoDAOImpl() {
        crearTablaSiNoExiste();
    }

    @Override
    public void guardar(Empleado empleado) {
        String sql = "INSERT INTO EMPLEADO (usuario, password, nombre) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, empleado.getUsuario());
            ps.setString(2, empleado.getPassword());
            ps.setString(3, empleado.getNombre());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    empleado.setId(keys.getLong(1));
                }
            }

        } catch (SQLException e) {
            throw new DAOException("Error guardando empleado", e);
        }
    }

    @Override
    public Optional<Empleado> buscarPorUsuarioYPassword(String usuario, String passwordHash) {
        String sql = "SELECT id, nombre, usuario, password FROM EMPLEADO WHERE usuario = ? AND password = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usuario);
            ps.setString(2, passwordHash);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
            }

        } catch (SQLException e) {
            throw new DAOException("Error buscando empleado", e);
        }

        return Optional.empty();
    }

    @Override
    public boolean existeUsuario(String usuario) {
        String sql = "SELECT COUNT(*) FROM EMPLEADO WHERE usuario = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usuario);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new DAOException("Error verificando existencia de usuario", e);
        }
    }

    @Override
    public List<Empleado> obtenerTodos() {
        List<Empleado> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, usuario, password FROM EMPLEADO ORDER BY nombre";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }

        } catch (SQLException e) {
            throw new DAOException("Error obteniendo empleados", e);
        }

        return lista;
    }

    @Override
    public List<Empleado> buscarPorNombre(String texto) {
        List<Empleado> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, usuario, password FROM EMPLEADO " +
                "WHERE LOWER(nombre) LIKE ? ORDER BY nombre";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + texto.toLowerCase() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }

        } catch (SQLException e) {
            throw new DAOException("Error buscando empleados por nombre", e);
        }

        return lista;
    }

    private Empleado mapear(ResultSet rs) throws SQLException {
        return new Empleado(
                rs.getLong("id"),
                rs.getString("nombre"),
                rs.getString("usuario"),
                rs.getString("password")
        );
    }

    // Cada DAO se asegura de que su tabla exista (así se puede reutilizar solo)
    private void crearTablaSiNoExiste() {
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement()) {

            st.executeUpdate(CREATE_TABLE);

        } catch (SQLException e) {
            throw new DAOException("Error creando la tabla EMPLEADO", e);
        }
    }
}
