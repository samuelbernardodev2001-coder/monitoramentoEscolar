package com.monitoramento.escolar.projeto.instituto.avaliacao.dto;

import com.monitoramento.escolar.projeto.instituto.avaliacao.model.TipoAvaliacao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de ENTRADA para criar/atualizar uma Avaliação.
 *
 * CAMPOS:
 * - titulo            -> nome da avaliação (obrigatório)
 * - tipo              -> PROVA/TRABALHO/SIMULADO/PARTICIPACAO/OUTRO (obrigatório)
 * - data              -> data da aplicação (opcional)
 * - peso              -> peso no cálculo da média (opcional, ex: 2.0)
 * - turmaDisciplinaId -> FK pro vínculo turma-disciplina (obrigatório)
 */
public record AvaliacaoRequestDTO(

        @NotBlank(message = "Título da avaliação é obrigatório")
        String titulo,

        @NotNull(message = "Tipo é obrigatório")
        TipoAvaliacao tipo,

        LocalDate data,
        BigDecimal peso,

        @NotNull(message = "Turma-Disciplina é obrigatória")
        Long turmaDisciplinaId
) {
}
