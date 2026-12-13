package org.example.dao;

import org.example.model.Adoptante;

import java.util.List;

public interface AdoptanteDAO {

    void guardar(Adoptante adoptante);

    Adoptante buscarPorId(Long id);

    List<Adoptante> obtenerTodos();

    List<Adoptante> buscarPorNombre(String texto);
}
