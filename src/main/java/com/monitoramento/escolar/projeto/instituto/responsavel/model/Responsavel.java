package com.monitoramento.escolar.projeto.instituto.responsavel.model;

import jakarta.persistence.*; // Anotações JPA: @Entity, @Table, @Id, @Column etc.
import lombok.*; // Lombok: @Getter, @Setter, @Builder, construtores — elimina código boilerplate

/**
 * Entidade JPA que representa a tabela "responsavel" no banco de dados.
 *
 * O que é um Responsável?
 * É a pessoa que recebe os relatórios do aluno: pai, mãe, avó,
 * tutor legal etc.
 *
 * RELACIONAMENTO:
 * - N:N com Aluno via entidade de junção AlunoResponsavel.
 *   Um responsável pode ter vários alunos (dois filhos na escola)
 *   e um aluno pode ter vários responsáveis (mãe + pai).
 *   O parentesco fica na junção, não aqui.
 *
 * REGRA DE NEGÓCIO (validada no ResponsavelService, não aqui):
 * - O CPF não pode se repetir (cada responsável é único).
 */
@Entity // Marca como entidade JPA persistida (vira tabela no banco)
@Table(name = "responsavel") // Nome da tabela no banco de dados
@Getter // Lombok: gera getId(), getNome()... automaticamente
@Setter // Lombok: gera setId(), setNome()... automaticamente
@NoArgsConstructor // Lombok: construtor vazio — OBRIGATÓRIO pro JPA instanciar a entidade
@AllArgsConstructor // Lombok: construtor com todos os campos
@Builder // Lombok: permite Responsavel.builder().nome(...).build() — usado no mapper
public class Responsavel {

    @Id // Chave primária da tabela responsavel
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID gerado automaticamente pelo banco (AUTO_INCREMENT)
    private Long id; // Identificador único do responsável

    @Column(nullable = false, length = 150) // coluna NOT NULL, varchar(150)
    private String nome; // Nome completo do responsável

    /**
     * CPF do responsável — único.
     *
     * @Column(unique = true) -> o banco rejeita CPFs duplicados.
     *   O service valida duplicata antes do INSERT.
     */
    @Column(unique = true, length = 20)
    private String cpf;

    @Column(nullable = false, length = 20) // NOT NULL — telefone é o contato principal
    private String telefone; // Telefone/WhatsApp do responsável

    private String email; // Opcional — contato alternativo
}
