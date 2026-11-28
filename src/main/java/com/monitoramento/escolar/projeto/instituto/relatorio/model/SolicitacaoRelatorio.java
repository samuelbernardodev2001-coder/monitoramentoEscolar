package com.monitoramento.escolar.projeto.instituto.relatorio.model;

import com.monitoramento.escolar.projeto.instituto.aluno.model.Aluno;
import com.monitoramento.escolar.projeto.instituto.responsavel.model.Responsavel;
import jakarta.persistence.*; // Anotações JPA: @Entity, @Table, @Id, @ManyToOne, @JoinColumn, @Enumerated etc.
import lombok.*; // Lombok: @Getter, @Setter, @Builder, construtores — elimina código boilerplate

import java.time.LocalDate; // Tipo Java pra datas (ano-mês-dia, sem hora)

/**
 * Entidade JPA que representa a tabela "solicitacao_relatorio".
 *
 * O que é uma Solicitação de Relatório?
 * É o pedido que o RESPONSÁVEL faz pra escola: "quero um relatório
 * de desempenho do meu filho" ou "preciso do boletim de frequência".
 *
 * FLUXO:
 * 1. Responsável cria a solicitação (status = PENDENTE)
 * 2. Professor/sistema atende -> gera o Relatorio
 * 3. Relatorio.solicitacao aponta pra essa solicitação
 * 4. Solicitação muda pra ATENDIDA
 *
 * RELACIONAMENTOS:
 * - @ManyToOne Responsavel -> quem pediu o relatório
 * - @ManyToOne Aluno       -> sobre qual aluno é o relatório
 *
 * O tipo da solicitação usa o mesmo enum TipoRelatorio do Relatorio
 * (DESEMPENHO, FREQUENCIA, COMPORTAMENTO, GERAL).
 */
@Entity // Marca como entidade JPA persistida (vira tabela no banco)
@Table(name = "solicitacao_relatorio") // Nome da tabela no banco de dados
@Getter // Lombok: gera getId(), getStatus()... automaticamente
@Setter // Lombok: gera setId(), setStatus()... automaticamente
@NoArgsConstructor // Lombok: construtor vazio — OBRIGATÓRIO pro JPA instanciar a entidade
@AllArgsConstructor // Lombok: construtor com todos os campos
@Builder // Lombok: permite SolicitacaoRelatorio.builder().status(...).build() — usado no mapper
public class SolicitacaoRelatorio {

    @Id // Chave primária da tabela solicitacao_relatorio
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID gerado automaticamente pelo banco (AUTO_INCREMENT)
    private Long id; // Identificador único da solicitação

    private LocalDate dataSolicitacao; // Data em que o responsável fez o pedido

    /**
     * Status da solicitação: PENDENTE, EM_ANDAMENTO, ATENDIDA ou CANCELADA.
     *
     * @Enumerated(EnumType.STRING) -> grava o NOME do enum no banco.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatusSolicitacao status;

    /**
     * Tipo de relatório solicitado: DESEMPENHO, FREQUENCIA,
     * COMPORTAMENTO ou GERAL.
     *
     * @Enumerated(EnumType.STRING) -> grava o NOME do enum no banco.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private TipoRelatorio tipo;

    /**
     * Observação livre do responsável.
     * Ex: "Quero saber por que meu filho está indo mal em Matemática".
     * TEXT no banco -> sem limite prático de tamanho. Opcional.
     */
    @Column(columnDefinition = "TEXT")
    private String observacao;

    /**
     * Relacionamento MUITOS-PARA-UM: um responsável pode fazer várias
     * solicitações (uma por tipo de relatório, por período, etc.).
     *
     * fetch = FetchType.LAZY -> o Responsavel só é carregado quando acessado.
     * @JoinColumn(name = "responsavel_id") -> coluna FK.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsavel_id", nullable = false) // FK obrigatória
    private Responsavel responsavel;

    /**
     * Relacionamento MUITOS-PARA-UM: um aluno pode ter várias
     * solicitações de relatório (uma por tipo/período).
     *
     * fetch = FetchType.LAZY -> o Aluno só é carregado quando acessado.
     * @JoinColumn(name = "aluno_id") -> coluna FK.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aluno_id", nullable = false) // FK obrigatória
    private Aluno aluno;
}
