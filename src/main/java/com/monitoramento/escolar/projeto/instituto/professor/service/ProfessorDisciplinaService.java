package com.monitoramento.escolar.projeto.instituto.professor.service;

import com.monitoramento.escolar.projeto.instituto.professor.dto.ProfessorDisciplinaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.professor.dto.ProfessorDisciplinaResponseDTO;

import java.util.List;

/**
 * Interface do service de ProfessorDisciplina — o "contrato" das operações.
 *
 * QUEM IMPLEMENTA? -> ProfessorDisciplinaServiceImpl
 * QUEM USA?        -> ProfessorDisciplinaController
 *
 * Vínculo N:N não tem "update" — pra mudar, exclui e cria de novo.
 */
public interface ProfessorDisciplinaService {

    /** Vincula um professor a uma disciplina de turma. Valida duplicata. */
    ProfessorDisciplinaResponseDTO criar(ProfessorDisciplinaRequestDTO dto);

    /** Lista as disciplinas/turmas que um professor leciona. */
    List<ProfessorDisciplinaResponseDTO> listarPorProfessor(Long professorId);

    /** Lista os professores de um vínculo turma-disciplina. */
    List<ProfessorDisciplinaResponseDTO> listarPorTurmaDisciplina(Long turmaDisciplinaId);

    /** Remove um vínculo professor-disciplina. */
    void excluir(Long id);
}
