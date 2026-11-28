package com.monitoramento.escolar.projeto.instituto.turma.mapper;

import com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.model.AnoLetivo;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.model.Serie;
import com.monitoramento.escolar.projeto.instituto.turma.dto.TurmaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.turma.dto.TurmaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.turma.model.Turma;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper de Turma — converte entre DTOs e a entidade.
 *
 * @Component -> Spring gerencia como bean, pode ser injetado.
 *
 * DIFERENÇA dos outros mappers:
 * - TurmaRequestDTO tem IDs (serieId, anoLetivoId), não entidades.
 * - Então toEntity/updateEntity recebem as entidades Serie e AnoLetivo
 *   já buscadas pelo service como parâmetros extras.
 */
@Component
public class TurmaMapper {

    /**
     * DTO + entidades relacionadas -> nova Turma (ainda sem id).
     * Chamado pelo service ANTES do repository.save().
     */
    public Turma toEntity(TurmaRequestDTO dto, Serie serie, AnoLetivo anoLetivo) {
        return Turma.builder() // Lombok @Builder monta o objeto
                .nome(dto.nome())
                .turno(dto.turno())
                .serie(serie)       // vínculo com a série
                .anoLetivo(anoLetivo) // vínculo com o ano letivo
                .build();
    }

    /**
     * Atualiza uma Turma existente com os dados do DTO.
     * Recebe as entidades já resolvidas pelo service.
     */
    public void updateEntity(Turma turma, TurmaRequestDTO dto, Serie serie, AnoLetivo anoLetivo) {
        turma.setNome(dto.nome());
        turma.setTurno(dto.turno());
        turma.setSerie(serie);
        turma.setAnoLetivo(anoLetivo);
    }

    /** Entidade -> DTO de resposta. */
    public TurmaResponseDTO toResponse(Turma turma) {
        return new TurmaResponseDTO(turma); // usa o construtor do record
    }

    /** Lista de entidades -> lista de DTOs. */
    public List<TurmaResponseDTO> toResponseList(List<Turma> turmas) {
        return turmas.stream().map(this::toResponse).toList();
    }
}
