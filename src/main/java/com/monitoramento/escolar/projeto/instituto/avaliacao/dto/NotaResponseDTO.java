package com.monitoramento.escolar.projeto.instituto.avaliacao.dto;

import com.monitoramento.escolar.projeto.instituto.avaliacao.model.Nota;

import java.math.BigDecimal;

/**
 * DTO de SAÍDA de Nota — o que a API devolve.
 *
 * Devolve ids + nomes de exibição (aluno, avaliação, disciplina)
 * pra não precisar de queries extras no frontend.
 */
public record NotaResponseDTO(
        Long id,
        BigDecimal valor,
        Long matriculaId,
        String alunoNome,       // ex: "João Silva" — via matricula
        Long avaliacaoId,
        String avaliacaoTitulo, // ex: "Prova de Matemática - 1º Bim"
        String disciplinaNome   // ex: "Matemática" — via avaliacao -> turmaDisciplina
) {

    /**
     * Construtor de conveniência: converte a entidade direto pro DTO.
     *
     * ATENÇÃO: acessa matricula.getAluno().getNome() e
     * avaliacao.getTurmaDisciplina().getDisciplina().getNome() —
     * deve ser chamado DENTRO de uma transação (@Transactional),
     * senão LazyInitializationException.
     */
    public NotaResponseDTO(Nota nota) {
        this(
                nota.getId(),
                nota.getValor(),
                nota.getMatricula().getId(),
                nota.getMatricula().getAluno().getNome(),
                nota.getAvaliacao().getId(),
                nota.getAvaliacao().getTitulo(),
                nota.getAvaliacao().getTurmaDisciplina().getDisciplina().getNome()
        );
    }
}
