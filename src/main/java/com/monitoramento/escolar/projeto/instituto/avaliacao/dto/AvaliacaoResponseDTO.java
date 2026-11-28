package com.monitoramento.escolar.projeto.instituto.avaliacao.dto;

import com.monitoramento.escolar.projeto.instituto.avaliacao.model.Avaliacao;
import com.monitoramento.escolar.projeto.instituto.avaliacao.model.TipoAvaliacao;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de SAÍDA de Avaliação — o que a API devolve.
 *
 * Devolve ids + nomes de exibição (disciplina, turma) pra não
 * precisar de queries extras no frontend.
 */
public record AvaliacaoResponseDTO(
        Long id,
        String titulo,
        TipoAvaliacao tipo,
        LocalDate data,
        BigDecimal peso,
        Long turmaDisciplinaId,
        String disciplinaNome,  // ex: "Matemática" — via turmaDisciplina
        String turmaNome        // ex: "1º Ano Manhã A" — via turmaDisciplina
) {

    /**
     * Construtor de conveniência: converte a entidade direto pro DTO.
     *
     * ATENÇÃO: acessa turmaDisciplina.getDisciplina().getNome() e
     * turmaDisciplina.getTurma().getNome() — deve ser chamado DENTRO
     * de uma transação (@Transactional), senão LazyInitializationException.
     */
    public AvaliacaoResponseDTO(Avaliacao avaliacao) {
        this(
                avaliacao.getId(),
                avaliacao.getTitulo(),
                avaliacao.getTipo(),
                avaliacao.getData(),
                avaliacao.getPeso(),
                avaliacao.getTurmaDisciplina().getId(),
                avaliacao.getTurmaDisciplina().getDisciplina().getNome(),
                avaliacao.getTurmaDisciplina().getTurma().getNome()
        );
    }
}
