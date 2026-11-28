package com.monitoramento.escolar.projeto.instituto.estrutura.curso.dto;

import com.monitoramento.escolar.projeto.instituto.estrutura.curso.model.Curso; // Entidade Curso — usada pra vincular a série ao curso
import jakarta.validation.constraints.NotBlank; // Validação: string não pode ser vazia/nula/só espaços
import jakarta.validation.constraints.NotNull;  // Validação: objeto não pode ser null

/**
 * DTO de ENTRADA (Request) para criar/atualizar uma Série.
 *
 * ATENÇÃO — DECISÃO DE DESIGN:
 * O campo 'curso' é do tipo ENTIDADE Curso, não um ID.
 * Isso significa que quem chama esse DTO (o service) precisa:
 *   1. Receber o cursoId do cliente (JSON)
 *   2. Buscar o Curso no banco via CursoRepository
 *   3. Montar esse DTO com o objeto Curso já carregado
 *
 * POR QUE NÃO Long cursoId DIRETO NO DTO?
 * - Alternativa comum: campo 'Long cursoId' e o service busca o Curso.
 * - Aqui foi escolhido carregar a entidade — funciona, mas exige que o
 *   controller/service faça a busca ANTES de montar o DTO.
 * - O mapper usa dto.curso() direto pra setar na Serie.
 */
public record SerieRequestDTO(

        @NotBlank(message = "Nome da série é obrigatório")
        String nome,

        /**
         * Curso ao qual a série pertence. OBRIGATÓRIO.
         * @NotNull garante que não venha null.
         * O service deve popular esse campo com a entidade Curso buscada no banco.
         */
        @NotNull(message = "Curso é obrigatório")
        Curso curso
) {
}
