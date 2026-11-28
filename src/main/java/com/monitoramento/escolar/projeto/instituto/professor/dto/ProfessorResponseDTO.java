package com.monitoramento.escolar.projeto.instituto.professor.dto;

import com.monitoramento.escolar.projeto.instituto.professor.model.Professor;

/**
 * DTO de SAÍDA de Professor — o que a API devolve.
 *
 * Como Professor não tem relacionamentos, o DTO é praticamente
 * igual à entidade — mas ainda assim usamos DTO pra não vazar
 * a entidade JPA pra camada web.
 */
public record ProfessorResponseDTO(
        Long id,
        String nome,
        String formacao,
        String cpf,
        String email,
        String telefone
) {

    /** Construtor de conveniência: converte a entidade direto pro DTO. */
    public ProfessorResponseDTO(Professor professor) {
        this(
                professor.getId(),
                professor.getNome(),
                professor.getFormacao(),
                professor.getCpf(),
                professor.getEmail(),
                professor.getTelefone()
        );
    }
}
