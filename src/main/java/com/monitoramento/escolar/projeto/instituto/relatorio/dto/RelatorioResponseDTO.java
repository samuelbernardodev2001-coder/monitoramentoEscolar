package com.monitoramento.escolar.projeto.instituto.relatorio.dto;

import com.monitoramento.escolar.projeto.instituto.relatorio.model.Relatorio;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.StatusRelatorio;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.TipoRelatorio;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO de SAÍDA de Relatório — o que a API devolve.
 *
 * Devolve ids + nomes de exibição (aluno, professor) pra não
 * precisar de queries extras no frontend.
 */
public record RelatorioResponseDTO(
        Long id,
        String titulo,
        TipoRelatorio tipo,
        StatusRelatorio status,
        String conteudo,
        LocalDate dataGeracao,
        LocalDateTime dataEnvio,
        Long alunoId,
        String alunoNome,       // ex: "João Silva"
        Long professorId,       // null se gerado pelo sistema
        String professorNome,   // null se gerado pelo sistema
        Long solicitacaoId      // null se não atende a uma solicitação
) {

    /**
     * Construtor de conveniência: converte a entidade direto pro DTO.
     *
     * ATENÇÃO: acessa aluno.getNome() e professor.getNome() — deve ser
     * chamado DENTRO de uma transação (@Transactional), senão
     * LazyInitializationException. professor pode ser null.
     */
    public RelatorioResponseDTO(Relatorio relatorio) {
        this(
                relatorio.getId(),
                relatorio.getTitulo(),
                relatorio.getTipo(),
                relatorio.getStatus(),
                relatorio.getConteudo(),
                relatorio.getDataGeracao(),
                relatorio.getDataEnvio(),
                relatorio.getAluno().getId(),
                relatorio.getAluno().getNome(),
                relatorio.getProfessor() != null ? relatorio.getProfessor().getId() : null,
                relatorio.getProfessor() != null ? relatorio.getProfessor().getNome() : null,
                relatorio.getSolicitacao() != null ? relatorio.getSolicitacao().getId() : null
        );
    }
}
