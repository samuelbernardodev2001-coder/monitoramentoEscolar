package com.monitoramento.escolar.projeto.instituto.aluno.controller;

import com.monitoramento.escolar.projeto.instituto.aluno.dto.AlunoRequestDTO;
import com.monitoramento.escolar.projeto.instituto.aluno.dto.AlunoResponseDTO;
import com.monitoramento.escolar.projeto.instituto.aluno.service.AlunoService; // Injeta a INTERFACE
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Controller REST de Aluno — porta de entrada da API de alunos.
 *
 * Rotas base: /alunos
 *
 * RESPONSABILIDADE:
 * - Receber HTTP, converter JSON <-> DTO, chamar o service, devolver status.
 * - SEM regra de negócio — tudo delega pro AlunoService.
 *
 * @RestController -> devolve JSON automaticamente
 * @RequestMapping("/alunos") -> prefixo de todas as rotas
 * @RequiredArgsConstructor -> injeta AlunoService via construtor
 */
@RestController
@RequestMapping("/alunos")
@RequiredArgsConstructor
public class AlunoController {

    private final AlunoService service; // Interface injetada (impl: AlunoServiceImpl)

    /**
     * POST /alunos -> cria um aluno.
     * Body: { "nome": "João Silva", "dataNascimento": "2010-05-15", ... }
     * Retorna 201 Created com header Location.
     */
    @PostMapping
    public ResponseEntity<AlunoResponseDTO> criar(@RequestBody @Valid AlunoRequestDTO dto) {
        AlunoResponseDTO criado = service.criar(dto);

        // Monta URI do recurso criado: /alunos/{id}
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criado.id())
                .toUri();

        return ResponseEntity.created(location).body(criado); // 201 + body
    }

    /** GET /alunos -> lista todos os alunos. */
    @GetMapping
    public ResponseEntity<List<AlunoResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar()); // 200 OK
    }

    /** GET /alunos/{id} -> busca um aluno pelo id. */
    @GetMapping("/{id}")
    public ResponseEntity<AlunoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    /**
     * PUT /alunos/{id} -> atualiza um aluno.
     * Substituição completa dos campos.
     */
    @PutMapping("/{id}")
    public ResponseEntity<AlunoResponseDTO> atualizar(@PathVariable Long id,
                                                      @RequestBody @Valid AlunoRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    /**
     * DELETE /alunos/{id} -> exclui um aluno.
     * Retorna 204 No Content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
