package com.monitoramento.escolar.projeto.instituto.responsavel.service;

import com.monitoramento.escolar.projeto.instituto.responsavel.dto.AlunoResponsavelRequestDTO;
import com.monitoramento.escolar.projeto.instituto.responsavel.dto.AlunoResponsavelResponseDTO;

import java.util.List;

/**
 * Interface do service de AlunoResponsavel — o "contrato" das operações.
 *
 * QUEM IMPLEMENTA? -> AlunoResponsavelServiceImpl
 * QUEM USA?        -> AlunoResponsavelController
 *
 * Gerencia o vínculo N:N entre Aluno e Responsavel.
 */
public interface AlunoResponsavelService {

    /** Vincula um responsável a um aluno. Valida duplicata. */
    AlunoResponsavelResponseDTO criar(AlunoResponsavelRequestDTO dto);

    /** Lista os responsáveis de um aluno. */
    List<AlunoResponsavelResponseDTO> listarPorAluno(Long alunoId);

    /** Lista os alunos de um responsável. */
    List<AlunoResponsavelResponseDTO> listarPorResponsavel(Long responsavelId);

    /** Remove um vínculo aluno-responsável. */
    void excluir(Long id);
}
