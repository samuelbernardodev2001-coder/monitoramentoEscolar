package com.monitoramento.escolar.projeto.instituto.disciplina.dto;

import jakarta.validation.constraints.NotNull;

/**
 * DTO de ENTRADA para criar um vínculo Turma-Disciplina.
 *
 * CAMPOS:
 * - turmaId      -> FK pra turma (obrigatório)
 * - disciplinaId -> FK pra disciplina (obrigatório)
 *
 * Não precisa de RequestDTO de update completo — o vínculo só tem
 * esses dois campos. "Atualizar" = excluir e criar de novo.
 */
public record TurmaDisciplinaRequestDTO(

        @NotNull(message = "Turma é obrigatória")
        Long turmaId,

        @NotNull(message = "Disciplina é obrigatória")
        Long disciplinaId
) {
}
