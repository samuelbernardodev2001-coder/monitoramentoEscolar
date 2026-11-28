package com.monitoramento.escolar.projeto.instituto.avaliacao.controller;

import com.monitoramento.escolar.projeto.instituto.avaliacao.dto.AvaliacaoRequestDTO;
import com.monitoramento.escolar.projeto.instituto.avaliacao.dto.AvaliacaoResponseDTO;
import com.monitoramento.escolar.projeto.instituto.avaliacao.service.AvaliacaoService; // Injeta a INTERFACE
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Controller REST de Avaliacao — provas, trabalhos e simulados.
 *
 * Rotas base: /avaliacoes
 * Extras: /avaliacoes/turma-disciplina/{id}, /avaliacoes/disciplina/{id}
 *
 * RESPONSABILIDADE:
 * - Receber HTTP, converter JSON <-> DTO, chamar o service, devolver status.
 * - SEM regra de negócio — tudo delega pro AvaliacaoService.
 *
 * @RestController -> devolve JSON automaticamente
 * @RequestMapping("/avaliacoes") -> prefixo de todas as rotas
 * @RequiredArgsConstructor -> injeta AvaliacaoService via construtor
 */
@RestController
@RequestMapping("/avaliacoes")
@RequiredArgsConstructor
public class AvaliacaoController {

    private final AvaliacaoService service; // Interface injetada (impl: AvaliacaoServiceImpl)

    /**
     * POST /avaliacoes -> cria uma avaliação.
     * Body: { "titulo": "Prova de Matemática - 1º Bim", "tipo": "PROVA",
     *         "data": "2026-11-27", "peso": 2.0, "turmaDisciplinaId": 1 }
     * Retorna 201 Created com header Location.
     */
    @PostMapping
    public ResponseEntity<AvaliacaoResponseDTO> criar(@RequestBody @Valid AvaliacaoRequestDTO dto) {
        AvaliacaoResponseDTO criada = service.criar(dto);

        // Monta URI do recurso criado: /avaliacoes/{id}
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criada.id())
                .toUri();

        return ResponseEntity.created(location).body(criada); // 201 + body
    }

    /** GET /avaliacoes/{id} -> busca uma avaliação pelo id. */
    @GetMapping("/{id}")
    public ResponseEntity<AvaliacaoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    /**
     * GET /avaliacoes/turma-disciplina/{turmaDisciplinaId} -> avaliações de um vínculo.
     * Ex: todas as provas de Matemática na turma "1º Ano Manhã A".
     */
    @GetMapping("/turma-disciplina/{turmaDisciplinaId}")
    public ResponseEntity<List<AvaliacaoResponseDTO>> listarPorTurmaDisciplina(@PathVariable Long turmaDisciplinaId) {
        return ResponseEntity.ok(service.listarPorTurmaDisciplina(turmaDisciplinaId));
    }

    /**
     * GET /avaliacoes/disciplina/{disciplinaId} -> avaliações de uma disciplina.
     * Ex: todas as avaliações de "Matemática" em todas as turmas.
     */
    @GetMapping("/disciplina/{disciplinaId}")
    public ResponseEntity<List<AvaliacaoResponseDTO>> listarPorDisciplina(@PathVariable Long disciplinaId) {
        return ResponseEntity.ok(service.listarPorDisciplina(disciplinaId));
    }

    /**
     * PUT /avaliacoes/{id} -> atualiza uma avaliação.
     * Body igual ao de criação.
     */
    @PutMapping("/{id}")
    public ResponseEntity<AvaliacaoResponseDTO> atualizar(@PathVariable Long id,
                                                           @RequestBody @Valid AvaliacaoRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    /**
     * DELETE /avaliacoes/{id} -> exclui uma avaliação.
     * Retorna 204 No Content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
