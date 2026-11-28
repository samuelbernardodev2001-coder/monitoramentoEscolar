package com.monitoramento.escolar.projeto.instituto.turma.model;

import com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.model.AnoLetivo;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.model.Serie;
import com.monitoramento.escolar.projeto.instituto.estrutura.turno.Turno;
import jakarta.persistence.*; // Anotações JPA: @Entity, @Table, @Id, @ManyToOne, @JoinColumn, @Enumerated etc.
import lombok.*; // Lombok: @Getter, @Setter, @Builder, construtores — elimina código boilerplate

/**
 * Entidade JPA que representa a tabela "turma" no banco de dados.
 *
 * O que é uma Turma na vida real?
 * É o "cruzamento" de três coisas:
 *   - uma Série      (ex: "1º Ano" do Ensino Médio)
 *   - um Turno       (MANHA / TARDE / NOITE)
 *   - um Ano Letivo  (ex: 2026)
 *
 * Exemplo: "1º Ano Manhã A" = Serie(1º Ano) + Turno(MANHA) + AnoLetivo(2026)
 *
 * RELACIONAMENTOS:
 * - @ManyToOne Serie     -> a turma pertence a UMA série
 * - @ManyToOne AnoLetivo -> a turma pertence a UM ano letivo
 * - Turno é ENUM, não entidade -> não tem tabela, é só um valor
 *
 * REGRA DE NEGÓCIO (validada no TurmaService, não aqui):
 * - Não pode existir duas turmas com mesma série + turno + ano letivo.
 */
@Entity // Marca como entidade JPA persistida (vira tabela no banco)
@Table(name = "turma") // Nome da tabela no banco de dados
@Getter // Lombok: gera getId(), getNome(), getTurno()... automaticamente
@Setter // Lombok: gera setId(), setNome()... automaticamente
@NoArgsConstructor // Lombok: construtor vazio — OBRIGATÓRIO pro JPA instanciar a entidade
@AllArgsConstructor // Lombok: construtor com todos os campos
@Builder // Lombok: permite Turma.builder().nome(...).build() — usado no mapper
public class Turma {

    @Id // Chave primária da tabela turma
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID gerado automaticamente pelo banco (AUTO_INCREMENT)
    private Long id; // Identificador único da turma

    @Column(nullable = false, length = 100) // coluna NOT NULL, varchar(100)
    private String nome; // Nome da turma. Ex: "1º Ano Manhã A", "3º Ano Tarde B"

    /**
     * Turno da turma: MANHA, TARDE ou NOITE.
     *
     * @Enumerated(EnumType.STRING) -> grava o NOME do enum no banco
     *   ("MANHA") em vez de um número (0, 1, 2).
     *   Vantagem: se reordenar o enum, os dados não quebram.
     *
     * @Column(length = 10) -> varchar(10), suficiente pra "MANHA"/"TARDE"/"NOITE"
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Turno turno;

    /**
     * Relacionamento MUITOS-PARA-UM: várias Turmas podem pertencer à mesma Série.
     * Ex: "1º Ano Manhã A" e "1º Ano Tarde B" são duas turmas da série "1º Ano".
     *
     * fetch = FetchType.LAZY -> a Serie só é carregada do banco quando acessada.
     *   Economiza memória, mas exige estar dentro de transação ao usar.
     *
     * @JoinColumn(name = "serie_id") -> cria a coluna "serie_id" na tabela turma
     *   que guarda a FK apontando pro ID da série.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "serie_id", nullable = false) // FK obrigatória
    private Serie serie;

    /**
     * Relacionamento MUITOS-PARA-UM: várias Turmas podem pertencer ao mesmo AnoLetivo.
     * Ex: todas as turmas de 2026 apontam pro mesmo ano letivo.
     *
     * fetch = FetchType.LAZY -> mesmo motivo da série: carrega sob demanda.
     *
     * @JoinColumn(name = "ano_letivo_id") -> coluna FK na tabela turma.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ano_letivo_id", nullable = false) // FK obrigatória
    private AnoLetivo anoLetivo;
}
