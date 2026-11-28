package com.monitoramento.escolar.projeto.instituto.ocorrencia.model;

/**
 * Enum que representa o tipo/gravidade de uma ocorrência disciplinar.
 *
 * POR QUE ENUM?
 * - Tipo é um conjunto fixo de valores — não precisa de tabela.
 * - @Enumerated(EnumType.STRING) grava o nome ("ATENCAO") no banco,
 *   legível e seguro contra reordenação.
 *
 * VALORES (do positivo pro negativo):
 * - ELOGIO      -> comportamento exemplar, participação, ajuda aos colegas
 * - OBSERVACAO  -> ponto de atenção leve, sem gravidade
 * - ATENCAO     -> comportamento inadequado que precisa ser observado
 * - GRAVE       -> falta grave, agressão, situação que exige ação imediata
 */
public enum TipoOcorrencia {
    ELOGIO,
    OBSERVACAO,
    ATENCAO,
    GRAVE
}
