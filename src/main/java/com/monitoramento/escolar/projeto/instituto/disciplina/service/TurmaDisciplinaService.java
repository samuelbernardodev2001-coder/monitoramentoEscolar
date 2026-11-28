package com.monitoramento.escolar.projeto.instituto.disciplina.service;

import com.monitoramento.escolar.projeto.instituto.disciplina.dto.TurmaDisciplinaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.disciplina.dto.TurmaDisciplinaResponseDTO;

import java.util.List;

/**
 * Interface do service de TurmaDisciplina — o "contrato" das operações.
 *
 * QUEM IMPLEMENTA? -> TurmaDisciplinaServiceImpl
 * QUEM USA?        -> TurmaDisciplinaController
 *
 * Vínculo N:N não tem "update" — pra mudar, exclui e cria de novo.
 */
public interface TurmaDisciplinaService {

    /** Vincula uma disciplina a uma turma. Valida duplicata. */
    TurmaDisciplinaResponseDTO criar(TurmaDisciplinaRequestDTO dto);

    /** Lista as disciplinas de uma turma. */
    List<TurmaDisciplinaResponseDTO> listarPorTurma(Long turmaId);

    /** Lista as turmas que têm uma disciplina. */
    List<TurmaDisciplinaResponseDTO> listarPorDisciplina(Long disciplinaId);

    /** Remove um vínculo turma-disciplina. */
    void excluir(Long id);
}
