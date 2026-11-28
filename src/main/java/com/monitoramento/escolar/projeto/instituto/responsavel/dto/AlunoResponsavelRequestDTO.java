package com.monitoramento.escolar.projeto.instituto.responsavel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO de ENTRADA para criar um vínculo Aluno-Responsável.
 *
 * CAMPOS:
 * - alunoId      -> FK pro aluno (obrigatório)
 * - responsavelId-> FK pro responsável (obrigatório)
 * - parentesco   -> "Mãe", "Pai", "Responsável legal"... (obrigatório)
 */
public record AlunoResponsavelRequestDTO(

        @NotNull(message = "Aluno é obrigatório")
        Long alunoId,

        @NotNull(message = "Responsável é obrigatório")
        Long responsavelId,

        @NotBlank(message = "Parentesco é obrigatório")
        String parentesco
) {
}
