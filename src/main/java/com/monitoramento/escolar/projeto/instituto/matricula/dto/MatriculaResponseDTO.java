package com.monitoramento.escolar.projeto.instituto.matricula.dto;

import com.monitoramento.escolar.projeto.instituto.matricula.model.Matricula;
import com.monitoramento.escolar.projeto.instituto.matricula.model.StatusMatricula;

import java.time.LocalDate;

/**
 * DTO de SAÍDA de Matrícula — o que a API devolve.
 *
 * Em vez de devolver a entidade com Aluno/Turma/AnoLetivo aninhados
 * (risco de lazy loading e JSON gigante), devolvemos ids + nomes
 * de exibição.
 */
public record MatriculaResponseDTO(
        Long id,
        LocalDate dataMatricula,
        StatusMatricula status,
        Long alunoId,
        String alunoNome,      // ex: "João Silva" — pra exibir sem nova query
        Long turmaId,
        String turmaNome,      // ex: "1º Ano Manhã A"
        Long anoLetivoId,
        String anoLetivoAno    // ex: "2026"
) {

    /**
     * Construtor de conveniência: converte a entidade direto pro DTO.
     *
     * ATENÇÃO: acessa aluno.getNome(), turma.getNome() e
     * anoLetivo.getAno() — deve ser chamado DENTRO de uma transação
     * (@Transactional), senão LazyInitializationException.
     */
    public MatriculaResponseDTO(Matricula matricula) {
        this(
                matricula.getId(),
                matricula.getDataMatricula(),
                matricula.getStatus(),
                matricula.getAluno().getId(),
                matricula.getAluno().getNome(),
                matricula.getTurma().getId(),
                matricula.getTurma().getNome(),
                matricula.getAnoLetivo().getId(),
                matricula.getAnoLetivo().getAno()
        );
    }
}
