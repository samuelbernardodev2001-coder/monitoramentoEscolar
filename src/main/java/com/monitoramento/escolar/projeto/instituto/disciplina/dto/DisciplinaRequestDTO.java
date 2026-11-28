package com.monitoramento.escolar.projeto.instituto.disciplina.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO de ENTRADA para criar/atualizar uma Disciplina.
 *
 * POR QUE serieId E NÃO A ENTIDADE Serie?
 * - O cliente HTTP só conhece IDs.
 * - O service busca a Serie no banco e monta a Disciplina.
 *
 * CAMPOS:
 * - nome      -> nome da disciplina ("Matemática", "Física"...)
 * - descricao -> opcional, sem validação
 * - serieId   -> FK pra serie (obrigatório)
 */
public record DisciplinaRequestDTO(

        @NotBlank(message = "Nome da disciplina é obrigatório")
        String nome,

        String descricao, // opcional

        @NotNull(message = "Série é obrigatória")
        Long serieId
) {
}
