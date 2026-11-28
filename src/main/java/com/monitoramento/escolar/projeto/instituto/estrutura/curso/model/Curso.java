package com.monitoramento.escolar.projeto.instituto.estrutura.curso.model;

import jakarta.persistence.*; // Importa todas as anotações do JPA: @Entity, @Table, @Id, @GeneratedValue, @OneToMany etc.
import lombok.AllArgsConstructor; // Lombok: gera construtor com TODOS os campos (usado em testes/fábricas)
import lombok.Getter;  // Lombok: gera getters para todos os campos (getId(), getNome()...)
import lombok.NoArgsConstructor; // Lombok: gera construtor vazio OBRIGATÓRIO pro JPA conseguir instanciar a entidade
import lombok.Setter;  // Lombok: gera setters para todos os campos (setNome()...)

import java.util.List; // Lista de séries vinculadas a este curso

/**
 * Entidade JPA que representa a tabela "curso" no banco de dados.
 * Exemplo de curso: "Ensino Médio", "Ensino Fundamental", "Curso Técnico em Informática".
 *
 * POR QUE ENTIDADE?
 * - É o "molde" que o Hibernate usa para saber como gravar/ler dados da tabela curso.
 * - Cada objeto Curso em memória vira uma LINHA na tabela curso.
 */
@Entity // Diz ao JPA: esta classe é uma entidade persistida (vira tabela no banco)
@Table(name = "curso") // Define o nome da tabela no banco. Sem isso, o JPA usaria "curso" por padrão (nome da classe em minúsculo), mas aqui deixamos explícito
@AllArgsConstructor // Lombok gera: public Curso(Long id, String nome, String descricao, List<Serie> series)
@NoArgsConstructor // Lombok gera: public Curso() — SEMPRE necessário pro JPA, que instancia objetos vazios antes de preencher os campos
@Getter // Lombok gera getId(), getNome(), getDescricao(), getSeries()
@Setter // Lombok gera setId(), setNome(), setDescricao(), setSeries()
public class Curso {

    @Id // Marca este campo como CHAVE PRIMÁRIA da tabela (identifica unicamente cada curso)
    @GeneratedValue(strategy = GenerationType.IDENTITY) // O banco gera o ID automaticamente (AUTO_INCREMENT no MySQL, SERIAL no Postgres). IDENTITY = cada insert pega o próximo valor da sequência do banco
    private Long id; // ID único do curso. Long (não int) porque IDs podem crescer muito; null antes de salvar no banco

    private String nome;        // Nome do curso. Ex: "Ensino Médio". Será validado como obrigatório no DTO
    private String descricao;   // Descrição livre do curso. Opcional (pode ser null)

   /**
    * Relacionamento UM-PARA-MUITOS: um Curso tem várias Séries (1º ano, 2º ano...).
    *
    * mappedBy = "curso"  -> O lado "dono" do relacionamento é o campo 'curso' dentro da classe Serie
    *                        (evita criar coluna duplicada; a FK curso_id fica na tabela serie)
    * cascade = CascadeType.ALL -> Qualquer operação no Curso se propaga pras Séries:
    *                        salvar curso salva séries, deletar curso deleta séries, etc.
    * orphanRemoval = true -> Se você remover uma Serie da lista 'series' e salvar o curso,
    *                        essa Serie é DELETADA do banco automaticamente
    */
    @OneToMany(mappedBy = "curso", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Serie> series; // Lista de séries do curso. Vem vazia/null até você adicionar ou buscar do banco
}
