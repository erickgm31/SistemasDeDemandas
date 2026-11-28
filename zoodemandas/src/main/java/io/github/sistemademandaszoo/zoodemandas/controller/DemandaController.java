package io.github.sistemademandaszoo.zoodemandas.controller;

import io.github.sistemademandaszoo.zoodemandas.StatusDemanda;
import io.github.sistemademandaszoo.zoodemandas.model.Demanda;
import io.github.sistemademandaszoo.zoodemandas.model.DemandaResumoDTO;
import io.github.sistemademandaszoo.zoodemandas.repository.DemandaRepository;

import io.github.sistemademandaszoo.zoodemandas.service.DemandaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/demandas")
public class DemandaController {

    //private final DemandaRepository demandaRepository;
    private final DemandaService service;

    //public DemandaController(DemandaRepository demandaRepository) {
     //   this.demandaRepository = demandaRepository;
    //}
    public DemandaController(DemandaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<DemandaResumoDTO> criar(@RequestBody Demanda demanda,
                                                  @RequestParam String idUsuario) {
        Demanda salva = service.criar(demanda, idUsuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(new DemandaResumoDTO(
                salva.getIdDemanda(),
                salva.getCargoResponsavel(),
                salva.getSolicitante().getNome(),
                salva.getRecebedor().getNome(),
                salva.getTitulo(),
                salva.getDescricao(),
                salva.getStatus()));
    }

    @GetMapping("/enviadas")
    public List<DemandaResumoDTO> enviadas(@RequestParam String idUsuario) {
        return service.enviadas(idUsuario);
    }

    @GetMapping("/recebidas")
    public List<DemandaResumoDTO> recebidas(@RequestParam String idUsuario) {
        return service.recebidas(idUsuario);
    }

    @PatchMapping("/{idDemanda}/status")
    public DemandaResumoDTO atualizarStatus(@PathVariable String idDemanda,
                                            @RequestParam StatusDemanda status,
                                            @RequestParam String idUsuario) {
        return service.atualizarStatus(idDemanda, status, idUsuario);
    }

    //@PostMapping
    //public Demanda salvar(@RequestBody Demanda demanda) {
      //  System.out.println("Demanda recebida: " + demanda);

     //   demanda.setId(UUID.randomUUID().toString());

     //   demandaRepository.save(demanda);
     //   return demanda;
    //}

    //@GetMapping
    //public List<Demanda> listar() {
    //    return demandaRepository.findAll();
    //}
}