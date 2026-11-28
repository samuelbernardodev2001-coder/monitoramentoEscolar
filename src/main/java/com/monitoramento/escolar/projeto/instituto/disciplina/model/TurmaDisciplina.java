package com.monitoramento.escolar.projeto.instituto.disciplina.model;

import com.monitoramento.escolar.projeto.instituto.estrutura.curso.model.Serie;
import com.monitoramento.escolar.projeto.instituto.turma.model.Turma;
import jakarta.persistence.*; // Anotações JPA: @Entity, @Table, @Id, @ManyToOne, @JoinColumn etc.
import lombok.*; // Lombok: @Getter, @Setter, @Builder, construtores — elimina código boilerplate

/**
 * Entidade JPA que representa a tabela "turma_disciplina" no banco.
 *
 * O que é TurmaDisciplina?
 * É o vínculo N:N entre Turma e Disciplina — responde à pergunta:
 * "QUAIS disciplinas essa turma tem nesse ano letivo?"
 *
 * Exemplo: a turma "1º Ano Manhã A" tem Matemática, Português, Física...
 * Cada vínculo é um registro nessa tabela.
 *
 * POR QUE ENTIDADE DE JUNÇÃO E NÃO @ManyToMany?
 * - @ManyToMany puro só guarda os dois IDs.
 * - Entidade própria permite adicionar campos depois:
 *   cargaHoraria, professor responsável, etc.
 * - Também facilita validar unicidade (turma+disciplina não repete).
 *
 * RELACIONAMENTOS:
 * - @ManyToOne Turma      -> o vínculo pertence a UMA turma
 * - @ManyToOne Disciplina -> o vínculo aponta pra UMA disciplina
 *
 * REGRA DE NEGÓCIO (validada no service, não aqui):
 * - Não pode existir dois vínculos iguais (mesma turma + mesma disciplina).
 */
@Entity // Marca como entidade JPA persistida (vira tabela no banco)
@Table(name = "turma_disciplina") // Nome da tabela no banco de dados
@Getter // Lombok: gera getId(), getTurma()... automaticamente
@Setter // Lombok: gera setId(), setTurma()... automaticamente
@NoArgsConstructor // Lombok: construtor vazio — OBRIGATÓRIO pro JPA instanciar a entidade
@AllArgsConstructor // Lombok: construtor com todos os campos
@Builder // Lombok: permite TurmaDisciplina.builder().turma(...).build() — usado no mapper
public class TurmaDisciplina {

    @Id // Chave primária da tabela turma_disciplina
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID gerado automaticamente pelo banco (AUTO_INCREMENT)
    private Long id; // Identificador único do vínculo

    /**
     * Relacionamento MUITOS-PARA-UM: várias linhas de turma_disciplina
     * podem apontar pra mesma turma (uma por disciplina).
     *
     * fetch = FetchType.LAZY -> a Turma só é carregada quando acessada.
     * @JoinColumn(name = "turma_id") -> coluna FK na tabela turma_disciplina.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "turma_id", nullable = false) // FK obrigatória
    private Turma turma;

    /**
     * Relacionamento MUITOS-PARA-UM: várias linhas de turma_disciplina
     * podem apontar pra mesma disciplina (uma por turma que a tem).
     *
     * fetch = FetchType.LAZY -> a Disciplina só é carregada quando acessada.
     * @JoinColumn(name = "disciplina_id") -> coluna FK na tabela turma_disciplina.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disciplina_id", nullable = false) // FK obrigatória
    private Disciplina disciplina;
}
