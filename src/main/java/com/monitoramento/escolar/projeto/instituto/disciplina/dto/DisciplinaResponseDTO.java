package com.monitoramento.escolar.projeto.instituto.disciplina.dto;

import com.monitoramento.escolar.projeto.instituto.disciplina.model.Disciplina;

/**
 * DTO de SAÍDA de Disciplina — o que a API devolve.
 *
 * Em vez de devolver a entidade com o objeto Serie aninhado
 * (risco de lazy loading), devolvemos ids + nome de exibição.
 */
public record DisciplinaResponseDTO(
        Long id,
        String nome,
        String descricao,
        Long serieId,
        String serieNome // ex: "1º Ano" — pra exibir sem nova query
) {

    /**
     * Construtor de conveniência: converte a entidade direto pro DTO.
     *
     * ATENÇÃO: acessa serie.getNome() — deve ser chamado DENTRO de
     * uma transação (@Transactional), senão LazyInitializationException.
     */
    public DisciplinaResponseDTO(Disciplina disciplina) {
        this(
                disciplina.getId(),
                disciplina.getNome(),
                disciplina.getDescricao(),
                disciplina.getSerie().getId(),
                disciplina.getSerie().getNome()
        );
    }
}
