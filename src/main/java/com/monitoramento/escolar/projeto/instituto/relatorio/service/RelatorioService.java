package com.monitoramento.escolar.projeto.instituto.relatorio.service;

import com.monitoramento.escolar.projeto.instituto.relatorio.dto.RelatorioRequestDTO;
import com.monitoramento.escolar.projeto.instituto.relatorio.dto.RelatorioResponseDTO;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.StatusRelatorio;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.TipoRelatorio;

import java.util.List;

/**
 * Interface do service de Relatorio — o "contrato" das operações.
 *
 * QUEM IMPLEMENTA? -> RelatorioServiceImpl
 * QUEM USA?        -> RelatorioController
 *
 * Todos os métodos recebem/devolvem DTOs — nunca entidades.
 */
public interface RelatorioService {

    /** Cria um relatório. Status padrão: RASCUNHO. */
    RelatorioResponseDTO criar(RelatorioRequestDTO dto);

    /** Busca um relatório pelo id. Lança 404 se não existir. */
    RelatorioResponseDTO buscarPorId(Long id);

    /** Lista todos os relatórios de um aluno. */
    List<RelatorioResponseDTO> listarPorAluno(Long alunoId);

    /** Lista todos os relatórios de um tipo. */
    List<RelatorioResponseDTO> listarPorTipo(TipoRelatorio tipo);

    /** Lista todos os relatórios com um status. */
    List<RelatorioResponseDTO> listarPorStatus(StatusRelatorio status);

    /** Lista relatórios de um aluno filtrados por status. */
    List<RelatorioResponseDTO> listarPorAlunoEStatus(Long alunoId, StatusRelatorio status);

    /** Atualiza um relatório existente. */
    RelatorioResponseDTO atualizar(Long id, RelatorioRequestDTO dto);

    /** Exclui um relatório. */
    void excluir(Long id);
}
