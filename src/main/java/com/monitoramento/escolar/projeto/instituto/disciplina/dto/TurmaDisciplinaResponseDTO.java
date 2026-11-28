package com.monitoramento.escolar.projeto.instituto.disciplina.dto;

import com.monitoramento.escolar.projeto.instituto.disciplina.model.TurmaDisciplina;

/**
 * DTO de SAÍDA do vínculo Turma-Disciplina.
 *
 * Devolve ids + nomes de exibição pra não precisar de queries extras.
 */
public record TurmaDisciplinaResponseDTO(
        Long id,
        Long turmaId,
        String turmaNome,       // ex: "1º Ano Manhã A"
        Long disciplinaId,
        String disciplinaNome   // ex: "Matemática"
) {

    /**
     * Construtor de conveniência: converte a entidade direto pro DTO.
     *
     * ATENÇÃO: acessa turma.getNome() e disciplina.getNome() — deve ser
     * chamado DENTRO de uma transação (@Transactional), senão
     * LazyInitializationException.
     */
    public TurmaDisciplinaResponseDTO(TurmaDisciplina vinculo) {
        this(
                vinculo.getId(),
                vinculo.getTurma().getId(),
                vinculo.getTurma().getNome(),
                vinculo.getDisciplina().getId(),
                vinculo.getDisciplina().getNome()
        );
    }
}
