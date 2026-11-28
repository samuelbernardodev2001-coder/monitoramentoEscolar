package com.monitoramento.escolar.projeto.instituto.estrutura.curso.controller;

import com.monitoramento.escolar.projeto.instituto.estrutura.curso.dto.SerieRequestBodyDTO;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.dto.SerieResponseDTO;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.service.SerieService; // Injeta a INTERFACE
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Controller REST de Série.
 *
 * POR QUE SEM @RequestMapping NA CLASSE?
 * - As rotas de série são de DOIS tipos:
 *     /cursos/{cursoId}/series  -> criar/listar dentro de um curso
 *     /series/{id}              -> buscar/atualizar/excluir uma série
 * - Se eu usasse @RequestMapping("/series") na classe, não conseguiria
 *   expor a rota aninhada /cursos/{id}/series.
 * - Então cada método declara seu caminho completo.
 *
 * RESPONSABILIDADE:
 * - Receber HTTP, validar o body (@Valid), chamar SerieService, devolver status.
 * - O service recebe cursoId + nome e monta o SerieRequestDTO internamente
 *   (porque o cliente não pode enviar a entidade Curso no JSON).
 */
@RestController
@RequiredArgsConstructor
public class SerieController {

    private final SerieService service; // Interface injetada (impl: SerieServiceImpl)

    /**
     * POST /cursos/{cursoId}/series -> cria uma série dentro de um curso.
     *
     * Exemplo de body: { "nome": "1º Ano" }
     * O cursoId vem da URL — o service busca a entidade Curso no banco.
     * Retorna 201 Created com header Location.
     */
    @PostMapping("/cursos/{cursoId}/series")
    public ResponseEntity<SerieResponseDTO> criar(@PathVariable Long cursoId,
                                                  @RequestBody @Valid SerieRequestBodyDTO dto) {
        SerieResponseDTO criada = service.criar(cursoId, dto.nome());

        // Monta URI do recurso criado: /series/{id}
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/series/{id}")
                .buildAndExpand(criada.id())
                .toUri();

        return ResponseEntity.created(location).body(criada); // 201 + body
    }

    /**
     * GET /cursos/{cursoId}/series -> lista todas as séries de um curso.
     * Ex: GET /cursos/1/series -> [ {"id":1,"nome":"1º Ano"}, ... ]
     */
    @GetMapping("/cursos/{cursoId}/series")
    public ResponseEntity<List<SerieResponseDTO>> listarPorCurso(@PathVariable Long cursoId) {
        return ResponseEntity.ok(service.listarPorCurso(cursoId)); // 200 OK
    }

    /** GET /series/{id} -> busca uma série específica pelo id. */
    @GetMapping("/series/{id}")
    public ResponseEntity<SerieResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    /**
     * PUT /series/{id} -> atualiza uma série.
     *
     * Body: { "nome": "2º Ano", "cursoId": 3 }
     * - nome    -> novo nome (obrigatório)
     * - cursoId -> opcional; se informado, "move" a série pra outro curso
     */
    @PutMapping("/series/{id}")
    public ResponseEntity<SerieResponseDTO> atualizar(@PathVariable Long id,
                                                      @RequestBody @Valid SerieRequestBodyDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto.cursoId(), dto.nome()));
    }

    /**
     * DELETE /series/{id} -> exclui uma série.
     * Retorna 204 No Content.
     */
    @DeleteMapping("/series/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
