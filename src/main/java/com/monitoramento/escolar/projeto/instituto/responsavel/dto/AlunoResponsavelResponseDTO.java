package com.monitoramento.escolar.projeto.instituto.responsavel.dto;

import com.monitoramento.escolar.projeto.instituto.responsavel.model.AlunoResponsavel;

/**
 * DTO de SAÍDA do vínculo Aluno-Responsável.
 *
 * Devolve ids + nomes de exibição (aluno, responsável) + parentesco.
 */
public record AlunoResponsavelResponseDTO(
        Long id,
        String parentesco,
        Long alunoId,
        String alunoNome,       // ex: "João Silva"
        Long responsavelId,
        String responsavelNome, // ex: "Maria Souza"
        String responsavelTelefone // contato direto do responsável
) {

    /**
     * Construtor de conveniência: converte a entidade direto pro DTO.
     *
     * ATENÇÃO: acessa aluno.getNome() e responsavel.getNome()/getTelefone()
     * — deve ser chamado DENTRO de uma transação (@Transactional),
     * senão LazyInitializationException.
     */
    public AlunoResponsavelResponseDTO(AlunoResponsavel vinculo) {
        this(
                vinculo.getId(),
                vinculo.getParentesco(),
                vinculo.getAluno().getId(),
                vinculo.getAluno().getNome(),
                vinculo.getResponsavel().getId(),
                vinculo.getResponsavel().getNome(),
                vinculo.getResponsavel().getTelefone()
        );
    }
}
