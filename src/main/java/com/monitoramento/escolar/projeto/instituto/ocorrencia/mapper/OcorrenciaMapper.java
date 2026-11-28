package com.monitoramento.escolar.projeto.instituto.ocorrencia.mapper;

import com.monitoramento.escolar.projeto.instituto.matricula.model.Matricula;
import com.monitoramento.escolar.projeto.instituto.ocorrencia.dto.OcorrenciaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.ocorrencia.dto.OcorrenciaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.ocorrencia.model.Ocorrencia;
import com.monitoramento.escolar.projeto.instituto.professor.model.Professor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper de Ocorrencia — converte entre DTOs e a entidade.
 *
 * @Component -> Spring gerencia como bean, pode ser injetado.
 *
 * Como o DTO tem matriculaId + professorId, o toEntity recebe as
 * entidades Matricula e Professor já buscadas pelo service.
 */
@Component
public class OcorrenciaMapper {

    /** DTO + entidades -> nova Ocorrencia (sem id). */
    public Ocorrencia toEntity(OcorrenciaRequestDTO dto, Matricula matricula, Professor professor) {
        return Ocorrencia.builder()
                .data(dto.data())
                .descricao(dto.descricao())
                .tipo(dto.tipo())
                .matricula(matricula)
                .professor(professor)
                .build();
    }

    /** Atualiza uma Ocorrencia existente com os dados do DTO. */
    public void updateEntity(Ocorrencia ocorrencia, OcorrenciaRequestDTO dto,
                             Matricula matricula, Professor professor) {
        ocorrencia.setData(dto.data());
        ocorrencia.setDescricao(dto.descricao());
        ocorrencia.setTipo(dto.tipo());
        ocorrencia.setMatricula(matricula);
        ocorrencia.setProfessor(professor);
    }

    /** Entidade -> DTO de resposta. */
    public OcorrenciaResponseDTO toResponse(Ocorrencia ocorrencia) {
        return new OcorrenciaResponseDTO(ocorrencia);
    }

    /** Lista de entidades -> lista de DTOs. */
    public List<OcorrenciaResponseDTO> toResponseList(List<Ocorrencia> ocorrencias) {
        return ocorrencias.stream().map(this::toResponse).toList();
    }
}
