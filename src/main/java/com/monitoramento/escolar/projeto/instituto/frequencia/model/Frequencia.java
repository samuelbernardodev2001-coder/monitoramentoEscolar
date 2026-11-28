package com.monitoramento.escolar.projeto.instituto.frequencia.model;

import com.monitoramento.escolar.projeto.instituto.matricula.model.Matricula;
import jakarta.persistence.*; // Anotações JPA: @Entity, @Table, @Id, @ManyToOne, @JoinColumn, @Enumerated etc.
import lombok.*; // Lombok: @Getter, @Setter, @Builder, construtores — elimina código boilerplate

import java.time.LocalDate; // Tipo Java pra datas (ano-mês-dia, sem hora)

/**
 * Entidade JPA que representa a tabela "frequencia" no banco de dados.
 *
 * O que é uma Frequência?
 * É o registro de presença/falta de UM aluno em UM dia letivo.
 *
 * Exemplo: "João estava presente em 27/11/2026" ou
 *          "Maria faltou (sem justificativa) em 27/11/2026".
 *
 * RELACIONAMENTO:
 * - @ManyToOne Matricula -> a frequência pertence a UMA matrícula.
 *   Como a matrícula já liga aluno+turma+anoLetivo, não precisamos
 *   repetir essas FKs aqui — acessamos via matricula.getAluno() etc.
 *
 * REGRA DE NEGÓCIO (validada no FrequenciaService, não aqui):
 * - Não pode existir dois registros pro mesmo aluno no mesmo dia
 *   (matricula + data é único).
 */
@Entity // Marca como entidade JPA persistida (vira tabela no banco)
@Table(name = "frequencia") // Nome da tabela no banco de dados
@Getter // Lombok: gera getId(), getData()... automaticamente
@Setter // Lombok: gera setId(), setData()... automaticamente
@NoArgsConstructor // Lombok: construtor vazio — OBRIGATÓRIO pro JPA instanciar a entidade
@AllArgsConstructor // Lombok: construtor com todos os campos
@Builder // Lombok: permite Frequencia.builder().data(...).build() — usado no mapper
public class Frequencia {

    @Id // Chave primária da tabela frequencia
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID gerado automaticamente pelo banco (AUTO_INCREMENT)
    private Long id; // Identificador único do registro de frequência

    @Column(nullable = false) // coluna NOT NULL — toda frequência tem data
    private LocalDate data; // Data do registro. Ex: 2026-11-27

    /**
     * Status da frequência: PRESENTE, FALTA ou FALTA_JUSTIFICADA.
     *
     * @Enumerated(EnumType.STRING) -> grava o NOME do enum no banco
     *   ("PRESENTE") em vez de um número. Legível e seguro.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusFrequencia status;

    /**
     * Relacionamento MUITOS-PARA-UM: várias Frequências podem pertencer
     * à mesma Matrícula (uma por dia letivo).
     *
     * fetch = FetchType.LAZY -> a Matricula só é carregada quando acessada.
     * @JoinColumn(name = "matricula_id") -> coluna FK na tabela frequencia.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "matricula_id", nullable = false) // FK obrigatória
    private Matricula matricula;
}
