package io.github.sistemademandaszoo.zoodemandas.model;

import io.github.sistemademandaszoo.zoodemandas.StatusDemanda;

public record DemandaResumoDTO (
    String idDemanda,
    String cargoResponsavel,
    String solicitante,
    String recebedor,
    String titulo,
    String descricao,
    StatusDemanda status
){}
