package com.monitoramento.escolar.projeto.instituto.professor.mapper;

import com.monitoramento.escolar.projeto.instituto.professor.dto.ProfessorRequestDTO;
import com.monitoramento.escolar.projeto.instituto.professor.dto.ProfessorResponseDTO;
import com.monitoramento.escolar.projeto.instituto.professor.model.Professor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper de Professor — converte entre DTOs e a entidade.
 *
 * @Component -> Spring gerencia como bean, pode ser injetado.
 *
 * Como Professor não tem relacionamentos, o mapper é direto:
 * DTO -> Entity e Entity -> DTO, sem parâmetros extras.
 */
@Component
public class ProfessorMapper {

    /** DTO -> nova entidade Professor (ainda sem id). */
    public Professor toEntity(ProfessorRequestDTO dto) {
        return Professor.builder() // Lombok @Builder monta o objeto
                .nome(dto.nome())
                .formacao(dto.formacao())
                .cpf(dto.cpf())
                .email(dto.email())
                .telefone(dto.telefone())
                .build();
    }

    /** Atualiza uma entidade existente com os dados do DTO. */
    public void updateEntity(Professor professor, ProfessorRequestDTO dto) {
        professor.setNome(dto.nome());
        professor.setFormacao(dto.formacao());
        professor.setCpf(dto.cpf());
        professor.setEmail(dto.email());
        professor.setTelefone(dto.telefone());
    }

    /** Entidade -> DTO de resposta. */
    public ProfessorResponseDTO toResponse(Professor professor) {
        return new ProfessorResponseDTO(professor); // usa o construtor do record
    }

    /** Lista de entidades -> lista de DTOs. */
    public List<ProfessorResponseDTO> toResponseList(List<Professor> professores) {
        return professores.stream().map(this::toResponse).toList();
    }
}
