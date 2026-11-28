package com.monitoramento.escolar.projeto.instituto.avaliacao.model;

import com.monitoramento.escolar.projeto.instituto.matricula.model.Matricula;
import jakarta.persistence.*; // Anotações JPA: @Entity, @Table, @Id, @ManyToOne, @JoinColumn etc.
import lombok.*; // Lombok: @Getter, @Setter, @Builder, construtores — elimina código boilerplate

import java.math.BigDecimal; // Tipo pra valores decimais (a nota)

/**
 * Entidade JPA que representa a tabela "nota" no banco de dados.
 *
 * O que é uma Nota?
 * É o valor que UM aluno tirou em UMA avaliação.
 *
 * Exemplo: "João tirou 8.5 na Prova de Matemática do 1º Bimestre".
 *
 * RELACIONAMENTOS:
 * - @ManyToOne Matricula  -> a nota pertence a UMA matrícula (o aluno)
 * - @ManyToOne Avaliacao  -> a nota pertence a UMA avaliação
 *
 * A disciplina da nota vem INDIRETAMENTE: nota -> avaliacao -> turmaDisciplina -> disciplina.
 * Não precisamos repetir a FK de disciplina aqui.
 *
 * REGRA DE NEGÓCIO (validada no service, não aqui):
 * - Não pode existir duas notas do mesmo aluno na mesma avaliação.
 * - O valor deve estar entre 0 e 10 (validado no DTO/service).
 */
@Entity // Marca como entidade JPA persistida (vira tabela no banco)
@Table(name = "nota") // Nome da tabela no banco de dados
@Getter // Lombok: gera getId(), getValor()... automaticamente
@Setter // Lombok: gera setId(), setValor()... automaticamente
@NoArgsConstructor // Lombok: construtor vazio — OBRIGATÓRIO pro JPA instanciar a entidade
@AllArgsConstructor // Lombok: construtor com todos os campos
@Builder // Lombok: permite Nota.builder().valor(...).build() — usado no mapper
public class Nota {

    @Id // Chave primária da tabela nota
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID gerado automaticamente pelo banco (AUTO_INCREMENT)
    private Long id; // Identificador único da nota

    /**
     * Valor da nota. Ex: 8.5, 10.0, 0.0.
     *
     * @Column(precision = 4, scale = 1) -> até 3 dígitos + 1 decimal (99.9).
     * BigDecimal -> evita erro de ponto flutuante.
     */
    @Column(nullable = false, precision = 4, scale = 1)
    private BigDecimal valor;

    /**
     * Relacionamento MUITOS-PARA-UM: várias Notas podem pertencer à mesma Matrícula
     * (uma por avaliação que o aluno fez).
     *
     * fetch = FetchType.LAZY -> a Matricula só é carregada quando acessada.
     * @JoinColumn(name = "matricula_id") -> coluna FK na tabela nota.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "matricula_id", nullable = false) // FK obrigatória
    private Matricula matricula;

    /**
     * Relacionamento MUITOS-PARA-UM: várias Notas podem pertencer à mesma Avaliação
     * (uma por aluno que fez a prova).
     *
     * fetch = FetchType.LAZY -> a Avaliacao só é carregada quando acessada.
     * @JoinColumn(name = "avaliacao_id") -> coluna FK na tabela nota.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "avaliacao_id", nullable = false) // FK obrigatória
    private Avaliacao avaliacao;
}
