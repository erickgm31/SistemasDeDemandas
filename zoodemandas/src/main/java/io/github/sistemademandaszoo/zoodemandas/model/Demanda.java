package io.github.sistemademandaszoo.zoodemandas.model;

import io.github.sistemademandaszoo.zoodemandas.StatusDemanda;
import jakarta.persistence.*;

@Entity
@Table(name = "demanda")
public class Demanda {

    @Id
    @Column(name = "id_demanda")
    private String id;

    // Resumo curto da demanda (ex: "Animal mancando no recinto 4")
    @Column(name = "titulo")
    private String titulo;

    // Cargo que pode resolver (ex: "Médico veterinário")
    @Column(name = "cargo_responsavel")
    private String cargoResponsavel;

    @Column(name = "descricao")
    private String descricao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "solicitante_id")
    private Usuario solicitante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recebedor_id")
    private Usuario recebedor;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private StatusDemanda status = StatusDemanda.PENDENTE;


    public String getIdDemanda() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getCargoResponsavel() {
        return cargoResponsavel;
    }

    public void setCargoResponsavel(String cargoResponsavel) {
        this.cargoResponsavel = cargoResponsavel;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public StatusDemanda getStatus() {
        return status;
    }

    public void setStatus(StatusDemanda status) {
        this.status = status;
    }

    public Usuario getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(Usuario solicitante) {
        this.solicitante = solicitante;
    }

    public Usuario getRecebedor() {
        return recebedor;
    }

    public void setRecebedor(Usuario recebedor) {
        this.recebedor = recebedor;
    }

    @Override
    public String toString() {
        return "Demanda{" +
                "id='" + id + '\'' +
                ", titulo='" + titulo + '\'' +
                ", cargoResponsavel='" + cargoResponsavel + '\'' +
                ", descricao='" + descricao + '\'' +
                '}';
    }
}
