package com.monitoramento.escolar.projeto.instituto.turma.dto;

import com.monitoramento.escolar.projeto.instituto.estrutura.turno.Turno;
import com.monitoramento.escolar.projeto.instituto.turma.model.Turma;

/**
 * DTO de SAÍDA de Turma — o que a API devolve.
 *
 * Em vez de devolver a entidade inteira (com objetos Serie/AnoLetivo
 * aninhados e risco de lazy loading), devolvemos só os dados úteis:
 * ids + nomes de exibição.
 *
 * O construtor que recebe Turma facilita a conversão no mapper/service.
 */
public record TurmaResponseDTO(
        Long id,
        String nome,
        Turno turno,
        Long serieId,
        String serieNome,      // ex: "1º Ano" — pra exibir sem nova query
        Long anoLetivoId,
        String anoLetivoAno    // ex: "2026"
) {

    /**
     * Construtor de conveniência: converte a entidade direto pro DTO.
     *
     * ATENÇÃO: acessa serie.getNome() e anoLetivo.getAno() — por isso
     * deve ser chamado DENTRO de uma transação (@Transactional),
     * senão dá LazyInitializationException.
     */
    public TurmaResponseDTO(Turma turma) {
        this(
                turma.getId(),
                turma.getNome(),
                turma.getTurno(),
                turma.getSerie().getId(),
                turma.getSerie().getNome(),
                turma.getAnoLetivo().getId(),
                turma.getAnoLetivo().getAno()
        );
    }
}
