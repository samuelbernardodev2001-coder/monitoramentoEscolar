package com.monitoramento.escolar.projeto.instituto.matricula.dto;

import com.monitoramento.escolar.projeto.instituto.matricula.model.StatusMatricula;
import jakarta.validation.constraints.NotNull;

/**
 * DTO de ENTRADA para criar/atualizar uma Matrícula.
 *
 * POR QUE SÓ alunoId + turmaId + status?
 * - O anoLetivo é derivado da turma (turma.getAnoLetivo()) —
 *   não faz sentido o cliente mandar, poderia ser inconsistente.
 * - O service resolve as entidades no banco.
 *
 * CAMPOS:
 * - alunoId -> FK pro aluno (obrigatório)
 * - turmaId -> FK pra turma (obrigatório)
 * - status  -> status inicial da matrícula (padrão: ATIVO)
 */
public record MatriculaRequestDTO(

        @NotNull(message = "Aluno é obrigatório")
        Long alunoId,

        @NotNull(message = "Turma é obrigatória")
        Long turmaId,

        @NotNull(message = "Status é obrigatório")
        StatusMatricula status
) {
}
