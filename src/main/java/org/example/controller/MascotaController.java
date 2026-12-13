package org.example.controller;

import org.example.dao.DAOFactory;
import org.example.dao.MascotaDAO;
import org.example.model.Mascota;
import org.example.model.MascotaFactory;

import java.time.LocalDate;
import java.util.List;

public class MascotaController {

    private static final int EDAD_MAXIMA = 30;

    private final MascotaDAO mascotaDAO;

    // Constructor por defecto: pide los DAOs a la fábrica (no conoce las implementaciones)
    public MascotaController() {
        this(DAOFactory.getInstancia().crearMascotaDAO());
    }

    // Constructor con inyección de dependencias (se usa en los tests)
    public MascotaController(MascotaDAO mascotaDAO) {
        this.mascotaDAO = mascotaDAO;
    }

    public List<Mascota> listarMascotas() {
        return mascotaDAO.obtenerTodas();
    }

    public String[] getEspecies() {
        return MascotaFactory.ESPECIES;
    }

    public Mascota registrarMascota(String nombre, String especie, LocalDate fechaNac, String pesoTexto) {
        Mascota mascota = construirValidada(null, nombre, especie, fechaNac, pesoTexto);
        mascotaDAO.guardar(mascota);
        return mascota;
    }

    public Mascota modificarMascota(Long id, String nombre, String especie, LocalDate fechaNac, String pesoTexto) {
        if (id == null || mascotaDAO.buscarPorId(id) == null) {
            throw new IllegalArgumentException("La mascota que intenta modificar no existe.");
        }

        Mascota mascota = construirValidada(id, nombre, especie, fechaNac, pesoTexto);
        mascotaDAO.actualizar(mascota);
        return mascota;
    }

    public void eliminarMascota(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Debe seleccionar una mascota.");
        }

        // Integridad referencial: no se borra una mascota que figura en adopciones
        int adopciones = mascotaDAO.contarAdopciones(id);
        if (adopciones > 0) {
            throw new IllegalStateException("No se puede eliminar la mascota porque tiene "
                    + adopciones + " adopción(es) registrada(s).");
        }

        mascotaDAO.eliminar(id);
    }

    // Valida los datos y crea la subclase correcta según la especie
    private Mascota construirValidada(Long id, String nombre, String especie, LocalDate fechaNac, String pesoTexto) {
        nombre = nombre == null ? "" : nombre.trim();

        if (nombre.isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        if (!nombre.matches("[\\p{L} ]{2,50}")) {
            throw new IllegalArgumentException("El nombre solo puede tener letras y espacios (entre 2 y 50).");
        }
        if (especie == null || especie.isBlank()) {
            throw new IllegalArgumentException("Debe elegir una especie.");
        }
        if (fechaNac == null) {
            throw new IllegalArgumentException("La fecha de nacimiento es obligatoria.");
        }
        if (fechaNac.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de nacimiento no puede ser futura.");
        }
        if (fechaNac.isBefore(LocalDate.now().minusYears(EDAD_MAXIMA))) {
            throw new IllegalArgumentException("La mascota no puede tener más de " + EDAD_MAXIMA + " años.");
        }

        double peso;
        try {
            peso = Double.parseDouble(pesoTexto.trim().replace(",", "."));
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException("El peso debe ser un número válido.");
        }

        Mascota mascota = MascotaFactory.crear(id, especie, nombre, fechaNac, peso);

        // El peso máximo depende de la especie (polimorfismo)
        if (peso <= 0 || peso > mascota.getPesoMaximo()) {
            throw new IllegalArgumentException("El peso para " + mascota.getEspecie().toLowerCase()
                    + " debe ser mayor a 0 y menor o igual a " + mascota.getPesoMaximo() + " kg.");
        }

        return mascota;
    }
}
