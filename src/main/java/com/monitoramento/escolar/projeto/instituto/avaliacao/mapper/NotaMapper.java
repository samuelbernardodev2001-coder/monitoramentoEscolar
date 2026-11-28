package com.monitoramento.escolar.projeto.instituto.avaliacao.mapper;

import com.monitoramento.escolar.projeto.instituto.avaliacao.dto.NotaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.avaliacao.dto.NotaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.avaliacao.model.Avaliacao;
import com.monitoramento.escolar.projeto.instituto.avaliacao.model.Nota;
import com.monitoramento.escolar.projeto.instituto.matricula.model.Matricula;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper de Nota — converte entre DTOs e a entidade.
 *
 * @Component -> Spring gerencia como bean, pode ser injetado.
 *
 * Como o DTO tem matriculaId + avaliacaoId, o toEntity recebe as
 * entidades Matricula e Avaliacao já buscadas pelo service.
 */
@Component
public class NotaMapper {

    /** DTO + entidades -> nova Nota (sem id). */
    public Nota toEntity(NotaRequestDTO dto, Matricula matricula, Avaliacao avaliacao) {
        return Nota.builder()
                .valor(dto.valor())
                .matricula(matricula)
                .avaliacao(avaliacao)
                .build();
    }

    /** Atualiza uma Nota existente com os dados do DTO. */
    public void updateEntity(Nota nota, NotaRequestDTO dto, Matricula matricula, Avaliacao avaliacao) {
        nota.setValor(dto.valor());
        nota.setMatricula(matricula);
        nota.setAvaliacao(avaliacao);
    }

    /** Entidade -> DTO de resposta. */
    public NotaResponseDTO toResponse(Nota nota) {
        return new NotaResponseDTO(nota);
    }

    /** Lista de entidades -> lista de DTOs. */
    public List<NotaResponseDTO> toResponseList(List<Nota> notas) {
        return notas.stream().map(this::toResponse).toList();
    }
}
