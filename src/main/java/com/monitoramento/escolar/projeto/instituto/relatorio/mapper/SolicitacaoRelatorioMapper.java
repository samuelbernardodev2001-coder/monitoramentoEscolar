package com.monitoramento.escolar.projeto.instituto.relatorio.mapper;

import com.monitoramento.escolar.projeto.instituto.aluno.model.Aluno;
import com.monitoramento.escolar.projeto.instituto.relatorio.dto.SolicitacaoRelatorioRequestDTO;
import com.monitoramento.escolar.projeto.instituto.relatorio.dto.SolicitacaoRelatorioResponseDTO;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.SolicitacaoRelatorio;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.StatusSolicitacao;
import com.monitoramento.escolar.projeto.instituto.responsavel.model.Responsavel;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Mapper de SolicitacaoRelatorio — converte entre DTOs e a entidade.
 *
 * @Component -> Spring gerencia como bean, pode ser injetado.
 *
 * Como o DTO tem IDs (responsavelId, alunoId), o toEntity recebe as
 * entidades Responsavel e Aluno já buscadas pelo service.
 */
@Component
public class SolicitacaoRelatorioMapper {

    /**
     * DTO + entidades -> nova SolicitacaoRelatorio (sem id).
     *
     * Regras automáticas:
     * - dataSolicitacao = hoje
     * - status = PENDENTE (sempre começa pendente)
     */
    public SolicitacaoRelatorio toEntity(SolicitacaoRelatorioRequestDTO dto,
                                         Responsavel responsavel, Aluno aluno) {
        return SolicitacaoRelatorio.builder()
                .dataSolicitacao(LocalDate.now())
                .status(StatusSolicitacao.PENDENTE) // sempre começa pendente
                .tipo(dto.tipo())
                .observacao(dto.observacao())
                .responsavel(responsavel)
                .aluno(aluno)
                .build();
    }

    /** Entidade -> DTO de resposta. */
    public SolicitacaoRelatorioResponseDTO toResponse(SolicitacaoRelatorio solicitacao) {
        return new SolicitacaoRelatorioResponseDTO(solicitacao);
    }

    /** Lista de entidades -> lista de DTOs. */
    public List<SolicitacaoRelatorioResponseDTO> toResponseList(List<SolicitacaoRelatorio> solicitacoes) {
        return solicitacoes.stream().map(this::toResponse).toList();
    }
}
