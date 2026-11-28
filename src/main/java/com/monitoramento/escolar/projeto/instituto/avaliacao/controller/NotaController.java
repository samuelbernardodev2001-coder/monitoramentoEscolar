package com.monitoramento.escolar.projeto.instituto.avaliacao.controller;

import com.monitoramento.escolar.projeto.instituto.avaliacao.dto.NotaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.avaliacao.dto.NotaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.avaliacao.service.NotaService; // Injeta a INTERFACE
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Controller REST de Nota — notas dos alunos nas avaliações.
 *
 * Rotas base: /notas
 * Extras: /notas/matricula/{id}, /notas/avaliacao/{id}
 *
 * RESPONSABILIDADE:
 * - Receber HTTP, converter JSON <-> DTO, chamar o service, devolver status.
 * - SEM regra de negócio — tudo delega pro NotaService.
 *
 * @RestController -> devolve JSON automaticamente
 * @RequestMapping("/notas") -> prefixo de todas as rotas
 * @RequiredArgsConstructor -> injeta NotaService via construtor
 */
@RestController
@RequestMapping("/notas")
@RequiredArgsConstructor
public class NotaController {

    private final NotaService service; // Interface injetada (impl: NotaServiceImpl)

    /**
     * POST /notas -> lança uma nota.
     * Body: { "matriculaId": 1, "avaliacaoId": 1, "valor": 8.5 }
     * Retorna 201 Created com header Location.
     */
    @PostMapping
    public ResponseEntity<NotaResponseDTO> criar(@RequestBody @Valid NotaRequestDTO dto) {
        NotaResponseDTO criada = service.criar(dto);

        // Monta URI do recurso criado: /notas/{id}
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criada.id())
                .toUri();

        return ResponseEntity.created(location).body(criada); // 201 + body
    }

    /** GET /notas/{id} -> busca uma nota pelo id. */
    @GetMapping("/{id}")
    public ResponseEntity<NotaResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    /**
     * GET /notas/matricula/{matriculaId} -> boletim do aluno.
     * Ex: todas as notas do João em todas as avaliações.
     */
    @GetMapping("/matricula/{matriculaId}")
    public ResponseEntity<List<NotaResponseDTO>> listarPorMatricula(@PathVariable Long matriculaId) {
        return ResponseEntity.ok(service.listarPorMatricula(matriculaId));
    }

    /**
     * GET /notas/avaliacao/{avaliacaoId} -> notas de uma avaliação.
     * Ex: quem tirou o quê na Prova de Matemática.
     */
    @GetMapping("/avaliacao/{avaliacaoId}")
    public ResponseEntity<List<NotaResponseDTO>> listarPorAvaliacao(@PathVariable Long avaliacaoId) {
        return ResponseEntity.ok(service.listarPorAvaliacao(avaliacaoId));
    }

    /**
     * PUT /notas/{id} -> atualiza uma nota.
     * Body igual ao de criação.
     */
    @PutMapping("/{id}")
    public ResponseEntity<NotaResponseDTO> atualizar(@PathVariable Long id,
                                                     @RequestBody @Valid NotaRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    /**
     * DELETE /notas/{id} -> exclui uma nota.
     * Retorna 204 No Content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
