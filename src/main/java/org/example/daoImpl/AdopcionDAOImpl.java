package org.example.daoImpl;

import org.example.config.DatabaseConfig;
import org.example.dao.AdopcionDAO;
import org.example.dao.DAOException;
import org.example.model.Adopcion;
import org.example.model.Adoptante;
import org.example.model.Empleado;
import org.example.model.Mascota;
import org.example.model.MascotaFactory;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AdopcionDAOImpl implements AdopcionDAO {

    public static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS ADOPCION (
                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                empleado_id BIGINT NOT NULL,
                adoptante_id BIGINT NOT NULL,
                mascota_id BIGINT NOT NULL,
                fecha_adopcion DATE NOT NULL,
                CONSTRAINT fk_adopcion_empleado FOREIGN KEY (empleado_id)
                    REFERENCES EMPLEADO(id) ON DELETE RESTRICT,
                CONSTRAINT fk_adopcion_adoptante FOREIGN KEY (adoptante_id)
                    REFERENCES ADOPTANTE(id) ON DELETE RESTRICT,
                CONSTRAINT fk_adopcion_mascota FOREIGN KEY (mascota_id)
                    REFERENCES MASCOTA(id) ON DELETE RESTRICT
            )""";

    // Se arma la adopción completa con JOIN, así los datos de la mascota,
    // el adoptante y el empleado siempre son los actuales de cada tabla
    private static final String SELECT_COMPLETO = """
            SELECT a.id, a.fecha_adopcion,
                   e.id AS emp_id, e.nombre AS emp_nombre, e.usuario AS emp_usuario,
                   ad.id AS ado_id, ad.nombre AS ado_nombre, ad.edad AS ado_edad, ad.direccion AS ado_direccion,
                   m.id AS mas_id, m.nombre AS mas_nombre, m.especie AS mas_especie,
                   m.fecha_nacimiento AS mas_fecha, m.peso AS mas_peso
            FROM ADOPCION a
            JOIN EMPLEADO e ON a.empleado_id = e.id
            JOIN ADOPTANTE ad ON a.adoptante_id = ad.id
            JOIN MASCOTA m ON a.mascota_id = m.id
            """;

    public AdopcionDAOImpl() {
        // ADOPCION tiene claves foráneas, así que primero se aseguran
        // las tablas de las que depende (cada DAO crea la suya)
        new EmpleadoDAOImpl();
        new AdoptanteDAOImpl();
        new MascotaDAOImpl();
        crearTablaSiNoExiste();
    }

    @Override
    public void guardar(Adopcion adopcion) {
        String sql = "INSERT INTO ADOPCION (empleado_id, adoptante_id, mascota_id, fecha_adopcion) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, adopcion.getEmpleado().getId());
            ps.setLong(2, adopcion.getAdoptante().getId());
            ps.setLong(3, adopcion.getMascota().getId());
            ps.setDate(4, Date.valueOf(adopcion.getFechaAdopcion()));
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DAOException("Error guardando adopción", e);
        }
    }

    @Override
    public List<Adopcion> obtenerTodas() {
        List<Adopcion> lista = new ArrayList<>();
        String sql = SELECT_COMPLETO + " ORDER BY a.fecha_adopcion DESC, a.id DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }

        } catch (SQLException e) {
            throw new DAOException("Error obteniendo adopciones", e);
        }

        return lista;
    }

    @Override
    public List<Adopcion> obtenerPorRangoFechas(LocalDate desde, LocalDate hasta) {
        List<Adopcion> lista = new ArrayList<>();
        String sql = SELECT_COMPLETO +
                " WHERE a.fecha_adopcion BETWEEN ? AND ? ORDER BY a.fecha_adopcion, a.id";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(desde));
            ps.setDate(2, Date.valueOf(hasta));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }

        } catch (SQLException e) {
            throw new DAOException("Error obteniendo adopciones por rango de fechas", e);
        }

        return lista;
    }

    private Adopcion mapear(ResultSet rs) throws SQLException {
        Empleado empleado = new Empleado(
                rs.getLong("emp_id"),
                rs.getString("emp_nombre"),
                rs.getString("emp_usuario"),
                null // la contraseña no hace falta para mostrar adopciones
        );

        Adoptante adoptante = new Adoptante(
                rs.getLong("ado_id"),
                rs.getString("ado_nombre"),
                rs.getInt("ado_edad"),
                rs.getString("ado_direccion")
        );

        Mascota mascota = MascotaFactory.crear(
                rs.getLong("mas_id"),
                rs.getString("mas_especie"),
                rs.getString("mas_nombre"),
                rs.getDate("mas_fecha").toLocalDate(),
                rs.getDouble("mas_peso")
        );

        return new Adopcion(
                rs.getLong("id"),
                empleado,
                adoptante,
                mascota,
                rs.getDate("fecha_adopcion").toLocalDate()
        );
    }

    // Cada DAO se asegura de que su tabla exista (así se puede reutilizar solo)
    private void crearTablaSiNoExiste() {
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement()) {

            st.executeUpdate(CREATE_TABLE);

        } catch (SQLException e) {
            throw new DAOException("Error creando la tabla ADOPCION", e);
        }
    }
}
