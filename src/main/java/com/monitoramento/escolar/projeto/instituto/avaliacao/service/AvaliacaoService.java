package com.monitoramento.escolar.projeto.instituto.avaliacao.service;

import com.monitoramento.escolar.projeto.instituto.avaliacao.dto.AvaliacaoRequestDTO;
import com.monitoramento.escolar.projeto.instituto.avaliacao.dto.AvaliacaoResponseDTO;

import java.util.List;

/**
 * Interface do service de Avaliacao — o "contrato" das operações.
 *
 * QUEM IMPLEMENTA? -> AvaliacaoServiceImpl
 * QUEM USA?        -> AvaliacaoController
 *
 * Todos os métodos recebem/devolvem DTOs — nunca entidades.
 */
public interface AvaliacaoService {

    /** Cria uma avaliação. Valida unicidade (título+tipo+data+vínculo). */
    AvaliacaoResponseDTO criar(AvaliacaoRequestDTO dto);

    /** Busca uma avaliação pelo id. Lança 404 se não existir. */
    AvaliacaoResponseDTO buscarPorId(Long id);

    /** Lista todas as avaliações de um vínculo turma-disciplina. */
    List<AvaliacaoResponseDTO> listarPorTurmaDisciplina(Long turmaDisciplinaId);

    /** Lista todas as avaliações de uma disciplina. */
    List<AvaliacaoResponseDTO> listarPorDisciplina(Long disciplinaId);

    /** Atualiza uma avaliação existente. */
    AvaliacaoResponseDTO atualizar(Long id, AvaliacaoRequestDTO dto);

    /** Exclui uma avaliação. */
    void excluir(Long id);
}
