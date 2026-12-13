package org.example.model;

import java.time.LocalDate;

public class Adopcion {

    private Long id;
    private Empleado empleado;
    private Adoptante adoptante;
    private Mascota mascota;
    private LocalDate fechaAdopcion;

    public Adopcion(Long id,
                    Empleado empleado,
                    Adoptante adoptante,
                    Mascota mascota,
                    LocalDate fechaAdopcion) {
        this.id = id;
        this.empleado = empleado;
        this.adoptante = adoptante;
        this.mascota = mascota;
        this.fechaAdopcion = fechaAdopcion;
    }

    // Constructor sin id (para nuevas altas)
    public Adopcion(Empleado empleado,
                    Adoptante adoptante,
                    Mascota mascota,
                    LocalDate fechaAdopcion) {
        this(null, empleado, adoptante, mascota, fechaAdopcion);
    }

    public Long getId() {
        return id;
    }

    public Empleado getEmpleado() {
        return empleado;
    }

    public Adoptante getAdoptante() {
        return adoptante;
    }

    public Mascota getMascota() {
        return mascota;
    }

    public LocalDate getFechaAdopcion() {
        return fechaAdopcion;
    }
}


