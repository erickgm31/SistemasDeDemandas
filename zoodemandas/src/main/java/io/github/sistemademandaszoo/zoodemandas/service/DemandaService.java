package io.github.sistemademandaszoo.zoodemandas.service;

import io.github.sistemademandaszoo.zoodemandas.StatusDemanda;
import io.github.sistemademandaszoo.zoodemandas.exception.RegraNegocioException;
import io.github.sistemademandaszoo.zoodemandas.model.Demanda;
import io.github.sistemademandaszoo.zoodemandas.model.DemandaResumoDTO;
import io.github.sistemademandaszoo.zoodemandas.model.Usuario;
import io.github.sistemademandaszoo.zoodemandas.repository.DemandaRepository;
import io.github.sistemademandaszoo.zoodemandas.repository.UsuarioRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class DemandaService {
    private final DemandaRepository demandaRepository;
    private final UsuarioRepositorio usuarioRepository;

    public DemandaService(DemandaRepository demandaRepository,
                          UsuarioRepositorio usuarioRepository) {
        this.demandaRepository = demandaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public Demanda criar(Demanda demanda, String idSolicitante) {
        Usuario solicitante = usuarioRepository.findById(idSolicitante)
                .orElseThrow(() -> new RegraNegocioException("Solicitante não encontrado."));

        List<Usuario> candidatos = usuarioRepository.findByCargoIgnoreCaseAndIdUsuarioNot(
                        demanda.getCargoResponsavel(), idSolicitante);

        if (candidatos.isEmpty()) {
            throw new RegraNegocioException("Não há funcionário cadastrado para este cargo.");
        }

        Usuario recebedor = candidatos.get(
                ThreadLocalRandom.current().nextInt(candidatos.size()));

        demanda.setId(UUID.randomUUID().toString());
        demanda.setSolicitante(solicitante);
        demanda.setRecebedor(recebedor);
        demanda.setStatus(StatusDemanda.PENDENTE);
        return demandaRepository.save(demanda);
    }

    @Transactional(readOnly = true)
    public List<DemandaResumoDTO> enviadas(String id_Usuario) {
        return demandaRepository.findBySolicitante_IdUsuario(id_Usuario)
                .stream().map(this::paraDto).toList();
    }

    @Transactional(readOnly = true)
    public List<DemandaResumoDTO> recebidas(String idUsuario) {
        return demandaRepository.findByRecebedor_IdUsuario(idUsuario)
                .stream().map(this::paraDto).toList();
    }

    @Transactional
    public DemandaResumoDTO atualizarStatus(String idDemanda,
                                            StatusDemanda novoStatus,
                                            String id_Usuario) {
        Demanda demanda = demandaRepository.findById(idDemanda)
                .orElseThrow(() -> new RegraNegocioException("Demanda não encontrada."));

        if (demanda.getRecebedor() == null
                || !demanda.getRecebedor().getIdUsuario().equals(id_Usuario)) {
            throw new RegraNegocioException("Somente o recebedor pode alterar o status da demanda.");
        }

        demanda.setStatus(novoStatus);
        return paraDto(demandaRepository.save(demanda));
    }

    private DemandaResumoDTO paraDto(Demanda d) {
        return new DemandaResumoDTO(
                d.getIdDemanda(),
                d.getCargoResponsavel(),
                d.getSolicitante() != null ? d.getSolicitante().getNome() : null,
                d.getRecebedor() != null ? d.getRecebedor().getNome() : null,
                d.getTitulo(),
                d.getDescricao(),
                d.getStatus()
        );
    }
}
