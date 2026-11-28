package com.monitoramento.escolar.projeto.instituto.relatorio.controller;

import com.monitoramento.escolar.projeto.instituto.relatorio.dto.SolicitacaoRelatorioRequestDTO;
import com.monitoramento.escolar.projeto.instituto.relatorio.dto.SolicitacaoRelatorioResponseDTO;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.StatusSolicitacao;
import com.monitoramento.escolar.projeto.instituto.relatorio.service.SolicitacaoRelatorioService; // Injeta a INTERFACE
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Controller REST de SolicitacaoRelatorio — pedidos de relatório
 * feitos pelos responsáveis.
 *
 * Rotas base: /solicitacoes-relatorio
 * Extras: /solicitacoes-relatorio/responsavel/{id},
 *         /solicitacoes-relatorio/aluno/{id}, /solicitacoes-relatorio/status/{status},
 *         /solicitacoes-relatorio/{id}/status/{status}
 *
 * RESPONSABILIDADE:
 * - Receber HTTP, converter JSON <-> DTO, chamar o service, devolver status.
 * - SEM regra de negócio — tudo delega pro SolicitacaoRelatorioService.
 *
 * @RestController -> devolve JSON automaticamente
 * @RequestMapping("/solicitacoes-relatorio") -> prefixo de todas as rotas
 * @RequiredArgsConstructor -> injeta SolicitacaoRelatorioService via construtor
 */
@RestController
@RequestMapping("/solicitacoes-relatorio")
@RequiredArgsConstructor
public class SolicitacaoRelatorioController {

    private final SolicitacaoRelatorioService service; // Interface injetada

    /**
     * POST /solicitacoes-relatorio -> cria uma solicitação.
     * Body: { "responsavelId": 1, "alunoId": 1, "tipo": "DESEMPENHO",
     *         "observacao": "Quero saber por que vai mal em Matemática" }
     * Retorna 201 Created com header Location.
     */
    @PostMapping
    public ResponseEntity<SolicitacaoRelatorioResponseDTO> criar(@RequestBody @Valid SolicitacaoRelatorioRequestDTO dto) {
        SolicitacaoRelatorioResponseDTO criada = service.criar(dto);

        // Monta URI do recurso criado: /solicitacoes-relatorio/{id}
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criada.id())
                .toUri();

        return ResponseEntity.created(location).body(criada); // 201 + body
    }

    /** GET /solicitacoes-relatorio/{id} -> busca uma solicitação pelo id. */
    @GetMapping("/{id}")
    public ResponseEntity<SolicitacaoRelatorioResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    /**
     * GET /solicitacoes-relatorio/responsavel/{responsavelId} -> solicitações de um responsável.
     * Ex: histórico de pedidos da Maria.
     */
    @GetMapping("/responsavel/{responsavelId}")
    public ResponseEntity<List<SolicitacaoRelatorioResponseDTO>> listarPorResponsavel(@PathVariable Long responsavelId) {
        return ResponseEntity.ok(service.listarPorResponsavel(responsavelId));
    }

    /**
     * GET /solicitacoes-relatorio/aluno/{alunoId} -> solicitações de um aluno.
     * Ex: todos os pedidos de relatório sobre o João.
     */
    @GetMapping("/aluno/{alunoId}")
    public ResponseEntity<List<SolicitacaoRelatorioResponseDTO>> listarPorAluno(@PathVariable Long alunoId) {
        return ResponseEntity.ok(service.listarPorAluno(alunoId));
    }

    /**
     * GET /solicitacoes-relatorio/status/{status} -> solicitações com um status.
     * Ex: GET /solicitacoes-relatorio/status/PENDENTE -> só as pendentes.
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<SolicitacaoRelatorioResponseDTO>> listarPorStatus(@PathVariable StatusSolicitacao status) {
        return ResponseEntity.ok(service.listarPorStatus(status));
    }

    /**
     * PATCH /solicitacoes-relatorio/{id}/status/{status} -> atualiza o status.
     * Ex: PATCH /solicitacoes-relatorio/1/status/ATENDIDA
     * Usado quando o relatório é gerado ou a solicitação é cancelada.
     */
    @PatchMapping("/{id}/status/{status}")
    public ResponseEntity<SolicitacaoRelatorioResponseDTO> atualizarStatus(
            @PathVariable Long id, @PathVariable StatusSolicitacao status) {
        return ResponseEntity.ok(service.atualizarStatus(id, status));
    }

    /**
     * DELETE /solicitacoes-relatorio/{id} -> exclui uma solicitação.
     * Retorna 204 No Content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
