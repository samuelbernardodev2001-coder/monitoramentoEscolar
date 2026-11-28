package com.monitoramento.escolar.projeto.instituto.relatorio.model;

import com.monitoramento.escolar.projeto.instituto.aluno.model.Aluno;
import com.monitoramento.escolar.projeto.instituto.professor.model.Professor;
import jakarta.persistence.*; // Anotações JPA: @Entity, @Table, @Id, @ManyToOne, @JoinColumn, @Enumerated etc.
import lombok.*; // Lombok: @Getter, @Setter, @Builder, construtores — elimina código boilerplate

import java.time.LocalDate; // Tipo Java pra datas (ano-mês-dia, sem hora)
import java.time.LocalDateTime; // Data + hora (quando o relatório foi gerado/enviado)

/**
 * Entidade JPA que representa a tabela "relatorio" no banco de dados.
 *
 * O que é um Relatório?
 * É o documento que o professor (ou o sistema) gera sobre um aluno
 * e envia ao responsável: desempenho, frequência, comportamento.
 *
 * Exemplo: "Relatório de Desempenho do João - 1º Bimestre 2026"
 * mostrando que ele está com média 5.2 em Matemática.
 *
 * RELACIONAMENTOS:
 * - @ManyToOne Aluno    -> o relatório é SOBRE um aluno
 * - @ManyToOne Professor-> o relatório foi gerado por um professor
 *   (null se foi gerado automaticamente pelo sistema)
 * - @ManyToOne SolicitacaoRelatorio -> opcional: se o relatório
 *   atende a uma solicitação do responsável
 *
 * CONTEÚDO:
 * - O campo `conteudo` é texto livre — pode ser um resumo escrito
 *   pelo professor ou um texto gerado automaticamente pelo sistema
 *   (ex: "João tem média 5.2 em Matemática, abaixo da média da turma").
 */
@Entity // Marca como entidade JPA persistida (vira tabela no banco)
@Table(name = "relatorio") // Nome da tabela no banco de dados
@Getter // Lombok: gera getId(), getTitulo()... automaticamente
@Setter // Lombok: gera setId(), setTitulo()... automaticamente
@NoArgsConstructor // Lombok: construtor vazio — OBRIGATÓRIO pro JPA instanciar a entidade
@AllArgsConstructor // Lombok: construtor com todos os campos
@Builder // Lombok: permite Relatorio.builder().titulo(...).build() — usado no mapper
public class Relatorio {

    @Id // Chave primária da tabela relatorio
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID gerado automaticamente pelo banco (AUTO_INCREMENT)
    private Long id; // Identificador único do relatório

    @Column(nullable = false, length = 200) // NOT NULL, varchar(200)
    private String titulo; // Título do relatório. Ex: "Desempenho - João - 1º Bim"

    /**
     * Tipo do relatório: DESEMPENHO, FREQUENCIA, COMPORTAMENTO ou GERAL.
     *
     * @Enumerated(EnumType.STRING) -> grava o NOME do enum no banco.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private TipoRelatorio tipo;

    /**
     * Status do relatório: RASCUNHO, ENVIADO ou LIDO.
     *
     * @Enumerated(EnumType.STRING) -> grava o NOME do enum no banco.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatusRelatorio status;

    /**
     * Conteúdo do relatório em texto livre.
     * Pode ser escrito pelo professor ou gerado automaticamente.
     * TEXT no banco -> sem limite prático de tamanho.
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String conteudo;

    private LocalDate dataGeracao;      // Data em que o relatório foi criado
    private LocalDateTime dataEnvio;    // Data/hora em que foi enviado ao responsável (null se rascunho)

    /**
     * Relacionamento MUITOS-PARA-UM: um aluno pode ter vários relatórios
     * (um por tipo, por bimestre, etc.).
     *
     * fetch = FetchType.LAZY -> o Aluno só é carregado quando acessado.
     * @JoinColumn(name = "aluno_id") -> coluna FK na tabela relatorio.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aluno_id", nullable = false) // FK obrigatória
    private Aluno aluno;

    /**
     * Relacionamento MUITOS-PARA-UM: um professor pode gerar vários relatórios.
     *
     * NULLABLE -> pode ser null se o relatório foi gerado automaticamente
     * pelo sistema (sem professor específico).
     *
     * fetch = FetchType.LAZY -> o Professor só é carregado quando acessado.
     * @JoinColumn(name = "professor_id") -> coluna FK na tabela relatorio.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "professor_id") // FK opcional
    private Professor professor;

    /**
     * Relacionamento MUITOS-PARA-UM: um relatório pode atender a UMA
     * solicitação do responsável (opcional).
     *
     * NULLABLE -> null se o professor criou o relatório por iniciativa
     * própria, sem solicitação.
     *
     * fetch = FetchType.LAZY -> a SolicitacaoRelatorio só é carregada quando acessada.
     * @JoinColumn(name = "solicitacao_id") -> coluna FK na tabela relatorio.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "solicitacao_id") // FK opcional
    private SolicitacaoRelatorio solicitacao;
}
