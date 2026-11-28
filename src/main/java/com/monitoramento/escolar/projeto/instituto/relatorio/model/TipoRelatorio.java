package com.monitoramento.escolar.projeto.instituto.relatorio.model;

/**
 * Enum que representa o tipo/assunto de um relatório.
 *
 * POR QUE ENUM?
 * - Tipo é um conjunto fixo de valores — não precisa de tabela.
 * - @Enumerated(EnumType.STRING) grava o nome ("DESEMPENHO") no banco.
 *
 * VALORES:
 * - DESEMPENHO   -> notas, médias, evolução por disciplina
 * - FREQUENCIA   -> presenças, faltas, percentual de frequência
 * - COMPORTAMENTO-> ocorrências disciplinares (elogios, advertências)
 * - GERAL        -> visão completa do aluno (tudo junto)
 */
public enum TipoRelatorio {
    DESEMPENHO,
    FREQUENCIA,
    COMPORTAMENTO,
    GERAL
}
