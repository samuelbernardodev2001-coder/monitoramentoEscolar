package com.monitoramento.escolar.projeto.instituto.avaliacao.mapper;

import com.monitoramento.escolar.projeto.instituto.avaliacao.dto.AvaliacaoRequestDTO;
import com.monitoramento.escolar.projeto.instituto.avaliacao.dto.AvaliacaoResponseDTO;
import com.monitoramento.escolar.projeto.instituto.avaliacao.model.Avaliacao;
import com.monitoramento.escolar.projeto.instituto.disciplina.model.TurmaDisciplina;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper de Avaliacao — converte entre DTOs e a entidade.
 *
 * @Component -> Spring gerencia como bean, pode ser injetado.
 *
 * Como o DTO tem turmaDisciplinaId (Long), o toEntity recebe a
 * entidade TurmaDisciplina já buscada pelo service.
 */
@Component
public class AvaliacaoMapper {

    /** DTO + entidade TurmaDisciplina -> nova Avaliacao (sem id). */
    public Avaliacao toEntity(AvaliacaoRequestDTO dto, TurmaDisciplina turmaDisciplina) {
        return Avaliacao.builder()
                .titulo(dto.titulo())
                .tipo(dto.tipo())
                .data(dto.data())
                .peso(dto.peso())
                .turmaDisciplina(turmaDisciplina)
                .build();
    }

    /** Atualiza uma Avaliacao existente com os dados do DTO. */
    public void updateEntity(Avaliacao avaliacao, AvaliacaoRequestDTO dto, TurmaDisciplina turmaDisciplina) {
        avaliacao.setTitulo(dto.titulo());
        avaliacao.setTipo(dto.tipo());
        avaliacao.setData(dto.data());
        avaliacao.setPeso(dto.peso());
        avaliacao.setTurmaDisciplina(turmaDisciplina);
    }

    /** Entidade -> DTO de resposta. */
    public AvaliacaoResponseDTO toResponse(Avaliacao avaliacao) {
        return new AvaliacaoResponseDTO(avaliacao);
    }

    /** Lista de entidades -> lista de DTOs. */
    public List<AvaliacaoResponseDTO> toResponseList(List<Avaliacao> avaliacoes) {
        return avaliacoes.stream().map(this::toResponse).toList();
    }
}
