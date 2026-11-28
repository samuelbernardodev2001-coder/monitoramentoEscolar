package com.monitoramento.escolar.projeto.instituto.professor.dto;

import com.monitoramento.escolar.projeto.instituto.professor.model.ProfessorDisciplina;

/**
 * DTO de SAÍDA do vínculo Professor-Disciplina.
 *
 * Devolve ids + nomes de exibição (professor, disciplina, turma)
 * pra não precisar de queries extras no frontend.
 */
public record ProfessorDisciplinaResponseDTO(
        Long id,
        Long professorId,
        String professorNome,   // ex: "Maria Souza"
        Long turmaDisciplinaId,
        String disciplinaNome,  // ex: "Matemática" — via turmaDisciplina
        String turmaNome        // ex: "1º Ano Manhã A" — via turmaDisciplina
) {

    /**
     * Construtor de conveniência: converte a entidade direto pro DTO.
     *
     * ATENÇÃO: acessa professor.getNome(), turmaDisciplina.getDisciplina()
     * e turmaDisciplina.getTurma() — deve ser chamado DENTRO de uma
     * transação (@Transactional), senão LazyInitializationException.
     */
    public ProfessorDisciplinaResponseDTO(ProfessorDisciplina vinculo) {
        this(
                vinculo.getId(),
                vinculo.getProfessor().getId(),
                vinculo.getProfessor().getNome(),
                vinculo.getTurmaDisciplina().getId(),
                vinculo.getTurmaDisciplina().getDisciplina().getNome(),
                vinculo.getTurmaDisciplina().getTurma().getNome()
        );
    }
}
