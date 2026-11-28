package com.monitoramento.escolar.projeto.instituto.ocorrencia.dto;

import com.monitoramento.escolar.projeto.instituto.ocorrencia.model.TipoOcorrencia;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * DTO de ENTRADA para criar/atualizar uma Ocorrência.
 *
 * CAMPOS:
 * - matriculaId -> FK pra matrícula do aluno (obrigatório)
 * - professorId  -> FK pro professor que registrou (obrigatório)
 * - data         -> data do fato (obrigatório)
 * - tipo         -> ELOGIO/OBSERVACAO/ATENCAO/GRAVE (obrigatório)
 * - descricao    -> texto livre do que aconteceu (obrigatório)
 */
public record OcorrenciaRequestDTO(

        @NotNull(message = "Matrícula é obrigatória")
        Long matriculaId,

        @NotNull(message = "Professor é obrigatório")
        Long professorId,

        @NotNull(message = "Data é obrigatória")
        LocalDate data,

        @NotNull(message = "Tipo é obrigatório")
        TipoOcorrencia tipo,

        @NotBlank(message = "Descrição é obrigatória")
        String descricao
) {
}
