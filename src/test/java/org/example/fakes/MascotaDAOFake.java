package org.example.fakes;

import org.example.dao.MascotaDAO;
import org.example.model.Mascota;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// DAO en memoria para probar los controladores sin base de datos
public class MascotaDAOFake implements MascotaDAO {

    private final List<Mascota> mascotas = new ArrayList<>();
    private final Map<Long, Integer> adopcionesPorMascota = new HashMap<>();
    private long siguienteId = 1;

    @Override
    public void guardar(Mascota mascota) {
        mascota.setId(siguienteId++);
        mascotas.add(mascota);
    }

    @Override
    public void actualizar(Mascota mascota) {
        mascotas.replaceAll(m -> m.getId().equals(mascota.getId()) ? mascota : m);
    }

    @Override
    public void eliminar(Long id) {
        mascotas.removeIf(m -> m.getId().equals(id));
    }

    @Override
    public Mascota buscarPorId(Long id) {
        return mascotas.stream().filter(m -> m.getId().equals(id)).findFirst().orElse(null);
    }

    @Override
    public List<Mascota> obtenerTodas() {
        return new ArrayList<>(mascotas);
    }

    @Override
    public List<Mascota> buscarPorNombre(String texto) {
        return mascotas.stream()
                .filter(m -> m.getNombre().toLowerCase().contains(texto.toLowerCase()))
                .toList();
    }

    @Override
    public int contarAdopciones(Long mascotaId) {
        return adopcionesPorMascota.getOrDefault(mascotaId, 0);
    }

    // Método auxiliar para los tests
    public void simularAdopciones(Long mascotaId, int cantidad) {
        adopcionesPorMascota.put(mascotaId, cantidad);
    }
}
