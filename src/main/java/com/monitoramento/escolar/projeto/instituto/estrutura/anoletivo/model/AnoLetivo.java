package com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.model;

import jakarta.persistence.*; // Anotações JPA: @Entity, @Table, @Id, @Column etc.
import lombok.AllArgsConstructor; // Lombok: construtor com todos os campos
import lombok.Getter;  // Lombok: getters (getId(), getAno()...)
import lombok.NoArgsConstructor; // Lombok: construtor vazio — OBRIGATÓRIO pro JPA instanciar
import lombok.Setter;  // Lombok: setters (setAno(), setAtivo()...)

import java.time.LocalDate; // Tipo Java pra datas (ano-mês-dia, sem hora)

/**
 * Entidade JPA que representa a tabela "ano_letivo" no banco.
 *
 * Representa um ano letivo do colégio: ex "2025", com data de início
 * e fim do período letivo, e flag se está ativo.
 *
 * REGRA DE NEGÓCIO (implementada no Service, não aqui):
 * - Só pode existir UM ano letivo ativo por vez.
 * - O ano ("2025") não pode se repetir.
 */
@Entity // Marca como entidade JPA persistida
@Table(name = "ano_letivo") // Nome da tabela no banco
@NoArgsConstructor // Lombok: construtor vazio pro JPA
@AllArgsConstructor // Lombok: construtor com todos os campos
@Getter // Lombok: getId(), getAno(), getDataInicio()...
@Setter // Lombok: setId(), setAno()...
public class AnoLetivo {

    @Id // Chave primária da tabela
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID gerado automaticamente pelo banco
    private Long id; // Identificador único do ano letivo

    /**
     * Nome/identificador do ano letivo. Ex: "2025", "2026".
     *
     * @Column(nullable = false) -> o banco NÃO aceita null nessa coluna
     * @Column(unique = true)    -> o banco rejeita valores duplicados
     *                              (duas linhas com ano="2025" = erro de constraint)
     */
    @Column(nullable = false, unique = true)
    private String ano;

    private LocalDate dataInicio; // Data de início do ano letivo (ex: 2025-02-01)
    private LocalDate dataFim;    // Data de fim do ano letivo (ex: 2025-12-15)

    /**
     * Flag se esse ano letivo está ativo.
     *
     * @Column(nullable = false) -> banco exige true/false, nunca null
     * = true -> valor inicial: todo ano letivo novo já nasce ativo
     *           (o service pode desativar outros ao ativar esse)
     */
    @Column(nullable = false)
    private boolean ativo = true;
}
