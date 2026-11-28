package com.monitoramento.escolar.projeto.instituto.professor.model;

import com.monitoramento.escolar.projeto.instituto.disciplina.model.TurmaDisciplina;
import jakarta.persistence.*; // Anotações JPA: @Entity, @Table, @Id, @ManyToOne, @JoinColumn etc.
import lombok.*; // Lombok: @Getter, @Setter, @Builder, construtores — elimina código boilerplate

/**
 * Entidade JPA que representa a tabela "professor_disciplina" no banco.
 *
 * O que é ProfessorDisciplina?
 * É o vínculo que responde à pergunta: "QUAL professor leciona QUAL
 * disciplina em QUAL turma?"
 *
 * Exemplo: "Professora Maria Souza leciona Matemática na turma
 * '1º Ano Manhã A' no ano letivo 2026".
 *
 * POR QUE LIGAR EM TurmaDisciplina (NÃO em Turma + Disciplina)?
 * - TurmaDisciplina já é o par validado (turma, disciplina).
 * - Ligar nela garante que a disciplina realmente faz parte daquela turma.
 * - Um professor pode lecionar a mesma disciplina em turmas diferentes
 *   (dois vínculos separados).
 *
 * RELACIONAMENTOS:
 * - @ManyToOne Professor       -> o vínculo pertence a UM professor
 * - @ManyToOne TurmaDisciplina -> o vínculo aponta pra UM par turma-disciplina
 *
 * REGRA DE NEGÓCIO (validada no service, não aqui):
 * - Não pode existir dois vínculos iguais (mesmo professor + mesmo
 *   turma-disciplina).
 */
@Entity // Marca como entidade JPA persistida (vira tabela no banco)
@Table(name = "professor_disciplina") // Nome da tabela no banco de dados
@Getter // Lombok: gera getId(), getProfessor()... automaticamente
@Setter // Lombok: gera setId(), setProfessor()... automaticamente
@NoArgsConstructor // Lombok: construtor vazio — OBRIGATÓRIO pro JPA instanciar a entidade
@AllArgsConstructor // Lombok: construtor com todos os campos
@Builder // Lombok: permite ProfessorDisciplina.builder().professor(...).build() — usado no mapper
public class ProfessorDisciplina {

    @Id // Chave primária da tabela professor_disciplina
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID gerado automaticamente pelo banco (AUTO_INCREMENT)
    private Long id; // Identificador único do vínculo

    /**
     * Relacionamento MUITOS-PARA-UM: um professor pode ter vários
     * vínculos (uma linha por disciplina/turma que leciona).
     *
     * fetch = FetchType.LAZY -> o Professor só é carregado quando acessado.
     * @JoinColumn(name = "professor_id") -> coluna FK na tabela professor_disciplina.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "professor_id", nullable = false) // FK obrigatória
    private Professor professor;

    /**
     * Relacionamento MUITOS-PARA-UM: um vínculo turma-disciplina pode
     * ter vários professores ao longo do tempo (troca de professor).
     *
     * fetch = FetchType.LAZY -> o TurmaDisciplina só é carregado quando acessado.
     * @JoinColumn(name = "turma_disciplina_id") -> coluna FK.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "turma_disciplina_id", nullable = false) // FK obrigatória
    private TurmaDisciplina turmaDisciplina;
}
