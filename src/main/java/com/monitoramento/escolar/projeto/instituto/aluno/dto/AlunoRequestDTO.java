package com.monitoramento.escolar.projeto.instituto.aluno.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

/**
 * DTO de ENTRADA para criar/atualizar um Aluno.
 *
 * CAMPOS:
 * - nome            -> obrigatório
 * - dataNascimento  -> opcional (mas recomendado)
 * - cpf             -> opcional (aluno menor pode não ter)
 * - email           -> opcional
 * - telefone        -> opcional
 */
public record AlunoRequestDTO(

        @NotBlank(message = "Nome do aluno é obrigatório")
        String nome,

        LocalDate dataNascimento,
        String cpf,
        String email,
        String telefone
) {
}
