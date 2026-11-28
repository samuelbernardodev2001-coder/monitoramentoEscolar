package com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.mapper;

import com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.dto.AnoLetivoRequestDTO;
import com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.dto.AnoLetivoResponseDTO;
import com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.model.AnoLetivo;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper da entidade AnoLetivo.
 *
 * Converte entre DTO <-> Entity nos dois sentidos:
 * - toEntity / updateEntity: DTO Request -> Entity (entrada -> banco)
 * - toResponse / toResponseList: Entity -> DTO Response (banco -> saída)
 *
 * @Component -> o Spring registra como bean e injeta nos services.
 */
@Component
public class AnoLetivoMapper {

    /**
     * DTO de entrada -> nova entidade (criação).
     * QUEM CHAMA? -> AnoLetivoServiceImpl.criar (dentro do repository.save).
     * Cria objeto vazio e copia os 4 campos do DTO. id fica null (banco gera).
     */
    public AnoLetivo toEntity(AnoLetivoRequestDTO dto) {
        AnoLetivo anoLetivo = new AnoLetivo();
        anoLetivo.setAno(dto.ano());
        anoLetivo.setDataInicio(dto.dataInicio());
        anoLetivo.setDataFim(dto.dataFim());
        anoLetivo.setAtivo(dto.ativo());
        return anoLetivo;
    }

    /**
     * Atualiza uma entidade existente com os dados do DTO.
     * QUEM CHAMA? -> AnoLetivoServiceImpl.atualizar.
     * Recebe a entidade já carregada do banco e sobrescreve os campos.
     * Diferente do toEntity: NÃO cria objeto novo, preserva o id.
     */
    public void updateEntity(AnoLetivo anoLetivo, AnoLetivoRequestDTO dto) {
        anoLetivo.setAno(dto.ano());
        anoLetivo.setDataInicio(dto.dataInicio());
        anoLetivo.setDataFim(dto.dataFim());
        anoLetivo.setAtivo(dto.ativo());
    }

    /**
     * Entity -> DTO de resposta.
     * QUEM CHAMA? -> Todos os métodos do service que retornam dados.
     * Delega pro construtor AnoLetivoResponseDTO(AnoLetivo).
     */
    public AnoLetivoResponseDTO toResponse(AnoLetivo anoLetivo) {
        return new AnoLetivoResponseDTO(anoLetivo);
    }

    /**
     * Converte LISTA de entidades -> lista de DTOs.
     * QUEM CHAMA? -> AnoLetivoServiceImpl.listar.
     * stream() + map(this::toResponse) + toList().
     */
    public List<AnoLetivoResponseDTO> toResponseList(List<AnoLetivo> lista) {
        return lista.stream()
                .map(this::toResponse)
                .toList();
    }
}
