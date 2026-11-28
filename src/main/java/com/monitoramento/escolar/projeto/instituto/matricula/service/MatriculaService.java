package com.monitoramento.escolar.projeto.instituto.matricula.service;

import com.monitoramento.escolar.projeto.instituto.matricula.dto.MatriculaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.matricula.dto.MatriculaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.matricula.model.StatusMatricula;

import java.util.List;

/**
 * Interface do service de Matricula — o "contrato" das operações.
 *
 * QUEM IMPLEMENTA? -> MatriculaServiceImpl
 * QUEM USA?        -> MatriculaController
 *
 * Todos os métodos recebem/devolvem DTOs — nunca entidades.
 */
public interface MatriculaService {

    /** Cria uma matrícula. Valida duplicata (aluno+turma+status). */
    MatriculaResponseDTO criar(MatriculaRequestDTO dto);

    /** Busca uma matrícula pelo id. Lança 404 se não existir. */
    MatriculaResponseDTO buscarPorId(Long id);

    /** Lista todas as matrículas. */
    List<MatriculaResponseDTO> listar();

    /** Lista as matrículas de um aluno. */
    List<MatriculaResponseDTO> listarPorAluno(Long alunoId);

    /** Lista as matrículas de uma turma. */
    List<MatriculaResponseDTO> listarPorTurma(Long turmaId);

    /** Lista as matrículas ATIVAS de uma turma. */
    List<MatriculaResponseDTO> listarAtivasPorTurma(Long turmaId);

    /** Lista as matrículas de um ano letivo. */
    List<MatriculaResponseDTO> listarPorAnoLetivo(Long anoLetivoId);

    /** Atualiza uma matrícula existente. */
    MatriculaResponseDTO atualizar(Long id, MatriculaRequestDTO dto);

    /** Exclui uma matrícula. */
    void excluir(Long id);
}
