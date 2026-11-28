package com.monitoramento.escolar.projeto.instituto.estrutura.curso.model;

import jakarta.persistence.*; // Anotações JPA: @Entity, @Table, @Id, @ManyToOne, @JoinColumn etc.
import lombok.AllArgsConstructor; // Lombok: construtor com todos os campos
import lombok.Getter;  // Lombok: getters (getId(), getNome(), getCurso())
import lombok.NoArgsConstructor; // Lombok: construtor vazio — OBRIGATÓRIO pro JPA instanciar a entidade
import lombok.Setter;  // Lombok: setters (setNome(), setCurso()...)

/**
 * Entidade JPA que representa a tabela "serie" no banco de dados.
 * Exemplo de série: "1º Ano", "2º Ano", "3º Ano" do Ensino Médio.
 *
 * RELACIONAMENTO:
 * - Cada Serie pertence a UM Curso (N séries -> 1 curso).
 * - O lado "dono" do relacionamento é AQUI (Serie tem o campo 'curso').
 * - No Curso, o campo 'series' é o outro lado (@OneToMany mappedBy="curso").
 */
@Entity // Marca como entidade JPA persistida
@Table(name = "serie") // Nome da tabela no banco de dados
@AllArgsConstructor // Lombok: public Serie(Long id, String nome, Curso curso)
@NoArgsConstructor // Lombok: public Serie() — necessário pro JPA
@Getter // Lombok: getId(), getNome(), getCurso()
@Setter // Lombok: setId(), setNome(), setCurso()
public class Serie {

    @Id // Chave primária da tabela serie
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID gerado automaticamente pelo banco (AUTO_INCREMENT)
    private Long id; // Identificador único da série

    private String nome;        // Nome da série. Ex: "1º Ano", "2º Ano"

    /**
     * Relacionamento MUITOS-PARA-UM: várias Séries pertencem a um mesmo Curso.
     *
     * @ManyToOne -> Do ponto de vista da Serie, ela tem UM curso.
     *               (O inverso, Curso -> List<Serie>, é o @OneToMany na classe Curso)
     *
     * @JoinColumn(name = "curso_id") -> Cria a coluna "curso_id" na tabela serie
     *               que guarda a FK (foreign key) apontando pro ID do curso.
     *               É essa coluna que "amarra" a série ao curso no banco.
     */
    @ManyToOne
    @JoinColumn(name = "curso_id")
    private Curso curso; // Referência ao curso dono desta série. null até ser vinculado
}
