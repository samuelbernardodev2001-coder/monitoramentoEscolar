package com.monitoramento.escolar.projeto.instituto.responsavel.mapper;

import com.monitoramento.escolar.projeto.instituto.aluno.model.Aluno;
import com.monitoramento.escolar.projeto.instituto.responsavel.dto.AlunoResponsavelRequestDTO;
import com.monitoramento.escolar.projeto.instituto.responsavel.dto.AlunoResponsavelResponseDTO;
import com.monitoramento.escolar.projeto.instituto.responsavel.model.AlunoResponsavel;
import com.monitoramento.escolar.projeto.instituto.responsavel.model.Responsavel;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper de AlunoResponsavel — converte entre DTOs e a entidade.
 *
 * @Component -> Spring gerencia como bean, pode ser injetado.
 *
 * Como o DTO tem IDs (alunoId, responsavelId), o toEntity recebe as
 * entidades Aluno e Responsavel já buscadas pelo service.
 */
@Component
public class AlunoResponsavelMapper {

    /** DTO + entidades -> novo vínculo AlunoResponsavel (sem id). */
    public AlunoResponsavel toEntity(AlunoResponsavelRequestDTO dto, Aluno aluno, Responsavel responsavel) {
        return AlunoResponsavel.builder()
                .parentesco(dto.parentesco())
                .aluno(aluno)
                .responsavel(responsavel)
                .build();
    }

    /** Entidade -> DTO de resposta. */
    public AlunoResponsavelResponseDTO toResponse(AlunoResponsavel vinculo) {
        return new AlunoResponsavelResponseDTO(vinculo);
    }

    /** Lista de entidades -> lista de DTOs. */
    public List<AlunoResponsavelResponseDTO> toResponseList(List<AlunoResponsavel> vinculos) {
        return vinculos.stream().map(this::toResponse).toList();
    }
}
