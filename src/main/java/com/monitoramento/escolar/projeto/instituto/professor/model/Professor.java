package com.monitoramento.escolar.projeto.instituto.professor.model;

import jakarta.persistence.*; // Anotações JPA: @Entity, @Table, @Id, @Column etc.
import lombok.*; // Lombok: @Getter, @Setter, @Builder, construtores — elimina código boilerplate

/**
 * Entidade JPA que representa a tabela "professor" no banco de dados.
 *
 * O que é um Professor?
 * É o profissional que leciona disciplinas nas turmas.
 * Nesta versão, o cadastro é independente — os vínculos com
 * disciplinas/turmas virão depois (tabela N:N ou campo em outra entidade).
 *
 * REGRA DE NEGÓCIO (validada no ProfessorService, não aqui):
 * - O CPF não pode se repetir (unique no banco + validação no service).
 */
@Entity // Marca como entidade JPA persistida (vira tabela no banco)
@Table(name = "professor") // Nome da tabela no banco de dados
@Getter // Lombok: gera getId(), getNome()... automaticamente
@Setter // Lombok: gera setId(), setNome()... automaticamente
@NoArgsConstructor // Lombok: construtor vazio — OBRIGATÓRIO pro JPA instanciar a entidade
@AllArgsConstructor // Lombok: construtor com todos os campos
@Builder // Lombok: permite Professor.builder().nome(...).build() — usado no mapper
public class Professor {

    @Id // Chave primária da tabela professor
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID gerado automaticamente pelo banco (AUTO_INCREMENT)
    private Long id; // Identificador único do professor

    @Column(nullable = false, length = 150) // coluna NOT NULL, varchar(150)
    private String nome; // Nome completo do professor

    private String formacao; // Formação acadêmica. Ex: "Licenciatura em Matemática"

    /**
     * CPF do professor — dado natural de unicidade.
     *
     * @Column(unique = true) -> o banco rejeita CPFs duplicados
     *   (duas linhas com mesmo cpf = erro de constraint).
     *   O service também valida antes pra dar mensagem amigável.
     *
     * length = 20 -> aceita CPF formatado ("123.456.789-00" = 14 chars)
     *   ou só números (11 chars), com folga.
     */
    @Column(unique = true, length = 20)
    private String cpf;

    private String email;    // Opcional. Contato do professor
    private String telefone; // Opcional. Contato do professor
}
