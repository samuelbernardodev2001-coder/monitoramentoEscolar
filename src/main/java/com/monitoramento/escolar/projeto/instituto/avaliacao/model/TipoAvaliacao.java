package com.monitoramento.escolar.projeto.instituto.avaliacao.model;

/**
 * Enum que representa o tipo de uma avaliação.
 *
 * POR QUE ENUM?
 * - Tipo é um conjunto fixo de valores — não precisa de tabela.
 * - @Enumerated(EnumType.STRING) grava o nome ("PROVA") no banco,
 *   legível e seguro contra reordenação.
 *
 * VALORES:
 * - PROVA       -> prova/exame tradicional
 * - TRABALHO    -> trabalho, pesquisa, projeto
 * - SIMULADO    -> simulado, teste de diagnóstico
 * - PARTICIPACAO-> nota por participação/empenho
 * - OUTRO       -> qualquer outro tipo não listado
 */
public enum TipoAvaliacao {
    PROVA,
    TRABALHO,
    SIMULADO,
    PARTICIPACAO,
    OUTRO
}
