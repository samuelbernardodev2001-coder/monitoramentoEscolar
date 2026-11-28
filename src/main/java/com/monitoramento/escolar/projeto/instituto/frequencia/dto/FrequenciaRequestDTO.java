package com.monitoramento.escolar.projeto.instituto.frequencia.dto;

import com.monitoramento.escolar.projeto.instituto.frequencia.model.StatusFrequencia;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * DTO de ENTRADA para criar/atualizar uma Frequência.
 *
 * CAMPOS:
 * - matriculaId -> FK pra matrícula (obrigatório)
 * - data        -> data do registro (obrigatório)
 * - status      -> PRESENTE / FALTA / FALTA_JUSTIFICADA (obrigatório)
 */
public record FrequenciaRequestDTO(

        @NotNull(message = "Matrícula é obrigatória")
        Long matriculaId,

        @NotNull(message = "Data é obrigatória")
        LocalDate data,

        @NotNull(message = "Status é obrigatório")
        StatusFrequencia status
) {
}
