package com.monitoramento.escolar.projeto.instituto.responsavel.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO de ENTRADA para criar/atualizar um Responsável.
 *
 * CAMPOS:
 * - nome      -> obrigatório
 * - cpf       -> opcional mas único quando informado
 * - telefone  -> obrigatório (contato principal)
 * - email     -> opcional
 */
public record ResponsavelRequestDTO(

        @NotBlank(message = "Nome do responsável é obrigatório")
        String nome,

        String cpf,

        @NotBlank(message = "Telefone é obrigatório")
        String telefone,

        String email
) {
}
