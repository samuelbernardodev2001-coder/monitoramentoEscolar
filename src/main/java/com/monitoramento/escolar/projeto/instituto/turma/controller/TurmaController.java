package com.monitoramento.escolar.projeto.instituto.turma.controller;

import com.monitoramento.escolar.projeto.instituto.turma.dto.TurmaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.turma.dto.TurmaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.turma.service.TurmaService; // Injeta a INTERFACE
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Controller REST de Turma — porta de entrada da API de turmas.
 *
 * Rotas base: /turmas
 * Extras: /turmas/serie/{serieId} e /turmas/ano-letivo/{anoLetivoId}
 *
 * RESPONSABILIDADE:
 * - Receber HTTP, converter JSON <-> DTO, chamar o service, devolver status.
 * - SEM regra de negócio — tudo delega pro TurmaService.
 *
 * @RestController -> devolve JSON automaticamente
 * @RequestMapping("/turmas") -> prefixo de todas as rotas
 * @RequiredArgsConstructor -> injeta TurmaService via construtor
 */
@RestController
@RequestMapping("/turmas")
@RequiredArgsConstructor
public class TurmaController {

    private final TurmaService service; // Interface injetada (impl: TurmaServiceImpl)

    /**
     * POST /turmas -> cria uma turma.
     * Body: { "nome": "1º Ano Manhã A", "turno": "MANHA", "serieId": 1, "anoLetivoId": 1 }
     * Retorna 201 Created com header Location.
     */
    @PostMapping
    public ResponseEntity<TurmaResponseDTO> criar(@RequestBody @Valid TurmaRequestDTO dto) {
        TurmaResponseDTO criada = service.criar(dto);

        // Monta URI do recurso criado: /turmas/{id}
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criada.id())
                .toUri();

        return ResponseEntity.created(location).body(criada); // 201 + body
    }

    /** GET /turmas -> lista todas as turmas. */
    @GetMapping
    public ResponseEntity<List<TurmaResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar()); // 200 OK
    }

    /** GET /turmas/{id} -> busca uma turma pelo id. */
    @GetMapping("/{id}")
    public ResponseEntity<TurmaResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    /**
     * GET /turmas/serie/{serieId} -> lista turmas de uma série.
     * Ex: todas as turmas do "1º Ano" (manhã, tarde, noite...).
     */
    @GetMapping("/serie/{serieId}")
    public ResponseEntity<List<TurmaResponseDTO>> listarPorSerie(@PathVariable Long serieId) {
        return ResponseEntity.ok(service.listarPorSerie(serieId));
    }

    /**
     * GET /turmas/ano-letivo/{anoLetivoId} -> lista turmas de um ano letivo.
     * Ex: todas as turmas do ano 2026.
     */
    @GetMapping("/ano-letivo/{anoLetivoId}")
    public ResponseEntity<List<TurmaResponseDTO>> listarPorAnoLetivo(@PathVariable Long anoLetivoId) {
        return ResponseEntity.ok(service.listarPorAnoLetivo(anoLetivoId));
    }

    /**
     * PUT /turmas/{id} -> atualiza uma turma.
     * Body igual ao de criação.
     */
    @PutMapping("/{id}")
    public ResponseEntity<TurmaResponseDTO> atualizar(@PathVariable Long id,
                                                      @RequestBody @Valid TurmaRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    /**
     * DELETE /turmas/{id} -> exclui uma turma.
     * Retorna 204 No Content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
