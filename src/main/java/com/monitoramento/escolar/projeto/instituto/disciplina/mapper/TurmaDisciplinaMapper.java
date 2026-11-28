package com.monitoramento.escolar.projeto.instituto.disciplina.mapper;

import com.monitoramento.escolar.projeto.instituto.disciplina.dto.TurmaDisciplinaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.disciplina.dto.TurmaDisciplinaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.disciplina.model.Disciplina;
import com.monitoramento.escolar.projeto.instituto.disciplina.model.TurmaDisciplina;
import com.monitoramento.escolar.projeto.instituto.turma.model.Turma;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper de TurmaDisciplina — converte entre DTOs e a entidade.
 *
 * @Component -> Spring gerencia como bean, pode ser injetado.
 *
 * Como o DTO tem IDs (turmaId, disciplinaId), o toEntity recebe
 * as entidades Turma e Disciplina já buscadas pelo service.
 */
@Component
public class TurmaDisciplinaMapper {

    /**
     * DTO + entidades -> novo vínculo TurmaDisciplina (ainda sem id).
     * Chamado pelo service ANTES do repository.save().
     */
    public TurmaDisciplina toEntity(TurmaDisciplinaRequestDTO dto, Turma turma, Disciplina disciplina) {
        return TurmaDisciplina.builder() // Lombok @Builder monta o objeto
                .turma(turma)           // vínculo com a turma
                .disciplina(disciplina) // vínculo com a disciplina
                .build();
    }

    /** Entidade -> DTO de resposta. */
    public TurmaDisciplinaResponseDTO toResponse(TurmaDisciplina vinculo) {
        return new TurmaDisciplinaResponseDTO(vinculo); // usa o construtor do record
    }

    /** Lista de entidades -> lista de DTOs. */
    public List<TurmaDisciplinaResponseDTO> toResponseList(List<TurmaDisciplina> vinculos) {
        return vinculos.stream().map(this::toResponse).toList();
    }
}
