package com.monitoramento.escolar.projeto.instituto.professor.mapper;

import com.monitoramento.escolar.projeto.instituto.disciplina.model.TurmaDisciplina;
import com.monitoramento.escolar.projeto.instituto.professor.dto.ProfessorDisciplinaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.professor.dto.ProfessorDisciplinaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.professor.model.Professor;
import com.monitoramento.escolar.projeto.instituto.professor.model.ProfessorDisciplina;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper de ProfessorDisciplina — converte entre DTOs e a entidade.
 *
 * @Component -> Spring gerencia como bean, pode ser injetado.
 *
 * Como o DTO tem IDs (professorId, turmaDisciplinaId), o toEntity
 * recebe as entidades Professor e TurmaDisciplina já buscadas pelo service.
 */
@Component
public class ProfessorDisciplinaMapper {

    /** DTO + entidades -> novo vínculo ProfessorDisciplina (sem id). */
    public ProfessorDisciplina toEntity(ProfessorDisciplinaRequestDTO dto,
                                        Professor professor, TurmaDisciplina turmaDisciplina) {
        return ProfessorDisciplina.builder()
                .professor(professor)
                .turmaDisciplina(turmaDisciplina)
                .build();
    }

    /** Entidade -> DTO de resposta. */
    public ProfessorDisciplinaResponseDTO toResponse(ProfessorDisciplina vinculo) {
        return new ProfessorDisciplinaResponseDTO(vinculo);
    }

    /** Lista de entidades -> lista de DTOs. */
    public List<ProfessorDisciplinaResponseDTO> toResponseList(List<ProfessorDisciplina> vinculos) {
        return vinculos.stream().map(this::toResponse).toList();
    }
}
