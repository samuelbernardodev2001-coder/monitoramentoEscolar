package com.monitoramento.escolar.projeto.instituto.ocorrencia.dto;

import com.monitoramento.escolar.projeto.instituto.ocorrencia.model.Ocorrencia;
import com.monitoramento.escolar.projeto.instituto.ocorrencia.model.TipoOcorrencia;

import java.time.LocalDate;

/**
 * DTO de SAÍDA de Ocorrência — o que a API devolve.
 *
 * Devolve ids + nomes de exibição (aluno, professor, turma)
 * pra não precisar de queries extras no frontend.
 */
public record OcorrenciaResponseDTO(
        Long id,
        LocalDate data,
        TipoOcorrencia tipo,
        String descricao,
        Long matriculaId,
        String alunoNome,    // ex: "João Silva" — via matricula
        String turmaNome,    // ex: "1º Ano Manhã A" — via matricula
        Long professorId,
        String professorNome // ex: "Maria Souza" — quem registrou
) {

    /**
     * Construtor de conveniência: converte a entidade direto pro DTO.
     *
     * ATENÇÃO: acessa matricula.getAluno().getNome(),
     * matricula.getTurma().getNome() e professor.getNome() — deve ser
     * chamado DENTRO de uma transação (@Transactional), senão
     * LazyInitializationException.
     */
    public OcorrenciaResponseDTO(Ocorrencia ocorrencia) {
        this(
                ocorrencia.getId(),
                ocorrencia.getData(),
                ocorrencia.getTipo(),
                ocorrencia.getDescricao(),
                ocorrencia.getMatricula().getId(),
                ocorrencia.getMatricula().getAluno().getNome(),
                ocorrencia.getMatricula().getTurma().getNome(),
                ocorrencia.getProfessor().getId(),
                ocorrencia.getProfessor().getNome()
        );
    }
}
