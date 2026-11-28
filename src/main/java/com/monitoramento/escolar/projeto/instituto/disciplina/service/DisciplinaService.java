package com.monitoramento.escolar.projeto.instituto.disciplina.service;

import com.monitoramento.escolar.projeto.instituto.disciplina.dto.DisciplinaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.disciplina.dto.DisciplinaResponseDTO;

import java.util.List;

/**
 * Interface do service de Disciplina — o "contrato" das operações.
 *
 * QUEM IMPLEMENTA? -> DisciplinaServiceImpl
 * QUEM USA?        -> DisciplinaController
 *
 * Todos os métodos recebem/devolvem DTOs — nunca entidades.
 */
public interface DisciplinaService {

    /** Cria uma disciplina. Valida unicidade (nome+série). */
    DisciplinaResponseDTO criar(DisciplinaRequestDTO dto);

    /** Busca uma disciplina pelo id. Lança 404 se não existir. */
    DisciplinaResponseDTO buscarPorId(Long id);

    /** Lista todas as disciplinas. */
    List<DisciplinaResponseDTO> listar();

    /** Lista as disciplinas de uma série específica. */
    List<DisciplinaResponseDTO> listarPorSerie(Long serieId);

    /** Atualiza uma disciplina existente. */
    DisciplinaResponseDTO atualizar(Long id, DisciplinaRequestDTO dto);

    /** Exclui uma disciplina. */
    void excluir(Long id);
}
