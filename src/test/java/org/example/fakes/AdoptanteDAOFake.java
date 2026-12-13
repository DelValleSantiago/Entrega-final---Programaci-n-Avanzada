package org.example.fakes;

import org.example.dao.AdoptanteDAO;
import org.example.model.Adoptante;

import java.util.ArrayList;
import java.util.List;

public class AdoptanteDAOFake implements AdoptanteDAO {

    private final List<Adoptante> adoptantes = new ArrayList<>();
    private long siguienteId = 1;

    @Override
    public void guardar(Adoptante adoptante) {
        adoptante.setId(siguienteId++);
        adoptantes.add(adoptante);
    }

    @Override
    public Adoptante buscarPorId(Long id) {
        return adoptantes.stream().filter(a -> a.getId().equals(id)).findFirst().orElse(null);
    }

    @Override
    public List<Adoptante> obtenerTodos() {
        return new ArrayList<>(adoptantes);
    }

    @Override
    public List<Adoptante> buscarPorNombre(String texto) {
        return adoptantes.stream()
                .filter(a -> a.getNombre().toLowerCase().contains(texto.toLowerCase()))
                .toList();
    }
}
