package com.monitoramento.escolar.projeto.instituto.relatorio.dto;

import com.monitoramento.escolar.projeto.instituto.relatorio.model.TipoRelatorio;
import jakarta.validation.constraints.NotNull;

/**
 * DTO de ENTRADA para criar uma Solicitação de Relatório.
 *
 * CAMPOS:
 * - responsavelId -> FK pro responsável que pediu (obrigatório)
 * - alunoId       -> FK pro aluno sobre quem é o relatório (obrigatório)
 * - tipo          -> DESEMPENHO/FREQUENCIA/COMPORTAMENTO/GERAL (obrigatório)
 * - observacao    -> texto livre do responsável (opcional)
 */
public record SolicitacaoRelatorioRequestDTO(

        @NotNull(message = "Responsável é obrigatório")
        Long responsavelId,

        @NotNull(message = "Aluno é obrigatório")
        Long alunoId,

        @NotNull(message = "Tipo é obrigatório")
        TipoRelatorio tipo,

        String observacao // opcional — ex: "quero saber por que vai mal em Matemática"
) {
}
