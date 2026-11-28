package com.monitoramento.escolar.projeto.instituto.relatorio.dto;

import com.monitoramento.escolar.projeto.instituto.relatorio.model.SolicitacaoRelatorio;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.StatusSolicitacao;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.TipoRelatorio;

import java.time.LocalDate;

/**
 * DTO de SAÍDA de Solicitação de Relatório — o que a API devolve.
 *
 * Devolve ids + nomes de exibição (responsável, aluno) + status.
 */
public record SolicitacaoRelatorioResponseDTO(
        Long id,
        LocalDate dataSolicitacao,
        StatusSolicitacao status,
        TipoRelatorio tipo,
        String observacao,
        Long responsavelId,
        String responsavelNome, // ex: "Maria Souza"
        Long alunoId,
        String alunoNome        // ex: "João Silva"
) {

    /**
     * Construtor de conveniência: converte a entidade direto pro DTO.
     *
     * ATENÇÃO: acessa responsavel.getNome() e aluno.getNome() — deve
     * ser chamado DENTRO de uma transação (@Transactional), senão
     * LazyInitializationException.
     */
    public SolicitacaoRelatorioResponseDTO(SolicitacaoRelatorio solicitacao) {
        this(
                solicitacao.getId(),
                solicitacao.getDataSolicitacao(),
                solicitacao.getStatus(),
                solicitacao.getTipo(),
                solicitacao.getObservacao(),
                solicitacao.getResponsavel().getId(),
                solicitacao.getResponsavel().getNome(),
                solicitacao.getAluno().getId(),
                solicitacao.getAluno().getNome()
        );
    }
}
