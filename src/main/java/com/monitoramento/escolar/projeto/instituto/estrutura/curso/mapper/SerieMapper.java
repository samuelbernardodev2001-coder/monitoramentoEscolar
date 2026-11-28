package com.monitoramento.escolar.projeto.instituto.estrutura.curso.mapper;

import com.monitoramento.escolar.projeto.instituto.estrutura.curso.dto.SerieRequestDTO;  // DTO de entrada
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.dto.SerieResponseDTO; // DTO de saída
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.model.Serie;          // Entidade JPA
import org.springframework.stereotype.Component; // Registra como bean Spring (injetável nos services)

import java.util.List; // Conversão de listas

/**
 * Mapper da entidade Serie.
 *
 * Mesma responsabilidade do CursoMapper, mas pra Série:
 * converte DTO <-> Entity nos dois sentidos.
 *
 * DIFERENÇA em relação ao CursoMapper:
 * - SerieRequestDTO carrega o objeto Curso inteiro (não só nome).
 * - toEntity usa dto.curso() direto — o service já deve ter buscado
 *   o Curso no banco e montado o DTO com ele.
 */
@Component
public class SerieMapper {

    /**
     * Converte SerieRequestDTO -> nova entidade Serie.
     * QUEM CHAMA? -> SerieService, na criação de série (POST).
     * serie.setCurso(dto.curso()) é o passo que "dá dono" à série:
     * sem isso a FK curso_id ficaria null no banco.
     */
    public Serie toEntity(SerieRequestDTO dto) {
        Serie serie = new Serie();          // Nova entidade vazia
        serie.setNome(dto.nome());          // Copia nome
        serie.setCurso(dto.curso());        // Vincula ao curso (vem pronto no DTO)
        return serie;                       // Pronta pra repository.save()
    }

    /**
     * Atualiza Serie existente com dados do DTO.
     * QUEM CHAMA? -> SerieService, na atualização (PUT/PATCH).
     * Recebe a entidade já carregada do banco e sobrescreve os campos
     * do request. setCurso permite "mover" a série de curso.
     */
    public void updateEntity(Serie serie, SerieRequestDTO dto) {
        serie.setNome(dto.nome());      // Atualiza nome
        serie.setCurso(dto.curso());    // Atualiza vínculo com curso
    }

    /**
     * Converte entidade Serie -> SerieResponseDTO.
     * QUEM CHAMA? -> SerieService e CursoResponseDTO (indiretamente).
     * Delega pro construtor SerieResponseDTO(Serie).
     */
    public SerieResponseDTO toResponse(Serie serie) {
        return new SerieResponseDTO(serie); // Construtor do DTO faz a cópia
    }

    /**
     * Converte lista de entidades Serie -> lista de DTOs.
     * QUEM CHAMA? -> SerieService, ao listar séries de um curso.
     * Mesmo padrão: stream() + map(this::toResponse) + toList().
     */
    public List<SerieResponseDTO> toResponseList(List<Serie> lista) {
        return lista.stream()
                .map(this::toResponse)  // Converte cada Serie
                .toList();              // Junta numa lista
    }
}
