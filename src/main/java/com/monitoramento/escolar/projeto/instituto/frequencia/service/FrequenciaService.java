package com.monitoramento.escolar.projeto.instituto.frequencia.service;

import com.monitoramento.escolar.projeto.instituto.frequencia.dto.FrequenciaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.frequencia.dto.FrequenciaResponseDTO;

import java.time.LocalDate;
import java.util.List;

/**
 * Interface do service de Frequencia — o "contrato" das operações.
 *
 * QUEM IMPLEMENTA? -> FrequenciaServiceImpl
 * QUEM USA?        -> FrequenciaController
 *
 * Todos os métodos recebem/devolvem DTOs — nunca entidades.
 */
public interface FrequenciaService {

    /** Registra uma frequência. Valida duplicata (matrícula+data). */
    FrequenciaResponseDTO criar(FrequenciaRequestDTO dto);

    /** Busca uma frequência pelo id. Lança 404 se não existir. */
    FrequenciaResponseDTO buscarPorId(Long id);

    /** Lista todas as frequências de uma matrícula (histórico do aluno). */
    List<FrequenciaResponseDTO> listarPorMatricula(Long matriculaId);

    /** Lista as frequências de uma data específica (chamada do dia). */
    List<FrequenciaResponseDTO> listarPorData(LocalDate data);

    /** Lista as frequências de uma turma numa data (quem faltou hoje). */
    List<FrequenciaResponseDTO> listarPorTurmaEData(Long turmaId, LocalDate data);

    /** Atualiza uma frequência existente. */
    FrequenciaResponseDTO atualizar(Long id, FrequenciaRequestDTO dto);

    /** Exclui uma frequência. */
    void excluir(Long id);
}
