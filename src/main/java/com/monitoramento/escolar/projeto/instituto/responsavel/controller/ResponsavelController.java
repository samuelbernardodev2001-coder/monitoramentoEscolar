package com.monitoramento.escolar.projeto.instituto.responsavel.controller;

import com.monitoramento.escolar.projeto.instituto.responsavel.dto.ResponsavelRequestDTO;
import com.monitoramento.escolar.projeto.instituto.responsavel.dto.ResponsavelResponseDTO;
import com.monitoramento.escolar.projeto.instituto.responsavel.service.ResponsavelService; // Injeta a INTERFACE
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Controller REST de Responsavel — responsáveis pelos alunos.
 *
 * Rotas base: /responsaveis
 *
 * RESPONSABILIDADE:
 * - Receber HTTP, converter JSON <-> DTO, chamar o service, devolver status.
 * - SEM regra de negócio — tudo delega pro ResponsavelService.
 *
 * @RestController -> devolve JSON automaticamente
 * @RequestMapping("/responsaveis") -> prefixo de todas as rotas
 * @RequiredArgsConstructor -> injeta ResponsavelService via construtor
 */
@RestController
@RequestMapping("/responsaveis")
@RequiredArgsConstructor
public class ResponsavelController {

    private final ResponsavelService service; // Interface injetada (impl: ResponsavelServiceImpl)

    /**
     * POST /responsaveis -> cria um responsável.
     * Body: { "nome": "Maria Souza", "cpf": "123.456.789-00",
     *         "telefone": "11999998888", "email": "maria@email.com" }
     * Retorna 201 Created com header Location.
     */
    @PostMapping
    public ResponseEntity<ResponsavelResponseDTO> criar(@RequestBody @Valid ResponsavelRequestDTO dto) {
        ResponsavelResponseDTO criado = service.criar(dto);

        // Monta URI do recurso criado: /responsaveis/{id}
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criado.id())
                .toUri();

        return ResponseEntity.created(location).body(criado); // 201 + body
    }

    /** GET /responsaveis -> lista todos os responsáveis. */
    @GetMapping
    public ResponseEntity<List<ResponsavelResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar()); // 200 OK
    }

    /** GET /responsaveis/{id} -> busca um responsável pelo id. */
    @GetMapping("/{id}")
    public ResponseEntity<ResponsavelResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    /**
     * PUT /responsaveis/{id} -> atualiza um responsável.
     * Substituição completa dos campos.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ResponsavelResponseDTO> atualizar(@PathVariable Long id,
                                                            @RequestBody @Valid ResponsavelRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    /**
     * DELETE /responsaveis/{id} -> exclui um responsável.
     * Retorna 204 No Content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
