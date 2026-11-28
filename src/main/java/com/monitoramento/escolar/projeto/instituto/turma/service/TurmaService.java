package com.monitoramento.escolar.projeto.instituto.turma.service;

import com.monitoramento.escolar.projeto.instituto.turma.dto.TurmaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.turma.dto.TurmaResponseDTO;

import java.util.List;

/**
 * Interface do service de Turma — o "contrato" das operações.
 *
 * QUEM IMPLEMENTA? -> TurmaServiceImpl
 * QUEM USA?        -> TurmaController
 *
 * Todos os métodos recebem/devolvem DTOs — nunca entidades.
 */
public interface TurmaService {

    /** Cria uma turma. Valida unicidade (série+turno+ano letivo). */
    TurmaResponseDTO criar(TurmaRequestDTO dto);

    /** Busca uma turma pelo id. Lança 404 se não existir. */
    TurmaResponseDTO buscarPorId(Long id);

    /** Lista todas as turmas. */
    List<TurmaResponseDTO> listar();

    /** Lista as turmas de uma série específica. */
    List<TurmaResponseDTO> listarPorSerie(Long serieId);

    /** Lista as turmas de um ano letivo específico. */
    List<TurmaResponseDTO> listarPorAnoLetivo(Long anoLetivoId);

    /** Atualiza uma turma existente. */
    TurmaResponseDTO atualizar(Long id, TurmaRequestDTO dto);

    /** Exclui uma turma. */
    void excluir(Long id);
}
