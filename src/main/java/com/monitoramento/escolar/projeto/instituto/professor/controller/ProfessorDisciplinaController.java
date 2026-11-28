package com.monitoramento.escolar.projeto.instituto.professor.controller;

import com.monitoramento.escolar.projeto.instituto.professor.dto.ProfessorDisciplinaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.professor.dto.ProfessorDisciplinaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.professor.service.ProfessorDisciplinaService; // Injeta a INTERFACE
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Controller REST de ProfessorDisciplina — gerencia os vínculos
 * professor ↔ disciplina-de-turma (quem leciona o quê).
 *
 * Rotas:
 * - POST   /professor-disciplinas                          -> cria vínculo
 * - GET    /professor-disciplinas/professor/{professorId}  -> disciplinas do professor
 * - GET    /professor-disciplinas/turma-disciplina/{id}    -> professores do vínculo
 * - DELETE /professor-disciplinas/{id}                     -> remove vínculo
 *
 * RESPONSABILIDADE:
 * - Receber HTTP, converter JSON <-> DTO, chamar o service, devolver status.
 * - SEM regra de negócio — tudo delega pro ProfessorDisciplinaService.
 *
 * @RestController -> devolve JSON automaticamente
 * @RequestMapping("/professor-disciplinas") -> prefixo de todas as rotas
 * @RequiredArgsConstructor -> injeta ProfessorDisciplinaService via construtor
 */
@RestController
@RequestMapping("/professor-disciplinas")
@RequiredArgsConstructor
public class ProfessorDisciplinaController {

    private final ProfessorDisciplinaService service; // Interface injetada

    /**
     * POST /professor-disciplinas -> vincula um professor a uma disciplina de turma.
     * Body: { "professorId": 1, "turmaDisciplinaId": 1 }
     * Retorna 201 Created com header Location.
     */
    @PostMapping
    public ResponseEntity<ProfessorDisciplinaResponseDTO> criar(@RequestBody @Valid ProfessorDisciplinaRequestDTO dto) {
        ProfessorDisciplinaResponseDTO criado = service.criar(dto);

        // Monta URI do recurso criado: /professor-disciplinas/{id}
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criado.id())
                .toUri();

        return ResponseEntity.created(location).body(criado); // 201 + body
    }

    /**
     * GET /professor-disciplinas/professor/{professorId} -> disciplinas do professor.
     * Ex: tudo que a professora Maria leciona.
     */
    @GetMapping("/professor/{professorId}")
    public ResponseEntity<List<ProfessorDisciplinaResponseDTO>> listarPorProfessor(@PathVariable Long professorId) {
        return ResponseEntity.ok(service.listarPorProfessor(professorId));
    }

    /**
     * GET /professor-disciplinas/turma-disciplina/{turmaDisciplinaId} -> professores do vínculo.
     * Ex: quem leciona Matemática na turma "1º Ano Manhã A".
     */
    @GetMapping("/turma-disciplina/{turmaDisciplinaId}")
    public ResponseEntity<List<ProfessorDisciplinaResponseDTO>> listarPorTurmaDisciplina(@PathVariable Long turmaDisciplinaId) {
        return ResponseEntity.ok(service.listarPorTurmaDisciplina(turmaDisciplinaId));
    }

    /**
     * DELETE /professor-disciplinas/{id} -> remove um vínculo.
     * Retorna 204 No Content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
