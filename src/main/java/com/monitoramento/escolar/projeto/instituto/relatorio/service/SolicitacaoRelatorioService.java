package com.monitoramento.escolar.projeto.instituto.relatorio.service;

import com.monitoramento.escolar.projeto.instituto.relatorio.dto.SolicitacaoRelatorioRequestDTO;
import com.monitoramento.escolar.projeto.instituto.relatorio.dto.SolicitacaoRelatorioResponseDTO;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.StatusSolicitacao;

import java.util.List;

/**
 * Interface do service de SolicitacaoRelatorio — o "contrato" das operações.
 *
 * QUEM IMPLEMENTA? -> SolicitacaoRelatorioServiceImpl
 * QUEM USA?        -> SolicitacaoRelatorioController
 *
 * Todos os métodos recebem/devolvem DTOs — nunca entidades.
 */
public interface SolicitacaoRelatorioService {

    /** Cria uma solicitação de relatório. Status padrão: PENDENTE. */
    SolicitacaoRelatorioResponseDTO criar(SolicitacaoRelatorioRequestDTO dto);

    /** Busca uma solicitação pelo id. Lança 404 se não existir. */
    SolicitacaoRelatorioResponseDTO buscarPorId(Long id);

    /** Lista todas as solicitações de um responsável. */
    List<SolicitacaoRelatorioResponseDTO> listarPorResponsavel(Long responsavelId);

    /** Lista todas as solicitações de um aluno. */
    List<SolicitacaoRelatorioResponseDTO> listarPorAluno(Long alunoId);

    /** Lista todas as solicitações com um status. */
    List<SolicitacaoRelatorioResponseDTO> listarPorStatus(StatusSolicitacao status);

    /** Atualiza o status de uma solicitação (ex: PENDENTE -> ATENDIDA). */
    SolicitacaoRelatorioResponseDTO atualizarStatus(Long id, StatusSolicitacao status);

    /** Exclui uma solicitação. */
    void excluir(Long id);
}
