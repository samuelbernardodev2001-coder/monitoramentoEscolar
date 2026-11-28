package com.monitoramento.escolar.projeto.instituto.disciplina.controller;

import com.monitoramento.escolar.projeto.instituto.disciplina.dto.DisciplinaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.disciplina.dto.DisciplinaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.disciplina.service.DisciplinaService; // Injeta a INTERFACE
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Controller REST de Disciplina — porta de entrada da API de disciplinas.
 *
 * Rotas base: /disciplinas
 * Extra: /disciplinas/serie/{serieId}
 *
 * RESPONSABILIDADE:
 * - Receber HTTP, converter JSON <-> DTO, chamar o service, devolver status.
 * - SEM regra de negócio — tudo delega pro DisciplinaService.
 *
 * @RestController -> devolve JSON automaticamente
 * @RequestMapping("/disciplinas") -> prefixo de todas as rotas
 * @RequiredArgsConstructor -> injeta DisciplinaService via construtor
 */
@RestController
@RequestMapping("/disciplinas")
@RequiredArgsConstructor
public class DisciplinaController {

    private final DisciplinaService service; // Interface injetada (impl: DisciplinaServiceImpl)

    /**
     * POST /disciplinas -> cria uma disciplina.
     * Body: { "nome": "Matemática", "descricao": "...", "serieId": 1 }
     * Retorna 201 Created com header Location.
     */
    @PostMapping
    public ResponseEntity<DisciplinaResponseDTO> criar(@RequestBody @Valid DisciplinaRequestDTO dto) {
        DisciplinaResponseDTO criada = service.criar(dto);

        // Monta URI do recurso criado: /disciplinas/{id}
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criada.id())
                .toUri();

        return ResponseEntity.created(location).body(criada); // 201 + body
    }

    /** GET /disciplinas -> lista todas as disciplinas. */
    @GetMapping
    public ResponseEntity<List<DisciplinaResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar()); // 200 OK
    }

    /** GET /disciplinas/{id} -> busca uma disciplina pelo id. */
    @GetMapping("/{id}")
    public ResponseEntity<DisciplinaResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    /**
     * GET /disciplinas/serie/{serieId} -> lista disciplinas de uma série.
     * Ex: todas as disciplinas do "1º Ano".
     */
    @GetMapping("/serie/{serieId}")
    public ResponseEntity<List<DisciplinaResponseDTO>> listarPorSerie(@PathVariable Long serieId) {
        return ResponseEntity.ok(service.listarPorSerie(serieId));
    }

    /**
     * PUT /disciplinas/{id} -> atualiza uma disciplina.
     * Body igual ao de criação.
     */
    @PutMapping("/{id}")
    public ResponseEntity<DisciplinaResponseDTO> atualizar(@PathVariable Long id,
                                                           @RequestBody @Valid DisciplinaRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    /**
     * DELETE /disciplinas/{id} -> exclui uma disciplina.
     * Retorna 204 No Content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
