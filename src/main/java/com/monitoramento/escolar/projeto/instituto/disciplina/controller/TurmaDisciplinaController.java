package com.monitoramento.escolar.projeto.instituto.disciplina.controller;

import com.monitoramento.escolar.projeto.instituto.disciplina.dto.TurmaDisciplinaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.disciplina.dto.TurmaDisciplinaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.disciplina.service.TurmaDisciplinaService; // Injeta a INTERFACE
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Controller REST de TurmaDisciplina — gerencia os vínculos turma-disciplina.
 *
 * Rotas:
 * - POST   /turma-disciplinas                    -> cria vínculo
 * - GET    /turma-disciplinas/turma/{turmaId}    -> disciplinas de uma turma
 * - GET    /turma-disciplinas/disciplina/{id}    -> turmas de uma disciplina
 * - DELETE /turma-disciplinas/{id}               -> remove vínculo
 *
 * RESPONSABILIDADE:
 * - Receber HTTP, converter JSON <-> DTO, chamar o service, devolver status.
 * - SEM regra de negócio — tudo delega pro TurmaDisciplinaService.
 *
 * @RestController -> devolve JSON automaticamente
 * @RequestMapping("/turma-disciplinas") -> prefixo de todas as rotas
 * @RequiredArgsConstructor -> injeta TurmaDisciplinaService via construtor
 */
@RestController
@RequestMapping("/turma-disciplinas")
@RequiredArgsConstructor
public class TurmaDisciplinaController {

    private final TurmaDisciplinaService service; // Interface injetada

    /**
     * POST /turma-disciplinas -> vincula uma disciplina a uma turma.
     * Body: { "turmaId": 1, "disciplinaId": 2 }
     * Retorna 201 Created com header Location.
     */
    @PostMapping
    public ResponseEntity<TurmaDisciplinaResponseDTO> criar(@RequestBody @Valid TurmaDisciplinaRequestDTO dto) {
        TurmaDisciplinaResponseDTO criado = service.criar(dto);

        // Monta URI do recurso criado: /turma-disciplinas/{id}
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criado.id())
                .toUri();

        return ResponseEntity.created(location).body(criado); // 201 + body
    }

    /**
     * GET /turma-disciplinas/turma/{turmaId} -> lista disciplinas de uma turma.
     * Ex: todas as disciplinas da turma "1º Ano Manhã A".
     */
    @GetMapping("/turma/{turmaId}")
    public ResponseEntity<List<TurmaDisciplinaResponseDTO>> listarPorTurma(@PathVariable Long turmaId) {
        return ResponseEntity.ok(service.listarPorTurma(turmaId)); // 200 OK
    }

    /**
     * GET /turma-disciplinas/disciplina/{disciplinaId} -> lista turmas de uma disciplina.
     * Ex: em quais turmas "Matemática" é lecionada.
     */
    @GetMapping("/disciplina/{disciplinaId}")
    public ResponseEntity<List<TurmaDisciplinaResponseDTO>> listarPorDisciplina(@PathVariable Long disciplinaId) {
        return ResponseEntity.ok(service.listarPorDisciplina(disciplinaId));
    }

    /**
     * DELETE /turma-disciplinas/{id} -> remove um vínculo.
     * Retorna 204 No Content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
