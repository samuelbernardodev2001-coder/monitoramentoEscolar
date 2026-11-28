package com.monitoramento.escolar.projeto.instituto.matricula.model;

import com.monitoramento.escolar.projeto.instituto.aluno.model.Aluno;
import com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.model.AnoLetivo;
import com.monitoramento.escolar.projeto.instituto.turma.model.Turma;
import jakarta.persistence.*; // Anotações JPA: @Entity, @Table, @Id, @ManyToOne, @JoinColumn, @Enumerated etc.
import lombok.*; // Lombok: @Getter, @Setter, @Builder, construtores — elimina código boilerplate

import java.time.LocalDate; // Tipo Java pra datas (ano-mês-dia, sem hora)

/**
 * Entidade JPA que representa a tabela "matricula" no banco de dados.
 *
 * O que é uma Matrícula?
 * É o registro que conecta TRÊS coisas:
 *   - um Aluno
 *   - uma Turma
 *   - um Ano Letivo
 *
 * Exemplo: "João Silva está na turma 1º Ano Manhã A no ano letivo 2026".
 *
 * POR QUE GUARDAR anoLetivo SE a Turma JÁ TEM UM?
 * - Redundância proposital: facilita consultas como
 *   "todas as matrículas de 2026" sem precisar de JOIN na turma.
 * - O service copia turma.getAnoLetivo() automaticamente.
 *
 * RELACIONAMENTOS:
 * - @ManyToOne Aluno     -> a matrícula pertence a UM aluno
 * - @ManyToOne Turma     -> a matrícula pertence a UMA turma
 * - @ManyToOne AnoLetivo -> a matrícula pertence a UM ano letivo
 *
 * REGRA DE NEGÓCIO (validada no MatriculaService, não aqui):
 * - Não pode existir duas matrículas ATIVAS do mesmo aluno na mesma turma.
 */
@Entity // Marca como entidade JPA persistida (vira tabela no banco)
@Table(name = "matricula") // Nome da tabela no banco de dados
@Getter // Lombok: gera getId(), getStatus()... automaticamente
@Setter // Lombok: gera setId(), setStatus()... automaticamente
@NoArgsConstructor // Lombok: construtor vazio — OBRIGATÓRIO pro JPA instanciar a entidade
@AllArgsConstructor // Lombok: construtor com todos os campos
@Builder // Lombok: permite Matricula.builder().status(...).build() — usado no mapper
public class Matricula {

    @Id // Chave primária da tabela matricula
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID gerado automaticamente pelo banco (AUTO_INCREMENT)
    private Long id; // Identificador único da matrícula

    private LocalDate dataMatricula; // Data em que o aluno foi matriculado (ex: 2026-02-01)

    /**
     * Status da matrícula: ATIVO, TRANSFERIDO, CANCELADO ou CONCLUIDO.
     *
     * @Enumerated(EnumType.STRING) -> grava o NOME do enum no banco
     *   ("ATIVO") em vez de um número. Legível e seguro.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatusMatricula status;

    /**
     * Relacionamento MUITOS-PARA-UM: várias Matrículas podem pertencer ao mesmo Aluno
     * (um por ano letivo — ex: 2025 no 1º ano, 2026 no 2º ano).
     *
     * fetch = FetchType.LAZY -> o Aluno só é carregado quando acessado.
     * @JoinColumn(name = "aluno_id") -> coluna FK na tabela matricula.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aluno_id", nullable = false) // FK obrigatória
    private Aluno aluno;

    /**
     * Relacionamento MUITOS-PARA-UM: várias Matrículas podem pertencer à mesma Turma
     * (uma por aluno).
     *
     * fetch = FetchType.LAZY -> a Turma só é carregada quando acessada.
     * @JoinColumn(name = "turma_id") -> coluna FK na tabela matricula.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "turma_id", nullable = false) // FK obrigatória
    private Turma turma;

    /**
     * Relacionamento MUITOS-PARA-UM: várias Matrículas podem pertencer ao mesmo AnoLetivo.
     *
     * Este campo é redundante (a turma já tem anoLetivo), mas facilita
     * consultas diretas por ano sem JOIN.
     *
     * fetch = FetchType.LAZY -> o AnoLetivo só é carregado quando acessado.
     * @JoinColumn(name = "ano_letivo_id") -> coluna FK na tabela matricula.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ano_letivo_id", nullable = false) // FK obrigatória
    private AnoLetivo anoLetivo;
}
