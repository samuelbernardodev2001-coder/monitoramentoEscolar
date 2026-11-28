package com.monitoramento.escolar.projeto.instituto.ocorrencia.controller;

import com.monitoramento.escolar.projeto.instituto.ocorrencia.dto.OcorrenciaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.ocorrencia.dto.OcorrenciaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.ocorrencia.model.TipoOcorrencia;
import com.monitoramento.escolar.projeto.instituto.ocorrencia.service.OcorrenciaService; // Injeta a INTERFACE
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

/**
 * Controller REST de Ocorrencia — registro de comportamento dos alunos.
 *
 * Rotas base: /ocorrencias
 * Extras: /ocorrencias/matricula/{id}, /ocorrencias/tipo/{tipo},
 *         /ocorrencias/data/{data}, /ocorrencias/turma/{turmaId}
 *
 * RESPONSABILIDADE:
 * - Receber HTTP, converter JSON <-> DTO, chamar o service, devolver status.
 * - SEM regra de negócio — tudo delega pro OcorrenciaService.
 *
 * @RestController -> devolve JSON automaticamente
 * @RequestMapping("/ocorrencias") -> prefixo de todas as rotas
 * @RequiredArgsConstructor -> injeta OcorrenciaService via construtor
 */
@RestController
@RequestMapping("/ocorrencias")
@RequiredArgsConstructor
public class OcorrenciaController {

    private final OcorrenciaService service; // Interface injetada (impl: OcorrenciaServiceImpl)

    /**
     * POST /ocorrencias -> registra uma ocorrência.
     * Body: { "matriculaId": 1, "professorId": 1, "data": "2026-11-27",
     *         "tipo": "ELOGIO", "descricao": "Ajudou colega com dificuldade" }
     * Retorna 201 Created com header Location.
     */
    @PostMapping
    public ResponseEntity<OcorrenciaResponseDTO> criar(@RequestBody @Valid OcorrenciaRequestDTO dto) {
        OcorrenciaResponseDTO criada = service.criar(dto);

        // Monta URI do recurso criado: /ocorrencias/{id}
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criada.id())
                .toUri();

        return ResponseEntity.created(location).body(criada); // 201 + body
    }

    /** GET /ocorrencias/{id} -> busca uma ocorrência pelo id. */
    @GetMapping("/{id}")
    public ResponseEntity<OcorrenciaResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    /**
     * GET /ocorrencias/matricula/{matriculaId} -> histórico de um aluno.
     * Ex: todas as ocorrências do João nessa matrícula.
     */
    @GetMapping("/matricula/{matriculaId}")
    public ResponseEntity<List<OcorrenciaResponseDTO>> listarPorMatricula(@PathVariable Long matriculaId) {
        return ResponseEntity.ok(service.listarPorMatricula(matriculaId));
    }

    /**
     * GET /ocorrencias/tipo/{tipo} -> ocorrências de um tipo.
     * Ex: GET /ocorrencias/tipo/GRAVE -> só as graves.
     */
    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<OcorrenciaResponseDTO>> listarPorTipo(@PathVariable TipoOcorrencia tipo) {
        return ResponseEntity.ok(service.listarPorTipo(tipo));
    }

    /**
     * GET /ocorrencias/data/{data} -> ocorrências de uma data.
     * @DateTimeFormat garante o parse de "yyyy-MM-dd" pra LocalDate.
     */
    @GetMapping("/data/{data}")
    public ResponseEntity<List<OcorrenciaResponseDTO>> listarPorData(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return ResponseEntity.ok(service.listarPorData(data));
    }

    /**
     * GET /ocorrencias/turma/{turmaId} -> ocorrências de uma turma.
     * Ex: relatório disciplinar da turma "1º Ano Manhã A".
     */
    @GetMapping("/turma/{turmaId}")
    public ResponseEntity<List<OcorrenciaResponseDTO>> listarPorTurma(@PathVariable Long turmaId) {
        return ResponseEntity.ok(service.listarPorTurma(turmaId));
    }

    /**
     * PUT /ocorrencias/{id} -> atualiza uma ocorrência.
     * Body igual ao de criação.
     */
    @PutMapping("/{id}")
    public ResponseEntity<OcorrenciaResponseDTO> atualizar(@PathVariable Long id,
                                                           @RequestBody @Valid OcorrenciaRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    /**
     * DELETE /ocorrencias/{id} -> exclui uma ocorrência.
     * Retorna 204 No Content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
