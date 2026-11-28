package com.monitoramento.escolar.projeto.instituto.estrutura.curso.dto;

import com.monitoramento.escolar.projeto.instituto.estrutura.curso.model.Serie; // Entidade Serie pro construtor de conversão

/**
 * DTO de SAÍDA (Response) para devolver uma Série pro cliente.
 *
 * Contém só o essencial: id e nome.
 * NÃO inclui o campo 'curso' pra evitar:
 * - Loop infinito no JSON (Serie -> Curso -> Series -> Serie -> ...)
 * - Expor dados do curso quando o cliente só pediu a série
 *
 * Usado dentro de CursoResponseDTO pra listar as séries do curso.
 */
public record SerieResponseDTO(
        Long id,    // ID da série, gerado pelo banco
        String nome // Nome da série ("1º Ano", "2º Ano"...)
) {

    /**
     * Construtor de conveniência: converte ENTIDADE Serie -> DTO.
     * Chamado por CursoResponseDTO (map(SerieResponseDTO::new)) e pelo SerieMapper.
     */
    public SerieResponseDTO(Serie serie) {
        this(serie.getId(), serie.getNome());
    }
}
