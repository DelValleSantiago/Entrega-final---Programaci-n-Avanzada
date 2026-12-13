package org.example.dao;

// Excepción propia de la capa de persistencia
public class DAOException extends RuntimeException {

    public DAOException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
