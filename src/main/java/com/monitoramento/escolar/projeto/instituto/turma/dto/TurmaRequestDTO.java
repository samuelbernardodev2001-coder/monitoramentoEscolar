package com.monitoramento.escolar.projeto.instituto.turma.dto;

import com.monitoramento.escolar.projeto.instituto.estrutura.turno.Turno;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO de ENTRADA para criar/atualizar uma Turma.
 *
 * POR QUE IDs E NÃO ENTIDADES?
 * - O cliente HTTP só conhece IDs (serieId, anoLetivoId).
 * - O service busca as entidades Serie e AnoLetivo no banco
 *   e monta a Turma com os vínculos corretos.
 *
 * CAMPOS:
 * - nome         -> nome da turma ("1º Ano Manhã A")
 * - turno        -> enum Turno (MANHA/TARDE/NOITE)
 * - serieId      -> FK pra serie
 * - anoLetivoId  -> FK pra ano_letivo
 */
public record TurmaRequestDTO(

        @NotBlank(message = "Nome da turma é obrigatório")
        String nome,

        @NotNull(message = "Turno é obrigatório")
        Turno turno,

        @NotNull(message = "Série é obrigatória")
        Long serieId,

        @NotNull(message = "Ano letivo é obrigatório")
        Long anoLetivoId
) {
}
