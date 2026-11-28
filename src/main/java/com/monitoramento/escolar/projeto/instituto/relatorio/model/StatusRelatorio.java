package com.monitoramento.escolar.projeto.instituto.relatorio.model;

/**
 * Enum que representa o status de um relatório.
 *
 * POR QUE ENUM?
 * - Status é um conjunto fixo de valores — não precisa de tabela.
 * - @Enumerated(EnumType.STRING) grava o nome ("ENVIADO") no banco.
 *
 * VALORES (ciclo de vida do relatório):
 * - RASCUNHO -> professor está escrevendo, ainda não foi pro responsável
 * - ENVIADO  -> relatório foi enviado ao responsável
 * - LIDO     -> responsável já visualizou o relatório
 */
public enum StatusRelatorio {
    RASCUNHO,
    ENVIADO,
    LIDO
}
