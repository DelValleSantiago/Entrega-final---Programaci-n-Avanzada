package org.example.model;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class Mascota {

    private Long id;
    private String nombre;
    private LocalDate fechaNacimiento;
    private double peso;

    protected Mascota(Long id, String nombre, LocalDate fechaNacimiento, double peso) {
        this.id = id;
        this.nombre = nombre;
        this.fechaNacimiento = fechaNacimiento;
        this.peso = peso;
    }

    // ---- Métodos que cada especie debe implementar (polimorfismo) ----

    public abstract String getEspecie();

    // Peso máximo razonable para la especie, se usa en las validaciones
    public abstract double getPesoMaximo();

    // Edad a partir de la cual se considera que la mascota es mayor
    public abstract int getEdadAdultoMayor();

    // Recomendaciones propias de cada especie
    protected abstract List<String> getRecomendacionesEspecie();

    // ---- Métodos que las subclases pueden redefinir ----

    protected String getRecomendacionCachorro() {
        return "Al ser joven necesita alimento especial para crecimiento y más controles veterinarios.";
    }

    protected String getRecomendacionAdultoMayor() {
        return "Al ser mayor conviene hacer chequeos cada 6 meses y adaptar la alimentación.";
    }

    // ---- Lógica común ----

    // Arma la lista completa de recomendaciones: generales + especie + según la edad
    public List<String> obtenerRecomendaciones() {
        List<String> recomendaciones = new ArrayList<>();
        recomendaciones.add("Control veterinario al menos una vez al año.");
        recomendaciones.add("Mantener el calendario de vacunación al día.");
        recomendaciones.addAll(getRecomendacionesEspecie());

        if (esCachorro()) {
            recomendaciones.add(getRecomendacionCachorro());
        } else if (esAdultoMayor()) {
            recomendaciones.add(getRecomendacionAdultoMayor());
        }

        return recomendaciones;
    }

    public String recomendarCuidado() {
        StringBuilder sb = new StringBuilder("Recomendaciones para " + getEspecie().toLowerCase() + ":\n");
        for (String r : obtenerRecomendaciones()) {
            sb.append("- ").append(r).append("\n");
        }
        return sb.toString();
    }

    public int getEdadAnios() {
        if (fechaNacimiento == null) return 0;
        return Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }

    public boolean esCachorro() {
        return getEdadAnios() < 1;
    }

    public boolean esAdultoMayor() {
        return getEdadAnios() >= getEdadAdultoMayor();
    }

    // ---- Getters y setters ----

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public double getPeso() {
        return peso;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Mascota otra)) return false;
        return id != null && id.equals(otra.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return nombre + " (" + getEspecie() + ")";
    }
}
