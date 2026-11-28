package com.monitoramento.escolar.projeto.instituto.professor.service;

import com.monitoramento.escolar.projeto.instituto.professor.dto.ProfessorRequestDTO;
import com.monitoramento.escolar.projeto.instituto.professor.dto.ProfessorResponseDTO;

import java.util.List;

/**
 * Interface do service de Professor — o "contrato" das operações.
 *
 * QUEM IMPLEMENTA? -> ProfessorServiceImpl
 * QUEM USA?        -> ProfessorController
 *
 * Todos os métodos recebem/devolvem DTOs — nunca entidades.
 */
public interface ProfessorService {

    /** Cria um professor. Valida CPF duplicado. */
    ProfessorResponseDTO criar(ProfessorRequestDTO dto);

    /** Busca um professor pelo id. Lança 404 se não existir. */
    ProfessorResponseDTO buscarPorId(Long id);

    /** Lista todos os professores. */
    List<ProfessorResponseDTO> listar();

    /** Atualiza um professor existente. */
    ProfessorResponseDTO atualizar(Long id, ProfessorRequestDTO dto);

    /** Exclui um professor. */
    void excluir(Long id);
}
