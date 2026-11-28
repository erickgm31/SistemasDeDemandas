package io.github.sistemademandaszoo.zoodemandas.repository;

import io.github.sistemademandaszoo.zoodemandas.model.Demanda;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DemandaRepository extends JpaRepository<Demanda, String> {
    List<Demanda> findBySolicitante_IdUsuario(String idUsuario);
    List<Demanda> findByRecebedor_IdUsuario(String idUsuario);
}
