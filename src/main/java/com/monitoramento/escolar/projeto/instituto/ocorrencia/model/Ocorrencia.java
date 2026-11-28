package com.monitoramento.escolar.projeto.instituto.ocorrencia.model;

import com.monitoramento.escolar.projeto.instituto.matricula.model.Matricula;
import com.monitoramento.escolar.projeto.instituto.professor.model.Professor;
import jakarta.persistence.*; // Anotações JPA: @Entity, @Table, @Id, @ManyToOne, @JoinColumn, @Enumerated etc.
import lombok.*; // Lombok: @Getter, @Setter, @Builder, construtores — elimina código boilerplate

import java.time.LocalDate; // Tipo Java pra datas (ano-mês-dia, sem hora)

/**
 * Entidade JPA que representa a tabela "ocorrencia" no banco de dados.
 *
 * O que é uma Ocorrência?
 * É o registro de um evento de comportamento de UM aluno:
 * elogio, observação, advertência ou falta grave.
 *
 * Exemplo: "João foi elogiado por ajudar um colega" ou
 *          "Maria recebeu advertência por conversa em excesso".
 *
 * RELACIONAMENTOS:
 * - @ManyToOne Matricula -> a ocorrência pertence a UMA matrícula (o aluno)
 * - @ManyToOne Professor -> a ocorrência foi registrada por UM professor
 *
 * DIFERENÇA PRA Frequencia/Nota:
 * - Frequencia e Nota têm unicidade (1 por dia / 1 por avaliação).
 * - Ocorrencia NÃO tem unicidade — um aluno pode ter várias ocorrências
 *   no mesmo dia (ex: um elogio de manhã e uma advertência à tarde).
 *
 * REGRA DE NEGÓCIO:
 * - Não precisa de validação de duplicata — ocorrências são eventos
 *   independentes, descritos livremente.
 */
@Entity // Marca como entidade JPA persistida (vira tabela no banco)
@Table(name = "ocorrencia") // Nome da tabela no banco de dados
@Getter // Lombok: gera getId(), getData()... automaticamente
@Setter // Lombok: gera setId(), setData()... automaticamente
@NoArgsConstructor // Lombok: construtor vazio — OBRIGATÓRIO pro JPA instanciar a entidade
@AllArgsConstructor // Lombok: construtor com todos os campos
@Builder // Lombok: permite Ocorrencia.builder().data(...).build() — usado no mapper
public class Ocorrencia {

    @Id // Chave primária da tabela ocorrencia
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID gerado automaticamente pelo banco (AUTO_INCREMENT)
    private Long id; // Identificador único da ocorrência

    @Column(nullable = false) // coluna NOT NULL — toda ocorrência tem data
    private LocalDate data; // Data em que o fato aconteceu. Ex: 2026-11-27

    /**
     * Descrição livre do que aconteceu.
     * Ex: "Conversou durante a prova" ou "Ajudou colega com dificuldade".
     * TEXT no banco -> sem limite prático de tamanho.
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    /**
     * Tipo/gravidade: ELOGIO, OBSERVACAO, ATENCAO ou GRAVE.
     *
     * @Enumerated(EnumType.STRING) -> grava o NOME do enum no banco.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private TipoOcorrencia tipo;

    /**
     * Relacionamento MUITOS-PARA-UM: várias Ocorrências podem pertencer
     * à mesma Matrícula (vários eventos do mesmo aluno).
     *
     * fetch = FetchType.LAZY -> a Matricula só é carregada quando acessada.
     * @JoinColumn(name = "matricula_id") -> coluna FK na tabela ocorrencia.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "matricula_id", nullable = false) // FK obrigatória
    private Matricula matricula;

    /**
     * Relacionamento MUITOS-PARA-UM: várias Ocorrências podem ser
     * registradas pelo mesmo Professor.
     *
     * fetch = FetchType.LAZY -> o Professor só é carregado quando acessado.
     * @JoinColumn(name = "professor_id") -> coluna FK na tabela ocorrencia.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "professor_id", nullable = false) // FK obrigatória
    private Professor professor;
}
