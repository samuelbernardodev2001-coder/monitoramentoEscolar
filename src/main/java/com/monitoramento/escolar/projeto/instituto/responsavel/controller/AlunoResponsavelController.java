package com.monitoramento.escolar.projeto.instituto.responsavel.controller;

import com.monitoramento.escolar.projeto.instituto.responsavel.dto.AlunoResponsavelRequestDTO;
import com.monitoramento.escolar.projeto.instituto.responsavel.dto.AlunoResponsavelResponseDTO;
import com.monitoramento.escolar.projeto.instituto.responsavel.service.AlunoResponsavelService; // Injeta a INTERFACE
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Controller REST de AlunoResponsavel — gerencia os vínculos
 * aluno ↔ responsável (com parentesco).
 *
 * Rotas:
 * - POST   /aluno-responsaveis                          -> cria vínculo
 * - GET    /aluno-responsaveis/aluno/{alunoId}          -> responsáveis do aluno
 * - GET    /aluno-responsaveis/responsavel/{id}         -> alunos do responsável
 * - DELETE /aluno-responsaveis/{id}                     -> remove vínculo
 *
 * RESPONSABILIDADE:
 * - Receber HTTP, converter JSON <-> DTO, chamar o service, devolver status.
 * - SEM regra de negócio — tudo delega pro AlunoResponsavelService.
 *
 * @RestController -> devolve JSON automaticamente
 * @RequestMapping("/aluno-responsaveis") -> prefixo de todas as rotas
 * @RequiredArgsConstructor -> injeta AlunoResponsavelService via construtor
 */
@RestController
@RequestMapping("/aluno-responsaveis")
@RequiredArgsConstructor
public class AlunoResponsavelController {

    private final AlunoResponsavelService service; // Interface injetada

    /**
     * POST /aluno-responsaveis -> vincula um responsável a um aluno.
     * Body: { "alunoId": 1, "responsavelId": 1, "parentesco": "Mãe" }
     * Retorna 201 Created com header Location.
     */
    @PostMapping
    public ResponseEntity<AlunoResponsavelResponseDTO> criar(@RequestBody @Valid AlunoResponsavelRequestDTO dto) {
        AlunoResponsavelResponseDTO criado = service.criar(dto);

        // Monta URI do recurso criado: /aluno-responsaveis/{id}
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criado.id())
                .toUri();

        return ResponseEntity.created(location).body(criado); // 201 + body
    }

    /**
     * GET /aluno-responsaveis/aluno/{alunoId} -> responsáveis de um aluno.
     * Ex: quem pode receber o boletim do João.
     */
    @GetMapping("/aluno/{alunoId}")
    public ResponseEntity<List<AlunoResponsavelResponseDTO>> listarPorAluno(@PathVariable Long alunoId) {
        return ResponseEntity.ok(service.listarPorAluno(alunoId));
    }

    /**
     * GET /aluno-responsaveis/responsavel/{responsavelId} -> alunos de um responsável.
     * Ex: quais filhos a Maria acompanha.
     */
    @GetMapping("/responsavel/{responsavelId}")
    public ResponseEntity<List<AlunoResponsavelResponseDTO>> listarPorResponsavel(@PathVariable Long responsavelId) {
        return ResponseEntity.ok(service.listarPorResponsavel(responsavelId));
    }

    /**
     * DELETE /aluno-responsaveis/{id} -> remove um vínculo.
     * Retorna 204 No Content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
