package com.monitoramento.escolar.projeto.instituto.responsavel.model;

import com.monitoramento.escolar.projeto.instituto.aluno.model.Aluno;
import jakarta.persistence.*; // Anotações JPA: @Entity, @Table, @Id, @ManyToOne, @JoinColumn etc.
import lombok.*; // Lombok: @Getter, @Setter, @Builder, construtores — elimina código boilerplate

/**
 * Entidade JPA que representa a tabela "aluno_responsavel" no banco.
 *
 * O que é AlunoResponsavel?
 * É a tabela de junção N:N entre Aluno e Responsavel — responde à
 * pergunta: "QUEM é responsável por esse aluno?" e "DE QUEM esse
 * responsável cuida?"
 *
 * Exemplo: "Maria (mãe) é responsável pelo João" e "João tem dois
 * responsáveis: Maria (mãe) e José (pai)".
 *
 * POR QUE ENTIDADE DE JUNÇÃO E NÃO @ManyToMany?
 * - @ManyToMany puro só guarda os dois IDs.
 * - Entidade própria permite guardar o PARENTESCO do vínculo
 *   ("mãe", "pai", "responsável legal") — dado que pertence
 *   à RELAÇÃO, não ao responsável nem ao aluno.
 *
 * RELACIONAMENTOS:
 * - @ManyToOne Aluno       -> o vínculo pertence a UM aluno
 * - @ManyToOne Responsavel -> o vínculo aponta pra UM responsável
 *
 * REGRA DE NEGÓCIO (validada no service, não aqui):
 * - Não pode existir dois vínculos iguais (mesmo aluno + mesmo responsável).
 */
@Entity // Marca como entidade JPA persistida (vira tabela no banco)
@Table(name = "aluno_responsavel") // Nome da tabela no banco de dados
@Getter // Lombok: gera getId(), getAluno()... automaticamente
@Setter // Lombok: gera setId(), setAluno()... automaticamente
@NoArgsConstructor // Lombok: construtor vazio — OBRIGATÓRIO pro JPA instanciar a entidade
@AllArgsConstructor // Lombok: construtor com todos os campos
@Builder // Lombok: permite AlunoResponsavel.builder().aluno(...).build() — usado no mapper
public class AlunoResponsavel {

    @Id // Chave primária da tabela aluno_responsavel
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID gerado automaticamente pelo banco (AUTO_INCREMENT)
    private Long id; // Identificador único do vínculo

    /**
     * Parentesco do responsável com o aluno.
     * Ex: "Mãe", "Pai", "Avó", "Responsável legal", "Tio".
     * String livre (não enum) porque pode variar muito.
     */
    @Column(nullable = false, length = 50) // NOT NULL — todo vínculo tem parentesco
    private String parentesco;

    /**
     * Relacionamento MUITOS-PARA-UM: um aluno pode ter vários
     * responsáveis (mãe + pai + avó).
     *
     * fetch = FetchType.LAZY -> o Aluno só é carregado quando acessado.
     * @JoinColumn(name = "aluno_id") -> coluna FK na tabela aluno_responsavel.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aluno_id", nullable = false) // FK obrigatória
    private Aluno aluno;

    /**
     * Relacionamento MUITOS-PARA-UM: um responsável pode ter vários
     * alunos (dois filhos na escola).
     *
     * fetch = FetchType.LAZY -> o Responsavel só é carregado quando acessado.
     * @JoinColumn(name = "responsavel_id") -> coluna FK na tabela aluno_responsavel.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsavel_id", nullable = false) // FK obrigatória
    private Responsavel responsavel;
}
