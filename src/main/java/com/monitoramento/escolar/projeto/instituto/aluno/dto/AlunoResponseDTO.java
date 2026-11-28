package com.monitoramento.escolar.projeto.instituto.aluno.dto;

import com.monitoramento.escolar.projeto.instituto.aluno.model.Aluno;

import java.time.LocalDate;

/**
 * DTO de SAÍDA de Aluno — o que a API devolve.
 *
 * Como Aluno não tem relacionamentos, o DTO é praticamente
 * igual à entidade — mas ainda assim usamos DTO pra não vazar
 * a entidade JPA pra camada web.
 */
public record AlunoResponseDTO(
        Long id,
        String nome,
        LocalDate dataNascimento,
        String cpf,
        String email,
        String telefone
) {

    /** Construtor de conveniência: converte a entidade direto pro DTO. */
    public AlunoResponseDTO(Aluno aluno) {
        this(
                aluno.getId(),
                aluno.getNome(),
                aluno.getDataNascimento(),
                aluno.getCpf(),
                aluno.getEmail(),
                aluno.getTelefone()
        );
    }
}
