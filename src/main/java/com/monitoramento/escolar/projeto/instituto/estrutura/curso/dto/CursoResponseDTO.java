package com.monitoramento.escolar.projeto.instituto.estrutura.curso.dto;

import com.monitoramento.escolar.projeto.instituto.estrutura.curso.model.Curso; // Importa a entidade pra usar no construtor de conversão

import java.util.List; // Lista de séries no response

/**
 * DTO de SAÍDA (Response) para devolver um Curso pro cliente.
 *
 * POR QUE SEPARAR REQUEST DE RESPONSE?
 * - Request não tem id (cliente não escolhe o id, o banco gera).
 * - Response TEM id e pode ter dados calculados/juntados (aqui: lista de séries).
 * - Se devolvêssemos a entidade Curso direto, o JSON incluiria campos internos
 *   e poderia causar loops infinitos (Curso -> Serie -> Curso -> ...).
 */
public record CursoResponseDTO(
        Long id,                    // ID gerado pelo banco — só existe depois de salvar
        String nome,                // Nome do curso
        String descricao,           // Descrição do curso
        List<SerieResponseDTO> series // Séries do curso já convertidas pra DTO (evita expor a entidade Serie)
) {

    /**
     * Construtor de conveniência: converte uma ENTIDADE Curso em DTO de resposta.
     *
     * QUEM CHAMA? -> O mapper (CursoMapper.toResponse) ou o service.
     * POR QUE EXISTE? -> Centraliza a conversão entity->DTO num lugar só,
     *                     em vez de repetir esse código em cada service.
     *
     * O que faz:
     * - this(...) chama o construtor principal do record, passando os 4 campos.
     * - curso.getSeries().stream() pega a lista de entidades Serie
     * - .map(SerieResponseDTO::new) converte CADA Serie pro seu DTO
     *   (::new = "use o construtor SerieResponseDTO(Serie)" pra cada item)
     * - .toList() junta tudo numa List<SerieResponseDTO> imutável
     */
    public CursoResponseDTO (Curso curso) {
        this(
                curso.getId(),
                curso.getNome(),
                curso.getDescricao(),
                curso.getSeries().stream().map(SerieResponseDTO::new).toList());
    }
}
