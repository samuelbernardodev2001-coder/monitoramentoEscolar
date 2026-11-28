package com.monitoramento.escolar.projeto.instituto.matricula.controller;

import com.monitoramento.escolar.projeto.instituto.matricula.dto.MatriculaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.matricula.dto.MatriculaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.matricula.service.MatriculaService; // Injeta a INTERFACE
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Controller REST de Matrícula — porta de entrada da API de matrículas.
 *
 * Rotas base: /matriculas
 * Extras: /matriculas/aluno/{alunoId}, /matriculas/turma/{turmaId},
 *         /matriculas/turma/{turmaId}/ativas, /matriculas/ano-letivo/{anoLetivoId}
 *
 * RESPONSABILIDADE:
 * - Receber HTTP, converter JSON <-> DTO, chamar o service, devolver status.
 * - SEM regra de negócio — tudo delega pro MatriculaService.
 *
 * @RestController -> devolve JSON automaticamente
 * @RequestMapping("/matriculas") -> prefixo de todas as rotas
 * @RequiredArgsConstructor -> injeta MatriculaService via construtor
 */
@RestController
@RequestMapping("/matriculas")
@RequiredArgsConstructor
public class MatriculaController {

    private final MatriculaService service; // Interface injetada (impl: MatriculaServiceImpl)

    /**
     * POST /matriculas -> cria uma matrícula.
     * Body: { "alunoId": 1, "turmaId": 1, "status": "ATIVO" }
     * Retorna 201 Created com header Location.
     */
    @PostMapping
    public ResponseEntity<MatriculaResponseDTO> criar(@RequestBody @Valid MatriculaRequestDTO dto) {
        MatriculaResponseDTO criada = service.criar(dto);

        // Monta URI do recurso criado: /matriculas/{id}
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criada.id())
                .toUri();

        return ResponseEntity.created(location).body(criada); // 201 + body
    }

    /** GET /matriculas -> lista todas as matrículas. */
    @GetMapping
    public ResponseEntity<List<MatriculaResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar()); // 200 OK
    }

    /** GET /matriculas/{id} -> busca uma matrícula pelo id. */
    @GetMapping("/{id}")
    public ResponseEntity<MatriculaResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    /**
     * GET /matriculas/aluno/{alunoId} -> lista matrículas de um aluno.
     * Ex: histórico de turmas do João.
     */
    @GetMapping("/aluno/{alunoId}")
    public ResponseEntity<List<MatriculaResponseDTO>> listarPorAluno(@PathVariable Long alunoId) {
        return ResponseEntity.ok(service.listarPorAluno(alunoId));
    }

    /**
     * GET /matriculas/turma/{turmaId} -> lista matrículas de uma turma.
     * Ex: todos os alunos da turma "1º Ano Manhã A".
     */
    @GetMapping("/turma/{turmaId}")
    public ResponseEntity<List<MatriculaResponseDTO>> listarPorTurma(@PathVariable Long turmaId) {
        return ResponseEntity.ok(service.listarPorTurma(turmaId));
    }

    /**
     * GET /matriculas/turma/{turmaId}/ativas -> lista só as ATIVAS de uma turma.
     * Útil pra chamada de lista / frequência.
     */
    @GetMapping("/turma/{turmaId}/ativas")
    public ResponseEntity<List<MatriculaResponseDTO>> listarAtivasPorTurma(@PathVariable Long turmaId) {
        return ResponseEntity.ok(service.listarAtivasPorTurma(turmaId));
    }

    /**
     * GET /matriculas/ano-letivo/{anoLetivoId} -> lista matrículas de um ano letivo.
     * Ex: todos os alunos matriculados em 2026.
     */
    @GetMapping("/ano-letivo/{anoLetivoId}")
    public ResponseEntity<List<MatriculaResponseDTO>> listarPorAnoLetivo(@PathVariable Long anoLetivoId) {
        return ResponseEntity.ok(service.listarPorAnoLetivo(anoLetivoId));
    }

    /**
     * PUT /matriculas/{id} -> atualiza uma matrícula.
     * Body igual ao de criação.
     */
    @PutMapping("/{id}")
    public ResponseEntity<MatriculaResponseDTO> atualizar(@PathVariable Long id,
                                                          @RequestBody @Valid MatriculaRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    /**
     * DELETE /matriculas/{id} -> exclui uma matrícula.
     * Retorna 204 No Content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
