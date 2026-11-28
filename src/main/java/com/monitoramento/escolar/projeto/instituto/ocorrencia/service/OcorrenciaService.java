package com.monitoramento.escolar.projeto.instituto.ocorrencia.service;

import com.monitoramento.escolar.projeto.instituto.ocorrencia.dto.OcorrenciaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.ocorrencia.dto.OcorrenciaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.ocorrencia.model.TipoOcorrencia;

import java.time.LocalDate;
import java.util.List;

/**
 * Interface do service de Ocorrencia — o "contrato" das operações.
 *
 * QUEM IMPLEMENTA? -> OcorrenciaServiceImpl
 * QUEM USA?        -> OcorrenciaController
 *
 * Todos os métodos recebem/devolvem DTOs — nunca entidades.
 */
public interface OcorrenciaService {

    /** Registra uma ocorrência. Sem validação de duplicata (eventos livres). */
    OcorrenciaResponseDTO criar(OcorrenciaRequestDTO dto);

    /** Busca uma ocorrência pelo id. Lança 404 se não existir. */
    OcorrenciaResponseDTO buscarPorId(Long id);

    /** Lista todas as ocorrências de uma matrícula (histórico do aluno). */
    List<OcorrenciaResponseDTO> listarPorMatricula(Long matriculaId);

    /** Lista todas as ocorrências de um tipo (ex: só as GRAVE). */
    List<OcorrenciaResponseDTO> listarPorTipo(TipoOcorrencia tipo);

    /** Lista todas as ocorrências de uma data. */
    List<OcorrenciaResponseDTO> listarPorData(LocalDate data);

    /** Lista todas as ocorrências de uma turma. */
    List<OcorrenciaResponseDTO> listarPorTurma(Long turmaId);

    /** Atualiza uma ocorrência existente. */
    OcorrenciaResponseDTO atualizar(Long id, OcorrenciaRequestDTO dto);

    /** Exclui uma ocorrência. */
    void excluir(Long id);
}
