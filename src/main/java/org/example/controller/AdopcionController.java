package org.example.controller;

import org.example.dao.AdopcionDAO;
import org.example.dao.AdoptanteDAO;
import org.example.dao.DAOFactory;
import org.example.dao.MascotaDAO;
import org.example.model.Adopcion;
import org.example.model.Adoptante;
import org.example.model.Empleado;
import org.example.model.Mascota;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AdopcionController {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final AdopcionDAO adopcionDAO;
    private final AdoptanteDAO adoptanteDAO;
    private final MascotaDAO mascotaDAO;

    // Constructor por defecto: pide los DAOs a la fábrica (no conoce las implementaciones)
    public AdopcionController() {
        this(
                DAOFactory.getInstancia().crearAdopcionDAO(),
                DAOFactory.getInstancia().crearAdoptanteDAO(),
                DAOFactory.getInstancia().crearMascotaDAO()
        );
    }

    // Constructor con inyección de dependencias (se usa en los tests)
    public AdopcionController(AdopcionDAO adopcionDAO, AdoptanteDAO adoptanteDAO, MascotaDAO mascotaDAO) {
        this.adopcionDAO = adopcionDAO;
        this.adoptanteDAO = adoptanteDAO;
        this.mascotaDAO = mascotaDAO;
    }

    public List<Adopcion> listarAdopciones() {
        return adopcionDAO.obtenerTodas();
    }

    // Registra la adopción y devuelve el ticket para mostrar en pantalla
    public String registrarAdopcion(Adoptante adoptanteSeleccionado, Mascota mascotaSeleccionada, LocalDate fecha) {

        Empleado empleado = Sesion.getEmpleadoActual();

        if (adoptanteSeleccionado == null || mascotaSeleccionada == null) {
            throw new IllegalArgumentException("Debe seleccionar adoptante y mascota.");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de adopción es obligatoria.");
        }
        if (fecha.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha de adopción no puede ser futura.");
        }

        // Se vuelven a leer de la base por si fueron modificados o eliminados mientras tanto
        Adoptante adoptante = adoptanteDAO.buscarPorId(adoptanteSeleccionado.getId());
        Mascota mascota = mascotaDAO.buscarPorId(mascotaSeleccionada.getId());

        if (adoptante == null) {
            throw new IllegalArgumentException("El adoptante seleccionado ya no existe.");
        }
        if (mascota == null) {
            throw new IllegalArgumentException("La mascota seleccionada ya no existe.");
        }
        if (fecha.isBefore(mascota.getFechaNacimiento())) {
            throw new IllegalArgumentException("La fecha de adopción no puede ser anterior al nacimiento de la mascota.");
        }

        Adopcion adopcion = new Adopcion(empleado, adoptante, mascota, fecha);
        adopcionDAO.guardar(adopcion);

        return generarTicket(adopcion);
    }

    private String generarTicket(Adopcion adopcion) {
        return """
               --- TICKET DE ADOPCIÓN ---
               Empleado:  %s
               Adoptante: %s
               Mascota:   %s
               Fecha:     %s
               --------------------------
               %s
               ¡Gracias por adoptar!
               """.formatted(
                adopcion.getEmpleado().getNombre(),
                adopcion.getAdoptante().getNombre(),
                adopcion.getMascota(),
                adopcion.getFechaAdopcion().format(FORMATO_FECHA),
                adopcion.getMascota().recomendarCuidado()
        );
    }
}
