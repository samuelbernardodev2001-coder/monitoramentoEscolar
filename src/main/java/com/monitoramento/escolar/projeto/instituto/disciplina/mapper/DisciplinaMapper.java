package com.monitoramento.escolar.projeto.instituto.disciplina.mapper;

import com.monitoramento.escolar.projeto.instituto.disciplina.dto.DisciplinaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.disciplina.dto.DisciplinaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.disciplina.model.Disciplina;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.model.Serie;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper de Disciplina — converte entre DTOs e a entidade.
 *
 * @Component -> Spring gerencia como bean, pode ser injetado.
 *
 * DIFERENÇA dos outros mappers:
 * - DisciplinaRequestDTO tem serieId (Long), não a entidade Serie.
 * - Então toEntity/updateEntity recebem a Serie já buscada pelo
 *   service como parâmetro extra.
 */
@Component
public class DisciplinaMapper {

    /**
     * DTO + entidade Serie -> nova Disciplina (ainda sem id).
     * Chamado pelo service ANTES do repository.save().
     */
    public Disciplina toEntity(DisciplinaRequestDTO dto, Serie serie) {
        return Disciplina.builder() // Lombok @Builder monta o objeto
                .nome(dto.nome())
                .descricao(dto.descricao())
                .serie(serie) // vínculo com a série
                .build();
    }

    /**
     * Atualiza uma Disciplina existente com os dados do DTO.
     * Recebe a Serie já resolvida pelo service.
     */
    public void updateEntity(Disciplina disciplina, DisciplinaRequestDTO dto, Serie serie) {
        disciplina.setNome(dto.nome());
        disciplina.setDescricao(dto.descricao());
        disciplina.setSerie(serie);
    }

    /** Entidade -> DTO de resposta. */
    public DisciplinaResponseDTO toResponse(Disciplina disciplina) {
        return new DisciplinaResponseDTO(disciplina); // usa o construtor do record
    }

    /** Lista de entidades -> lista de DTOs. */
    public List<DisciplinaResponseDTO> toResponseList(List<Disciplina> disciplinas) {
        return disciplinas.stream().map(this::toResponse).toList();
    }
}
