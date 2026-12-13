package org.example.dao;

import org.example.model.ItemReporte;

import java.util.List;

public interface ReporteDAO {

    List<ItemReporte> mascotasMasAdoptadas(int limite);

    List<ItemReporte> empleadosConMasAdopciones();

    List<ItemReporte> adopcionesPorEspecie();
}
