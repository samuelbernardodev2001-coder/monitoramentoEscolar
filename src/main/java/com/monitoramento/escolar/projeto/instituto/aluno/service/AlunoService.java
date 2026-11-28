package com.monitoramento.escolar.projeto.instituto.aluno.service;

import com.monitoramento.escolar.projeto.instituto.aluno.dto.AlunoRequestDTO;
import com.monitoramento.escolar.projeto.instituto.aluno.dto.AlunoResponseDTO;

import java.util.List;

/**
 * Interface do service de Aluno — o "contrato" das operações.
 *
 * QUEM IMPLEMENTA? -> AlunoServiceImpl
 * QUEM USA?        -> AlunoController
 *
 * Todos os métodos recebem/devolvem DTOs — nunca entidades.
 */
public interface AlunoService {

    /** Cria um aluno. Valida CPF duplicado (se informado). */
    AlunoResponseDTO criar(AlunoRequestDTO dto);

    /** Busca um aluno pelo id. Lança 404 se não existir. */
    AlunoResponseDTO buscarPorId(Long id);

    /** Lista todos os alunos. */
    List<AlunoResponseDTO> listar();

    /** Atualiza um aluno existente. */
    AlunoResponseDTO atualizar(Long id, AlunoRequestDTO dto);

    /** Exclui um aluno. */
    void excluir(Long id);
}
