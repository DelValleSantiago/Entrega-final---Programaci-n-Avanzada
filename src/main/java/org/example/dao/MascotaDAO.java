package org.example.dao;

import org.example.model.Mascota;

import java.util.List;

public interface MascotaDAO {

    void guardar(Mascota mascota);

    void actualizar(Mascota mascota);

    void eliminar(Long id);

    Mascota buscarPorId(Long id);

    List<Mascota> obtenerTodas();

    List<Mascota> buscarPorNombre(String texto);

    int contarAdopciones(Long mascotaId);
}
