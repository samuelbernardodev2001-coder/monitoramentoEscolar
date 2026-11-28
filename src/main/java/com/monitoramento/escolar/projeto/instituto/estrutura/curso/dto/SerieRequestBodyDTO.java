package com.monitoramento.escolar.projeto.instituto.estrutura.curso.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO de ENTRADA usado pelos endpoints de Série no controller.
 *
 * POR QUE NÃO USAR SerieRequestDTO?
 * - SerieRequestDTO tem campo 'Curso curso' (entidade JPA).
 * - O cliente HTTP não consegue enviar uma entidade no JSON —
 *   ele só conhece IDs.
 * - Então o controller recebe dados "crus" (nome, cursoId) e o
 *   SERVICE monta o SerieRequestDTO internamente com a entidade buscada.
 *
 * CAMPOS:
 * - nome    -> nome da série ("1º Ano", "2º Ano"...)
 * - cursoId -> opcional; usado na atualização pra "mover" a série de curso.
 *              Na criação, o cursoId vem da URL (/cursos/{id}/series).
 */
public record SerieRequestBodyDTO(

        @NotBlank(message = "Nome da série é obrigatório")
        String nome,

        Long cursoId // opcional — só usado no PUT pra trocar de curso
) {
}
