package com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.dto;

import jakarta.validation.constraints.NotBlank; // Validação: string não pode ser vazia/nula/só espaços
import jakarta.validation.constraints.NotNull;  // Validação: campo não pode ser null

import java.time.LocalDate; // Datas do período letivo

/**
 * DTO de ENTRADA (Request) pra criar/atualizar um Ano Letivo.
 *
 * POR QUE RECORD? -> Imutável, ideal pra dados de entrada.
 * POR QUE DTO?    -> O cliente envia JSON; esse record é o molde que o
 *                    Spring usa pra converter o JSON em objeto Java.
 *                    Protege a entidade de receber campos indesejados.
 */
public record AnoLetivoRequestDTO(

        /**
         * Identificador do ano. Ex: "2025".
         * @NotBlank -> obrigatório, não aceita "" ou "   ".
         * A unicidade é garantida no banco (@Column unique) e validada no service.
         */
        @NotBlank(message = "Campo 'ano' é obrigatório")
        String ano,

        /**
         * Data de início do ano letivo.
         * @NotNull -> obrigatório (mas pode ser qualquer data válida).
         */
        @NotNull(message = "Campo 'dataInicio' é obrigatório")
        LocalDate dataInicio,

        /**
         * Data de fim do ano letivo.
         * @NotNull -> obrigatório.
         * A regra "dataFim > dataInicio" é validada no service (validarDatas).
         */
        @NotNull(message = "Campo 'dataFim' é obrigatório")
        LocalDate dataFim,

        /**
         * Se o ano letivo está ativo.
         * @NotNull -> obrigatório (boolean primitivo nunca é null,
         *            mas a anotação documenta a intenção).
         * Se true, o service desativa os outros anos ativos.
         */
        @NotNull(message = "Campo 'ativo' é obrigatório")
        boolean ativo
) {
}
