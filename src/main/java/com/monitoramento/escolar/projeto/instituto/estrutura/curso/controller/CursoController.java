package com.monitoramento.escolar.projeto.instituto.estrutura.curso.controller;

import com.monitoramento.escolar.projeto.instituto.estrutura.curso.dto.CursoRequestDTO;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.dto.CursoResponseDTO;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.service.CursoService; // Injeta a INTERFACE
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Controller REST de Curso — porta de entrada da API de cursos.
 *
 * Rotas base: /cursos
 *
 * RESPONSABILIDADE:
 * - Receber HTTP, converter JSON <-> DTO, chamar o service, devolver status.
 * - SEM regra de negócio — tudo delega pro CursoService.
 *
 * @RestController -> devolve JSON automaticamente
 * @RequestMapping("/cursos") -> prefixo de todas as rotas
 * @RequiredArgsConstructor -> injeta CursoService via construtor
 */
@RestController
@RequestMapping("/cursos")
@RequiredArgsConstructor
public class CursoController {

    private final CursoService service; // Interface injetada (impl: CursoServiceImpl)

    /**
     * POST /cursos -> cria um curso.
     * Body JSON: { "nome": "Ensino Médio", "descricao": "..." }
     * Retorna 201 Created com header Location.
     */
    @PostMapping
    public ResponseEntity<CursoResponseDTO> criar(@RequestBody @Valid CursoRequestDTO dto) {
        CursoResponseDTO criado = service.criar(dto);

        // Monta URI do recurso criado: /cursos/{id}
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criado.id())
                .toUri();

        return ResponseEntity.created(location).body(criado); // 201 + body
    }

    /** GET /cursos -> lista TODOS os cursos com suas séries. */
    @GetMapping
    public ResponseEntity<List<CursoResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar()); // 200 OK
    }

    /**
     * GET /cursos/paginado?page=0&size=10&sort=nome -> lista paginada.
     * Pageable vem da query string; @PageableDefault define o padrão.
     */
    @GetMapping("/paginado")
    public ResponseEntity<Page<CursoResponseDTO>> listarPaginado(
            @PageableDefault(size = 10, sort = "nome") Pageable pageable) {
        return ResponseEntity.ok(service.listarPaginado(pageable));
    }

    /** GET /cursos/{id} -> busca um curso pelo id (com séries). */
    @GetMapping("/{id}")
    public ResponseEntity<CursoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    /**
     * PUT /cursos/{id} -> atualiza um curso.
     * Substituição completa dos campos nome/descricao.
     */
    @PutMapping("/{id}")
    public ResponseEntity<CursoResponseDTO> atualizar(@PathVariable Long id,
                                                      @RequestBody @Valid CursoRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    /**
     * DELETE /cursos/{id} -> exclui um curso.
     * ATENÇÃO: as séries vinculadas são deletadas em cascata.
     * Retorna 204 No Content (sem body).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
