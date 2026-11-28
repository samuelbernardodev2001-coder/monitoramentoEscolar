package com.monitoramento.escolar.projeto.instituto.frequencia.mapper;

import com.monitoramento.escolar.projeto.instituto.frequencia.dto.FrequenciaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.frequencia.dto.FrequenciaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.frequencia.model.Frequencia;
import com.monitoramento.escolar.projeto.instituto.matricula.model.Matricula;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper de Frequencia — converte entre DTOs e a entidade.
 *
 * @Component -> Spring gerencia como bean, pode ser injetado.
 *
 * Como o DTO tem matriculaId (Long), o toEntity recebe a entidade
 * Matricula já buscada pelo service como parâmetro extra.
 */
@Component
public class FrequenciaMapper {

    /**
     * DTO + entidade Matricula -> nova Frequencia (ainda sem id).
     * Chamado pelo service ANTES do repository.save().
     */
    public Frequencia toEntity(FrequenciaRequestDTO dto, Matricula matricula) {
        return Frequencia.builder() // Lombok @Builder monta o objeto
                .data(dto.data())
                .status(dto.status())
                .matricula(matricula) // vínculo com a matrícula
                .build();
    }

    /**
     * Atualiza uma Frequencia existente com os dados do DTO.
     * Recebe a Matricula já resolvida pelo service.
     */
    public void updateEntity(Frequencia frequencia, FrequenciaRequestDTO dto, Matricula matricula) {
        frequencia.setData(dto.data());
        frequencia.setStatus(dto.status());
        frequencia.setMatricula(matricula);
    }

    /** Entidade -> DTO de resposta. */
    public FrequenciaResponseDTO toResponse(Frequencia frequencia) {
        return new FrequenciaResponseDTO(frequencia); // usa o construtor do record
    }

    /** Lista de entidades -> lista de DTOs. */
    public List<FrequenciaResponseDTO> toResponseList(List<Frequencia> frequencias) {
        return frequencias.stream().map(this::toResponse).toList();
    }
}
