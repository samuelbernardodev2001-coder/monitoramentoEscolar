package com.monitoramento.escolar.projeto.instituto.frequencia.controller;

import com.monitoramento.escolar.projeto.instituto.frequencia.dto.FrequenciaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.frequencia.dto.FrequenciaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.frequencia.service.FrequenciaService; // Injeta a INTERFACE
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
 * Controller REST de Frequencia — chamada e histórico de presença.
 *
 * Rotas base: /frequencias
 * Extras: /frequencias/matricula/{id}, /frequencias/data/{data},
 *         /frequencias/turma/{turmaId}/data/{data}
 *
 * RESPONSABILIDADE:
 * - Receber HTTP, converter JSON <-> DTO, chamar o service, devolver status.
 * - SEM regra de negócio — tudo delega pro FrequenciaService.
 *
 * @RestController -> devolve JSON automaticamente
 * @RequestMapping("/frequencias") -> prefixo de todas as rotas
 * @RequiredArgsConstructor -> injeta FrequenciaService via construtor
 */
@RestController
@RequestMapping("/frequencias")
@RequiredArgsConstructor
public class FrequenciaController {

    private final FrequenciaService service; // Interface injetada (impl: FrequenciaServiceImpl)

    /**
     * POST /frequencias -> registra uma frequência.
     * Body: { "matriculaId": 1, "data": "2026-11-27", "status": "PRESENTE" }
     * Retorna 201 Created com header Location.
     */
    @PostMapping
    public ResponseEntity<FrequenciaResponseDTO> criar(@RequestBody @Valid FrequenciaRequestDTO dto) {
        FrequenciaResponseDTO criada = service.criar(dto);

        // Monta URI do recurso criado: /frequencias/{id}
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criada.id())
                .toUri();

        return ResponseEntity.created(location).body(criada); // 201 + body
    }

    /** GET /frequencias/{id} -> busca uma frequência pelo id. */
    @GetMapping("/{id}")
    public ResponseEntity<FrequenciaResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    /**
     * GET /frequencias/matricula/{matriculaId} -> histórico de um aluno.
     * Ex: todas as presenças/faltas do João nessa matrícula.
     */
    @GetMapping("/matricula/{matriculaId}")
    public ResponseEntity<List<FrequenciaResponseDTO>> listarPorMatricula(@PathVariable Long matriculaId) {
        return ResponseEntity.ok(service.listarPorMatricula(matriculaId));
    }

    /**
     * GET /frequencias/data/{data} -> frequências de uma data.
     * Ex: GET /frequencias/data/2026-11-27 -> chamada do dia.
     * @DateTimeFormat garante o parse de "yyyy-MM-dd" pra LocalDate.
     */
    @GetMapping("/data/{data}")
    public ResponseEntity<List<FrequenciaResponseDTO>> listarPorData(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return ResponseEntity.ok(service.listarPorData(data));
    }

    /**
     * GET /frequencias/turma/{turmaId}/data/{data} -> frequência de uma turma num dia.
     * Ex: quem faltou hoje na turma "1º Ano Manhã A".
     */
    @GetMapping("/turma/{turmaId}/data/{data}")
    public ResponseEntity<List<FrequenciaResponseDTO>> listarPorTurmaEData(
            @PathVariable Long turmaId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return ResponseEntity.ok(service.listarPorTurmaEData(turmaId, data));
    }

    /**
     * PUT /frequencias/{id} -> atualiza uma frequência.
     * Body igual ao de criação.
     */
    @PutMapping("/{id}")
    public ResponseEntity<FrequenciaResponseDTO> atualizar(@PathVariable Long id,
                                                           @RequestBody @Valid FrequenciaRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    /**
     * DELETE /frequencias/{id} -> exclui uma frequência.
     * Retorna 204 No Content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
