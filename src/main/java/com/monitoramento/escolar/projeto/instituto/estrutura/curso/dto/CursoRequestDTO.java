package com.monitoramento.escolar.projeto.instituto.estrutura.curso.dto;

import jakarta.validation.constraints.NotBlank; // Anotação de validação: rejeita strings vazias, nulas ou só com espaços

/**
 * DTO de ENTRADA (Request) para criar/atualizar um Curso.
 *
 * POR QUE DTO?
 * - O cliente (frontend/Postman) envia JSON. Esse record é o "molde" que o Spring
 *   usa pra converter o JSON em objeto Java automaticamente.
 * - Se usássemos a entidade Curso direto, o cliente poderia enviar campos que não
 *   queremos (ex: id, series) e bagunçar o banco.
 *
 * POR QUE RECORD?
 * - Record é uma classe imutável: campos são private final, sem setters.
 * - Perfeito pra DTO: dados de entrada não devem ser alterados depois de criados.
 * - Acessamos os campos com dto.nome() em vez de dto.getNome().
 */
public record CursoRequestDTO(

        /**
         * Nome do curso. OBRIGATÓRIO.
         * @NotBlank valida no backend: se vier null, "" ou "   ", o Spring retorna
         * erro 400 automaticamente (desde que o controller use @Valid).
         */
        @NotBlank(message = "Nome Do Curso Obrigatorio ")
        String nome,

        /**
         * Descrição do curso. OPCIONAL — pode vir null ou vazio.
         * Não tem anotação de validação, então qualquer valor é aceito.
         */
        String descricao
) {
    // Record não precisa de corpo — o construtor, getters e equals são gerados automaticamente
}
