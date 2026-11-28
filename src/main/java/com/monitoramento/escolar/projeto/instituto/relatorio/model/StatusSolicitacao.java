package com.monitoramento.escolar.projeto.instituto.relatorio.model;

/**
 * Enum que representa o status de uma solicitação de relatório.
 *
 * POR QUE ENUM?
 * - Status é um conjunto fixo de valores — não precisa de tabela.
 * - @Enumerated(EnumType.STRING) grava o nome ("PENDENTE") no banco.
 *
 * VALORES (ciclo de vida da solicitação):
 * - PENDENTE     -> responsável pediu, ainda não foi atendida
 * - EM_ANDAMENTO -> professor/sistema está preparando o relatório
 * - ATENDIDA     -> relatório foi gerado e enviado
 * - CANCELADA    -> solicitação foi cancelada (pelo responsável ou escola)
 */
public enum StatusSolicitacao {
    PENDENTE,
    EM_ANDAMENTO,
    ATENDIDA,
    CANCELADA
}
