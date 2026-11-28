package com.monitoramento.escolar.projeto.instituto.avaliacao.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * DTO de ENTRADA para criar/atualizar uma Nota.
 *
 * CAMPOS:
 * - matriculaId -> FK pra matrícula do aluno (obrigatório)
 * - avaliacaoId -> FK pra avaliação (obrigatório)
 * - valor       -> nota de 0 a 10 (obrigatório)
 *
 * @DecimalMin/@DecimalMax validam a faixa da nota já no DTO.
 */
public record NotaRequestDTO(

        @NotNull(message = "Matrícula é obrigatória")
        Long matriculaId,

        @NotNull(message = "Avaliação é obrigatória")
        Long avaliacaoId,

        @NotNull(message = "Valor da nota é obrigatório")
        @DecimalMin(value = "0.0", message = "Nota mínima é 0")
        @DecimalMax(value = "10.0", message = "Nota máxima é 10")
        BigDecimal valor
) {
}
