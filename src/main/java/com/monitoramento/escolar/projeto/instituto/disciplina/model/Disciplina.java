package com.monitoramento.escolar.projeto.instituto.disciplina.model;

import com.monitoramento.escolar.projeto.instituto.estrutura.curso.model.Serie;
import jakarta.persistence.*; // Anotações JPA: @Entity, @Table, @Id, @ManyToOne, @JoinColumn etc.
import lombok.*; // Lombok: @Getter, @Setter, @Builder, construtores — elimina código boilerplate

/**
 * Entidade JPA que representa a tabela "disciplina" no banco de dados.
 *
 * O que é uma Disciplina?
 * É um componente do currículo escolar: "Matemática", "Português",
 * "Física", "História"...
 *
 * RELACIONAMENTO:
 * - @ManyToOne Serie -> a disciplina pertence a UMA série.
 *   Ex: "Física" do 1º ano é uma disciplina; "Física" do 2º ano é OUTRA
 *   disciplina (mesmo nome, serie_id diferente).
 *
 * REGRA DE NEGÓCIO (validada no DisciplinaService, não aqui):
 * - Não pode existir duas disciplinas com mesmo nome na mesma série.
 */
@Entity // Marca como entidade JPA persistida (vira tabela no banco)
@Table(name = "disciplina") // Nome da tabela no banco de dados
@Getter // Lombok: gera getId(), getNome()... automaticamente
@Setter // Lombok: gera setId(), setNome()... automaticamente
@NoArgsConstructor // Lombok: construtor vazio — OBRIGATÓRIO pro JPA instanciar a entidade
@AllArgsConstructor // Lombok: construtor com todos os campos
@Builder // Lombok: permite Disciplina.builder().nome(...).build() — usado no mapper
public class Disciplina {

    @Id // Chave primária da tabela disciplina
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID gerado automaticamente pelo banco (AUTO_INCREMENT)
    private Long id; // Identificador único da disciplina

    @Column(nullable = false, length = 100) // coluna NOT NULL, varchar(100)
    private String nome; // Nome da disciplina. Ex: "Matemática", "Português", "Física"

    private String descricao; // Opcional. Ex: ementa, observações sobre a disciplina

    /**
     * Relacionamento MUITOS-PARA-UM: várias Disciplinas podem pertencer à mesma Série.
     *
     * Ex: "Física" pode existir no 1º, 2º e 3º ano — seriam 3 registros
     * com o mesmo nome mas series diferentes.
     *
     * fetch = FetchType.LAZY -> a Serie só é carregada do banco quando acessada.
     *   Economiza memória, mas exige estar dentro de transação ao usar.
     *
     * @JoinColumn(name = "serie_id") -> cria a coluna "serie_id" na tabela disciplina
     *   que guarda a FK apontando pro ID da série.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "serie_id", nullable = false) // FK obrigatória
    private Serie serie;
}
