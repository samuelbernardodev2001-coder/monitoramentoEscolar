package com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.controller;

import com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.dto.AnoLetivoRequestDTO;
import com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.dto.AnoLetivoResponseDTO;
import com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.service.AnoLetivoService; // Injeta a INTERFACE, não a implementação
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
 * Controller REST de Ano Letivo — a "porta de entrada" da API.
 *
 * RESPONSABILIDADE:
 * - Receber requisições HTTP (GET, POST, PUT, PATCH, DELETE)
 * - Converter JSON <-> DTO automaticamente (@RequestBody/@ResponseBody)
 * - Chamar o service e devolver ResponseEntity com status HTTP correto
 *
 * O controller NÃO tem regra de negócio — só delega pro service.
 *
 * @RestController -> é um @Controller que já devolve JSON (sem view)
 * @RequestMapping("/anos-letivos") -> todas as rotas começam com /anos-letivos
 * @RequiredArgsConstructor -> injeta o service via construtor (Lombok)
 */
@RestController
@RequestMapping("/anos-letivos")
@RequiredArgsConstructor
public class AnoLetivoController {

    private final AnoLetivoService service; // Service injetado pelo construtor (interface)

    /**
     * POST /anos-letivos -> cria um novo ano letivo.
     *
     * @RequestBody -> converte o JSON do body pro record AnoLetivoRequestDTO
     * @Valid      -> dispara as validações (@NotBlank, @NotNull); se falhar, 400
     *
     * ResponseEntity.created(location) -> devolve HTTP 201 Created
     * com header "Location" apontando pro recurso criado (boa prática REST).
     */
    @PostMapping
    public ResponseEntity<AnoLetivoResponseDTO> criar(@RequestBody @Valid AnoLetivoRequestDTO dto) {
        AnoLetivoResponseDTO criado = service.criar(dto);

        // Monta a URI do recurso criado: /anos-letivos/{id}
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criado.id())
                .toUri();

        return ResponseEntity.created(location).body(criado); // 201 + body
    }

    /** GET /anos-letivos -> lista TODOS os anos letivos. */
    @GetMapping
    public ResponseEntity<List<AnoLetivoResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar()); // 200 OK + lista
    }

    /**
     * GET /anos-letivos/paginado?page=0&size=10&sort=ano -> lista paginada.
     *
     * @PageableDefault -> se o client não mandar params, usa size=10 sort=ano
     * Pageable -> objeto que carrega page, size, sort vindos da query string
     */
    @GetMapping("/paginado")
    public ResponseEntity<Page<AnoLetivoResponseDTO>> listarPaginado(
            @PageableDefault(size = 10, sort = "ano") Pageable pageable) {
        return ResponseEntity.ok(service.listarPaginado(pageable));
    }

    /** GET /anos-letivos/ativo -> busca o ano letivo vigente. */
    @GetMapping("/ativo")
    public ResponseEntity<AnoLetivoResponseDTO> buscarAtivo() {
        return ResponseEntity.ok(service.buscarAtivo());
    }

    /** GET /anos-letivos/{id} -> busca um ano letivo específico. */
    @GetMapping("/{id}")
    public ResponseEntity<AnoLetivoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    /**
     * PUT /anos-letivos/{id} -> atualiza um ano letivo (substituição completa).
     * @PathVariable -> pega o {id} da URL
     * @RequestBody @Valid -> JSON validado
     */
    @PutMapping("/{id}")
    public ResponseEntity<AnoLetivoResponseDTO> atualizar(@PathVariable Long id,
                                                          @RequestBody @Valid AnoLetivoRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    /** PATCH /anos-letivos/{id}/ativar -> ativa o ano letivo (desativa os outros). */
    @PatchMapping("/{id}/ativar")
    public ResponseEntity<AnoLetivoResponseDTO> ativar(@PathVariable Long id) {
        return ResponseEntity.ok(service.ativar(id));
    }

    /** PATCH /anos-letivos/{id}/desativar -> desativa o ano letivo. */
    @PatchMapping("/{id}/desativar")
    public ResponseEntity<AnoLetivoResponseDTO> desativar(@PathVariable Long id) {
        return ResponseEntity.ok(service.desativar(id));
    }

    /**
     * DELETE /anos-letivos/{id} -> exclui um ano letivo.
     * ResponseEntity<Void> -> não devolve body, só status.
     * noContent() -> HTTP 204 (sucesso sem conteúdo).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}