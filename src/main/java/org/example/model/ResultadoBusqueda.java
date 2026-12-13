package org.example.model;

// Resultado unificado del buscador global
public class ResultadoBusqueda {

    private final String tipo;
    private final Long id;
    private final String nombre;
    private final String detalle;

    public ResultadoBusqueda(String tipo, Long id, String nombre, String detalle) {
        this.tipo = tipo;
        this.id = id;
        this.nombre = nombre;
        this.detalle = detalle;
    }

    public String getTipo() {
        return tipo;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDetalle() {
        return detalle;
    }
}
