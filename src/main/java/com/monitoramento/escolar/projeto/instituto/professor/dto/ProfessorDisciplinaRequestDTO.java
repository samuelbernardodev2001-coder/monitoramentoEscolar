package com.monitoramento.escolar.projeto.instituto.professor.dto;

import jakarta.validation.constraints.NotNull;

/**
 * DTO de ENTRADA para criar um vínculo Professor-Disciplina.
 *
 * CAMPOS:
 * - professorId       -> FK pro professor (obrigatório)
 * - turmaDisciplinaId -> FK pro vínculo turma-disciplina (obrigatório)
 *
 * Não precisa de update — vínculo só tem esses dois campos.
 * Pra "trocar professor", exclui o vínculo e cria outro.
 */
public record ProfessorDisciplinaRequestDTO(

        @NotNull(message = "Professor é obrigatório")
        Long professorId,

        @NotNull(message = "Turma-Disciplina é obrigatória")
        Long turmaDisciplinaId
) {
}
