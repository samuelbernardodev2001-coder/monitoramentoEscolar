package com.monitoramento.escolar.projeto.instituto.professor.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO de ENTRADA para criar/atualizar um Professor.
 *
 * Todos os campos são simples (String) — o cliente manda texto puro.
 * O service valida regras de negócio (CPF duplicado).
 *
 * CAMPOS:
 * - nome      -> obrigatório
 * - formacao  -> opcional
 * - cpf       -> opcional no DTO, mas o service pode exigir
 * - email     -> opcional
 * - telefone  -> opcional
 */
public record ProfessorRequestDTO(

        @NotBlank(message = "Nome do professor é obrigatório")
        String nome,

        String formacao,
        String cpf,
        String email,
        String telefone
) {
}
