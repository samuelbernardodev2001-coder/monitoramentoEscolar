package com.monitoramento.escolar.projeto.instituto.relatorio.controller;

import com.monitoramento.escolar.projeto.instituto.relatorio.dto.RelatorioRequestDTO;
import com.monitoramento.escolar.projeto.instituto.relatorio.dto.RelatorioResponseDTO;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.StatusRelatorio;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.TipoRelatorio;
import com.monitoramento.escolar.projeto.instituto.relatorio.service.RelatorioService; // Injeta a INTERFACE
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Controller REST de Relatorio — relatórios enviados aos responsáveis.
 *
 * Rotas base: /relatorios
 * Extras: /relatorios/aluno/{id}, /relatorios/tipo/{tipo},
 *         /relatorios/status/{status}, /relatorios/aluno/{id}/status/{status}
 *
 * RESPONSABILIDADE:
 * - Receber HTTP, converter JSON <-> DTO, chamar o service, devolver status.
 * - SEM regra de negócio — tudo delega pro RelatorioService.
 *
 * @RestController -> devolve JSON automaticamente
 * @RequestMapping("/relatorios") -> prefixo de todas as rotas
 * @RequiredArgsConstructor -> injeta RelatorioService via construtor
 */
@RestController
@RequestMapping("/relatorios")
@RequiredArgsConstructor
public class RelatorioController {

    private final RelatorioService service; // Interface injetada (impl: RelatorioServiceImpl)

    /**
     * POST /relatorios -> cria um relatório.
     * Body: { "titulo": "Desempenho - João - 1º Bim", "tipo": "DESEMPENHO",
     *         "conteudo": "João tem média 5.2 em Matemática...",
     *         "alunoId": 1, "professorId": 1 }
     * Retorna 201 Created com header Location.
     */
    @PostMapping
    public ResponseEntity<RelatorioResponseDTO> criar(@RequestBody @Valid RelatorioRequestDTO dto) {
        RelatorioResponseDTO criado = service.criar(dto);

        // Monta URI do recurso criado: /relatorios/{id}
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criado.id())
                .toUri();

        return ResponseEntity.created(location).body(criado); // 201 + body
    }

    /** GET /relatorios/{id} -> busca um relatório pelo id. */
    @GetMapping("/{id}")
    public ResponseEntity<RelatorioResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    /**
     * GET /relatorios/aluno/{alunoId} -> relatórios de um aluno.
     * Ex: todos os relatórios do João.
     */
    @GetMapping("/aluno/{alunoId}")
    public ResponseEntity<List<RelatorioResponseDTO>> listarPorAluno(@PathVariable Long alunoId) {
        return ResponseEntity.ok(service.listarPorAluno(alunoId));
    }

    /**
     * GET /relatorios/tipo/{tipo} -> relatórios de um tipo.
     * Ex: GET /relatorios/tipo/DESEMPENHO -> só os de desempenho.
     */
    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<RelatorioResponseDTO>> listarPorTipo(@PathVariable TipoRelatorio tipo) {
        return ResponseEntity.ok(service.listarPorTipo(tipo));
    }

    /**
     * GET /relatorios/status/{status} -> relatórios com um status.
     * Ex: GET /relatorios/status/ENVIADO -> só os enviados.
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<RelatorioResponseDTO>> listarPorStatus(@PathVariable StatusRelatorio status) {
        return ResponseEntity.ok(service.listarPorStatus(status));
    }

    /**
     * GET /relatorios/aluno/{alunoId}/status/{status} -> relatórios de um aluno por status.
     * Ex: relatórios ENVIADOS do João.
     */
    @GetMapping("/aluno/{alunoId}/status/{status}")
    public ResponseEntity<List<RelatorioResponseDTO>> listarPorAlunoEStatus(
            @PathVariable Long alunoId, @PathVariable StatusRelatorio status) {
        return ResponseEntity.ok(service.listarPorAlunoEStatus(alunoId, status));
    }

    /**
     * PUT /relatorios/{id} -> atualiza um relatório.
     * Body igual ao de criação.
     */
    @PutMapping("/{id}")
    public ResponseEntity<RelatorioResponseDTO> atualizar(@PathVariable Long id,
                                                          @RequestBody @Valid RelatorioRequestDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    /**
     * DELETE /relatorios/{id} -> exclui um relatório.
     * Retorna 204 No Content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
