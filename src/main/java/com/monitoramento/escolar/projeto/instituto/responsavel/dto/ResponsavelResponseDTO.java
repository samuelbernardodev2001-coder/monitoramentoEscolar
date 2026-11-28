package com.monitoramento.escolar.projeto.instituto.responsavel.dto;

import com.monitoramento.escolar.projeto.instituto.responsavel.model.Responsavel;

/**
 * DTO de SAÍDA de Responsável — o que a API devolve.
 *
 * Responsavel não tem relacionamentos diretos (o vínculo com aluno
 * fica em AlunoResponsavel), então o DTO é praticamente igual à entidade.
 */
public record ResponsavelResponseDTO(
        Long id,
        String nome,
        String cpf,
        String telefone,
        String email
) {

    /** Construtor de conveniência: converte a entidade direto pro DTO. */
    public ResponsavelResponseDTO(Responsavel responsavel) {
        this(
                responsavel.getId(),
                responsavel.getNome(),
                responsavel.getCpf(),
                responsavel.getTelefone(),
                responsavel.getEmail()
        );
    }
}
