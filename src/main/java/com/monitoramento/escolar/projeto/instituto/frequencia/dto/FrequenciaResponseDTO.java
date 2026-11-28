package com.monitoramento.escolar.projeto.instituto.frequencia.dto;

import com.monitoramento.escolar.projeto.instituto.frequencia.model.Frequencia;
import com.monitoramento.escolar.projeto.instituto.frequencia.model.StatusFrequencia;

import java.time.LocalDate;

/**
 * DTO de SAÍDA de Frequência — o que a API devolve.
 *
 * Em vez de devolver a entidade com a Matricula aninhada
 * (que aninharia Aluno e Turma — JSON gigante), devolvemos
 * ids + nomes de exibição.
 */
public record FrequenciaResponseDTO(
        Long id,
        LocalDate data,
        StatusFrequencia status,
        Long matriculaId,
        String alunoNome,   // ex: "João Silva" — via matricula.getAluno()
        String turmaNome    // ex: "1º Ano Manhã A" — via matricula.getTurma()
) {

    /**
     * Construtor de conveniência: converte a entidade direto pro DTO.
     *
     * ATENÇÃO: acessa matricula.getAluno().getNome() e
     * matricula.getTurma().getNome() — deve ser chamado DENTRO de
     * uma transação (@Transactional), senão LazyInitializationException.
     */
    public FrequenciaResponseDTO(Frequencia frequencia) {
        this(
                frequencia.getId(),
                frequencia.getData(),
                frequencia.getStatus(),
                frequencia.getMatricula().getId(),
                frequencia.getMatricula().getAluno().getNome(),
                frequencia.getMatricula().getTurma().getNome()
        );
    }
}
