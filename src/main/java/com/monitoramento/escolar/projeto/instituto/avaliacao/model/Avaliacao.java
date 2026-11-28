package com.monitoramento.escolar.projeto.instituto.avaliacao.model;

import com.monitoramento.escolar.projeto.instituto.disciplina.model.TurmaDisciplina;
import jakarta.persistence.*; // Anotações JPA: @Entity, @Table, @Id, @ManyToOne, @JoinColumn, @Enumerated etc.
import lombok.*; // Lombok: @Getter, @Setter, @Builder, construtores — elimina código boilerplate

import java.math.BigDecimal; // Tipo pra valores decimais (peso da avaliação)
import java.time.LocalDate;  // Tipo Java pra datas (ano-mês-dia, sem hora)

/**
 * Entidade JPA que representa a tabela "avaliacao" no banco de dados.
 *
 * O que é uma Avaliação?
 * É uma prova, trabalho ou atividade aplicada por um professor
 * a uma disciplina dentro de uma turma.
 *
 * Exemplo: "Prova de Matemática - 1º Bimestre" aplicada na disciplina
 * Matemática da turma "1º Ano Manhã A".
 *
 * RELACIONAMENTO:
 * - @ManyToOne TurmaDisciplina -> a avaliação pertence a UM vínculo
 *   turma-disciplina. Isso garante que a disciplina realmente faz
 *   parte daquela turma (não dá pra criar avaliação de Física numa
 *   turma que não tem Física).
 *
 * POR QUE NÃO LIGAR DIRETO EM Turma + Disciplina?
 * - TurmaDisciplina já é o par validado (turma, disciplina).
 * - Ligar nela evita duplicar a regra e garante consistência.
 *
 * REGRA DE NEGÓCIO (validada no service, não aqui):
 * - Não pode existir duas avaliações com mesmo título+tipo+data
 *   no mesmo vínculo turma-disciplina.
 */
@Entity // Marca como entidade JPA persistida (vira tabela no banco)
@Table(name = "avaliacao") // Nome da tabela no banco de dados
@Getter // Lombok: gera getId(), getTitulo()... automaticamente
@Setter // Lombok: gera setId(), setTitulo()... automaticamente
@NoArgsConstructor // Lombok: construtor vazio — OBRIGATÓRIO pro JPA instanciar a entidade
@AllArgsConstructor // Lombok: construtor com todos os campos
@Builder // Lombok: permite Avaliacao.builder().titulo(...).build() — usado no mapper
public class Avaliacao {

    @Id // Chave primária da tabela avaliacao
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID gerado automaticamente pelo banco (AUTO_INCREMENT)
    private Long id; // Identificador único da avaliação

    @Column(nullable = false, length = 150) // coluna NOT NULL, varchar(150)
    private String titulo; // Título da avaliação. Ex: "Prova de Matemática - 1º Bim"

    /**
     * Tipo da avaliação: PROVA, TRABALHO, SIMULADO, PARTICIPACAO ou OUTRO.
     *
     * @Enumerated(EnumType.STRING) -> grava o NOME do enum no banco.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private TipoAvaliacao tipo;

    private LocalDate data; // Data em que a avaliação foi aplicada

    /**
     * Peso da avaliação no cálculo da média.
     * Ex: prova vale 2,0; participação vale 0,5.
     * BigDecimal -> evita erro de ponto flutuante (0.1 + 0.2 != 0.3).
     */
    @Column(precision = 4, scale = 1) // ex: 99.9 — até 3 dígitos + 1 decimal
    private BigDecimal peso;

    /**
     * Relacionamento MUITOS-PARA-UM: várias Avaliações podem pertencer
     * ao mesmo vínculo TurmaDisciplina (várias provas de Matemática
     * na mesma turma).
     *
     * fetch = FetchType.LAZY -> o vínculo só é carregado quando acessado.
     * @JoinColumn(name = "turma_disciplina_id") -> coluna FK.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "turma_disciplina_id", nullable = false) // FK obrigatória
    private TurmaDisciplina turmaDisciplina;
}
