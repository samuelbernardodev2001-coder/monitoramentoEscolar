package com.monitoramento.escolar.projeto.instituto.relatorio.dto;

import com.monitoramento.escolar.projeto.instituto.relatorio.model.StatusRelatorio;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.TipoRelatorio;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO de ENTRADA para criar/atualizar um Relatório.
 *
 * CAMPOS:
 * - titulo       -> nome do relatório (obrigatório)
 * - tipo         -> DESEMPENHO/FREQUENCIA/COMPORTAMENTO/GERAL (obrigatório)
 * - conteudo     -> texto do relatório (obrigatório)
 * - status       -> RASCUNHO/ENVIADO/LIDO (padrão: RASCUNHO)
 * - alunoId      -> FK pro aluno (obrigatório)
 * - professorId  -> FK pro professor que gerou (opcional — null = sistema)
 * - solicitacaoId-> FK pra solicitação que esse relatório atende (opcional)
 */
public record RelatorioRequestDTO(

        @NotBlank(message = "Título é obrigatório")
        String titulo,

        @NotNull(message = "Tipo é obrigatório")
        TipoRelatorio tipo,

        @NotBlank(message = "Conteúdo é obrigatório")
        String conteudo,

        StatusRelatorio status, // opcional — service define padrão RASCUNHO

        @NotNull(message = "Aluno é obrigatório")
        Long alunoId,

        Long professorId,    // opcional — null = gerado pelo sistema
        Long solicitacaoId   // opcional — null = iniciativa do professor
) {
}
