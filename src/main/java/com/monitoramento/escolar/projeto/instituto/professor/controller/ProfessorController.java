package com.monitoramento.escolar.projeto.instituto.professor.controller;

import com.monitoramento.escolar.projeto.instituto.professor.dto.ProfessorRequestDTO;
import com.monitoramento.escolar.projeto.instituto.professor.dto.ProfessorResponseDTO;
import com.monitoramento.escolar.projeto.instituto.professor.service.ProfessorService; // Injeta a INTERFACE
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Controller REST de Professor — porta de entrada da API de professores.
 *
 * Rotas base: /professores
 *
 * RESPONSABILIDADE:
 * - Receber HTTP, converter JSON <-> DTO, chamar o service, devolver status.
 * - SEM regra de negócio — tudo delega pro ProfessorService.
 *
 * @RestController -> devolve JSON automaticamente
 * @RequestMapping("/professores") -> prefixo de todas as rotas
 * @RequiredArgsConstructor -> injeta ProfessorService via construtor
 */
@RestController
@RequestMapping("/professores")
@RequiredArgsConstructor
public class ProfessorController {

    private final ProfessorService service; // Interface injetada (impl: ProfessorServiceImpl)

    /**
     * POST /professores -> cria um professor.
     * Body: { "nome": "Maria Silva", "formacao": "Lic. Matemática", "cpf": "123...", ... }
     * Retorna 201 Created com header Location.
     */
    @PostMapping
    public ResponseEntity<ProfessorResponseDTO> criar(@RequestBody @Valid ProfessorRequestDTO dto) {
        ProfessorResponseDTO criado = service.criar(dto);

        // Monta URI do recurso criado: /professores/{id}
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criado.id())
                .toUri();

        return ResponseEntity.created(location).body(criado); // 201 + body
    }

    /** GET /professores -> lista todos os professores. */
    @GetMapping
    public ResponseEntity<List<ProfessorResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar()); // 200 OK
    }

    /** GET /professores/{id} -> busca um professor pelo id. */
    @GetMapping("/{id}")
    public ResponseEntity<ProfessorResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    /**
     * PUT /professores/{id} -> atualiza um professor.
     * Substituição completa dos campos.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProfessorResponseDTO> atualizar(@PathVariable Long id,
                                                          @RequestBody @Valid ProfessorRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    /**
     * DELETE /professores/{id} -> exclui um professor.
     * Retorna 204 No Content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
