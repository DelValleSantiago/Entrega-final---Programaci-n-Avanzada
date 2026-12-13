package org.example.model;

// Representa una fila de un reporte agrupado (por ejemplo: "Perro" -> 5 adopciones)
public class ItemReporte {

    private final String descripcion;
    private final String detalle;
    private final int cantidad;

    public ItemReporte(String descripcion, String detalle, int cantidad) {
        this.descripcion = descripcion;
        this.detalle = detalle;
        this.cantidad = cantidad;
    }

    public ItemReporte(String descripcion, int cantidad) {
        this(descripcion, null, cantidad);
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getDetalle() {
        return detalle;
    }

    public int getCantidad() {
        return cantidad;
    }
}
