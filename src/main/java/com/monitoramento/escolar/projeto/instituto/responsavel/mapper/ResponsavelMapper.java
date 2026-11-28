package com.monitoramento.escolar.projeto.instituto.responsavel.mapper;

import com.monitoramento.escolar.projeto.instituto.responsavel.dto.ResponsavelRequestDTO;
import com.monitoramento.escolar.projeto.instituto.responsavel.dto.ResponsavelResponseDTO;
import com.monitoramento.escolar.projeto.instituto.responsavel.model.Responsavel;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper de Responsavel — converte entre DTOs e a entidade.
 *
 * @Component -> Spring gerencia como bean, pode ser injetado.
 *
 * Responsavel não tem relacionamentos, então o mapper é direto:
 * DTO -> Entity e Entity -> DTO, sem parâmetros extras.
 */
@Component
public class ResponsavelMapper {

    /** DTO -> nova entidade Responsavel (ainda sem id). */
    public Responsavel toEntity(ResponsavelRequestDTO dto) {
        return Responsavel.builder()
                .nome(dto.nome())
                .cpf(dto.cpf())
                .telefone(dto.telefone())
                .email(dto.email())
                .build();
    }

    /** Atualiza uma entidade existente com os dados do DTO. */
    public void updateEntity(Responsavel responsavel, ResponsavelRequestDTO dto) {
        responsavel.setNome(dto.nome());
        responsavel.setCpf(dto.cpf());
        responsavel.setTelefone(dto.telefone());
        responsavel.setEmail(dto.email());
    }

    /** Entidade -> DTO de resposta. */
    public ResponsavelResponseDTO toResponse(Responsavel responsavel) {
        return new ResponsavelResponseDTO(responsavel);
    }

    /** Lista de entidades -> lista de DTOs. */
    public List<ResponsavelResponseDTO> toResponseList(List<Responsavel> responsaveis) {
        return responsaveis.stream().map(this::toResponse).toList();
    }
}
