package com.monitoramento.escolar.projeto.instituto.frequencia.model;

/**
 * Enum que representa o status de frequência de um aluno num dia.
 *
 * POR QUE ENUM?
 * - Status é um conjunto fixo de valores — não precisa de tabela.
 * - @Enumerated(EnumType.STRING) grava o nome ("PRESENTE") no banco,
 *   legível e seguro contra reordenação.
 *
 * VALORES:
 * - PRESENTE          -> aluno compareceu às aulas
 * - FALTA             -> aluno faltou sem justificativa
 * - FALTA_JUSTIFICADA -> aluno faltou mas com justificativa (atestado, etc.)
 *
 * NOTA: falta justificada geralmente NÃO conta como falta no cálculo
 * de frequência — isso é regra de negócio do relatório, não do cadastro.
 */
public enum StatusFrequencia {
    PRESENTE,
    FALTA,
    FALTA_JUSTIFICADA
}
