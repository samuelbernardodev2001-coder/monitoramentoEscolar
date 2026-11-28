package com.monitoramento.escolar.projeto.instituto.matricula.model;

/**
 * Enum que representa o status de uma matrícula.
 *
 * POR QUE ENUM?
 * - Status é um conjunto fixo de valores — não precisa de tabela.
 * - @Enumerated(EnumType.STRING) grava o nome ("ATIVO") no banco,
 *   legível e seguro contra reordenação.
 *
 * VALORES:
 * - ATIVO       -> aluno está frequentando a turma
 * - TRANSFERIDO -> aluno foi transferido pra outra escola/turma
 * - CANCELADO   -> matrícula foi cancelada (desistência, etc.)
 * - CONCLUIDO   -> aluno concluiu o ano letivo naquela turma
 */
public enum StatusMatricula {
    ATIVO,
    TRANSFERIDO,
    CANCELADO,
    CONCLUIDO
}
