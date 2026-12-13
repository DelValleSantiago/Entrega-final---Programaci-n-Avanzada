package org.example.config;

import org.example.dao.AdopcionDAO;
import org.example.dao.AdoptanteDAO;
import org.example.dao.DAOFactory;
import org.example.dao.EmpleadoDAO;
import org.example.dao.MascotaDAO;
import org.example.model.Adopcion;
import org.example.model.Adoptante;
import org.example.model.Ave;
import org.example.model.Conejo;
import org.example.model.Empleado;
import org.example.model.Gato;
import org.example.model.Mascota;
import org.example.model.Perro;
import org.example.util.Seguridad;

import java.time.LocalDate;

// Carga el usuario inicial y algunos datos de ejemplo cuando la base es nueva.
// Las tablas no se crean acá: de eso se encarga cada DAO.
public class DatosIniciales {

    private DatosIniciales() {
    }

    public static void cargarSiEsNecesario() {
        DAOFactory fabrica = DAOFactory.getInstancia();
        EmpleadoDAO empleadoDAO = fabrica.crearEmpleadoDAO();
        AdoptanteDAO adoptanteDAO = fabrica.crearAdoptanteDAO();
        MascotaDAO mascotaDAO = fabrica.crearMascotaDAO();
        AdopcionDAO adopcionDAO = fabrica.crearAdopcionDAO();

        if (!empleadoDAO.obtenerTodos().isEmpty()) {
            return; // la base ya tiene datos
        }

        // Usuario para poder ingresar la primera vez (admin / admin123)
        Empleado admin = new Empleado(null, "Administrador", "admin", Seguridad.hashear("admin123"));
        empleadoDAO.guardar(admin);

        if (!mascotaDAO.obtenerTodas().isEmpty() || !adoptanteDAO.obtenerTodos().isEmpty()) {
            return;
        }

        Mascota firulais = new Perro(null, "Firulais", LocalDate.of(2020, 3, 15), 18.5);
        Mascota michi = new Gato(null, "Michi", LocalDate.of(2021, 7, 2), 4.2);
        Mascota tambor = new Conejo(null, "Tambor", LocalDate.of(2023, 1, 20), 1.8);
        Mascota piolin = new Ave(null, "Piolin", LocalDate.of(2022, 5, 10), 0.1);
        Mascota luna = new Perro(null, "Luna", LocalDate.of(2025, 9, 1), 6.0);
        Mascota garfield = new Gato(null, "Garfield", LocalDate.of(2015, 11, 11), 6.5);
        for (Mascota m : new Mascota[]{firulais, michi, tambor, piolin, luna, garfield}) {
            mascotaDAO.guardar(m);
        }

        Adoptante juan = new Adoptante(null, "Juan Perez", 34, "Av. Corrientes 1234, CABA");
        Adoptante maria = new Adoptante(null, "Maria Gomez", 28, "Calle 50 N 765, La Plata");
        Adoptante carlos = new Adoptante(null, "Carlos Diaz", 45, "San Martin 89, Rosario");
        adoptanteDAO.guardar(juan);
        adoptanteDAO.guardar(maria);
        adoptanteDAO.guardar(carlos);

        adopcionDAO.guardar(new Adopcion(admin, juan, firulais, LocalDate.of(2025, 2, 10)));
        adopcionDAO.guardar(new Adopcion(admin, maria, michi, LocalDate.of(2025, 4, 22)));
        adopcionDAO.guardar(new Adopcion(admin, carlos, firulais, LocalDate.of(2025, 8, 5)));
        adopcionDAO.guardar(new Adopcion(admin, juan, tambor, LocalDate.of(2025, 10, 30)));
        adopcionDAO.guardar(new Adopcion(admin, maria, firulais, LocalDate.of(2026, 1, 14)));
    }
}
