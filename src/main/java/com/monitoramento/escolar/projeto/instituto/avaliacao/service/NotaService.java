package com.monitoramento.escolar.projeto.instituto.avaliacao.service;

import com.monitoramento.escolar.projeto.instituto.avaliacao.dto.NotaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.avaliacao.dto.NotaResponseDTO;

import java.util.List;

/**
 * Interface do service de Nota — o "contrato" das operações.
 *
 * QUEM IMPLEMENTA? -> NotaServiceImpl
 * QUEM USA?        -> NotaController
 *
 * Todos os métodos recebem/devolvem DTOs — nunca entidades.
 */
public interface NotaService {

    /** Lança uma nota. Valida duplicata (matrícula+avaliação). */
    NotaResponseDTO criar(NotaRequestDTO dto);

    /** Busca uma nota pelo id. Lança 404 se não existir. */
    NotaResponseDTO buscarPorId(Long id);

    /** Lista todas as notas de uma matrícula (boletim do aluno). */
    List<NotaResponseDTO> listarPorMatricula(Long matriculaId);

    /** Lista todas as notas de uma avaliação. */
    List<NotaResponseDTO> listarPorAvaliacao(Long avaliacaoId);

    /** Atualiza uma nota existente. */
    NotaResponseDTO atualizar(Long id, NotaRequestDTO dto);

    /** Exclui uma nota. */
    void excluir(Long id);
}
