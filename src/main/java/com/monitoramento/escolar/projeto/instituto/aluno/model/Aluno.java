package com.monitoramento.escolar.projeto.instituto.aluno.model;

import jakarta.persistence.*; // Anotações JPA: @Entity, @Table, @Id, @Column etc.
import lombok.*; // Lombok: @Getter, @Setter, @Builder, construtores — elimina código boilerplate

import java.time.LocalDate; // Tipo Java pra datas (ano-mês-dia, sem hora)

/**
 * Entidade JPA que representa a tabela "aluno" no banco de dados.
 *
 * O que é um Aluno?
 * É o estudante matriculado no colégio. Nesta versão, o cadastro é
 * independente — a ligação com turma/ano letivo acontece na entidade
 * Matricula (Aluno + Turma + AnoLetivo).
 *
 * REGRA DE NEGÓCIO (validada no AlunoService, não aqui):
 * - O CPF não pode se repetir QUANDO informado (aluno menor pode
 *   não ter CPF — por isso o campo é opcional).
 */
@Entity // Marca como entidade JPA persistida (vira tabela no banco)
@Table(name = "aluno") // Nome da tabela no banco de dados
@Getter // Lombok: gera getId(), getNome()... automaticamente
@Setter // Lombok: gera setId(), setNome()... automaticamente
@NoArgsConstructor // Lombok: construtor vazio — OBRIGATÓRIO pro JPA instanciar a entidade
@AllArgsConstructor // Lombok: construtor com todos os campos
@Builder // Lombok: permite Aluno.builder().nome(...).build() — usado no mapper
public class Aluno {

    @Id // Chave primária da tabela aluno
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID gerado automaticamente pelo banco (AUTO_INCREMENT)
    private Long id; // Identificador único do aluno

    @Column(nullable = false, length = 150) // coluna NOT NULL, varchar(150)
    private String nome; // Nome completo do aluno

    private LocalDate dataNascimento; // Data de nascimento do aluno

    /**
     * CPF do aluno — opcional porque aluno menor pode não ter.
     *
     * @Column(unique = true) -> o banco rejeita CPFs duplicados.
     *   NULLs são permitidos múltiplos (alunos sem CPF).
     *   O service valida duplicata só quando o CPF é informado.
     */
    @Column(unique = true, length = 20)
    private String cpf;

    private String email;    // Opcional. Contato do aluno ou responsável
    private String telefone; // Opcional. Contato do responsável
}
