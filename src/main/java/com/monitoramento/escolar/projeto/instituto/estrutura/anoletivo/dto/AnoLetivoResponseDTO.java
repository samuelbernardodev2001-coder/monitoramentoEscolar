package com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.dto;

import com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.model.AnoLetivo; // Entidade pro construtor de conversão

import java.time.LocalDate; // Tipo das datas no response

/**
 * DTO de SAÍDA (Response) pra devolver um Ano Letivo pro cliente.
 *
 * Diferença pro Request: aqui TEM id (gerado pelo banco).
 * Os demais campos são os mesmos do request.
 */
public record AnoLetivoResponseDTO(
        Long id,            // ID gerado pelo banco — só existe após salvar
        String ano,         // "2025", "2026"...
        LocalDate dataInicio,
        LocalDate dataFim,
        boolean ativo       // Se é o ano letivo vigente
) {

    /**
     * Construtor de conveniência: converte ENTIDADE AnoLetivo -> DTO.
     *
     * QUEM CHAMA? -> AnoLetivoMapper.toResponse / toResponseList.
     * POR QUE?    -> Centraliza a conversão entity->DTO num lugar só.
     *
     * this(...) chama o construtor principal do record com os 5 campos.
     */
    public AnoLetivoResponseDTO (AnoLetivo anoLetivo){
        this(
                anoLetivo.getId(),
                anoLetivo.getAno(),
                anoLetivo.getDataInicio(),
                anoLetivo.getDataFim(),
                anoLetivo.isAtivo() // Lombok gera isAtivo() pra boolean
        );
    }
}
