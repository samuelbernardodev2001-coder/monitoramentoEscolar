package com.monitoramento.escolar.projeto.instituto.relatorio.mapper;

import com.monitoramento.escolar.projeto.instituto.aluno.model.Aluno;
import com.monitoramento.escolar.projeto.instituto.professor.model.Professor;
import com.monitoramento.escolar.projeto.instituto.relatorio.dto.RelatorioRequestDTO;
import com.monitoramento.escolar.projeto.instituto.relatorio.dto.RelatorioResponseDTO;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.Relatorio;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.SolicitacaoRelatorio;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.StatusRelatorio;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Mapper de Relatorio — converte entre DTOs e a entidade.
 *
 * @Component -> Spring gerencia como bean, pode ser injetado.
 *
 * Como o DTO tem IDs (alunoId, professorId, solicitacaoId), o toEntity
 * recebe as entidades já buscadas pelo service como parâmetros extras.
 * professorId e solicitacaoId são opcionais (podem ser null).
 */
@Component
public class RelatorioMapper {

    /**
     * DTO + entidades -> novo Relatorio (sem id).
     *
     * Regras automáticas:
     * - dataGeracao = hoje
     * - status = RASCUNHO se não informado
     * - dataEnvio = agora se status for ENVIADO, senão null
     */
    public Relatorio toEntity(RelatorioRequestDTO dto, Aluno aluno,
                              Professor professor, SolicitacaoRelatorio solicitacao) {
        StatusRelatorio status = dto.status() != null ? dto.status() : StatusRelatorio.RASCUNHO;

        return Relatorio.builder()
                .titulo(dto.titulo())
                .tipo(dto.tipo())
                .status(status)
                .conteudo(dto.conteudo())
                .dataGeracao(LocalDate.now())
                .dataEnvio(status == StatusRelatorio.ENVIADO ? LocalDateTime.now() : null)
                .aluno(aluno)
                .professor(professor)       // pode ser null (relatório do sistema)
                .solicitacao(solicitacao)   // pode ser null (iniciativa do professor)
                .build();
    }

    /**
     * Atualiza um Relatorio existente com os dados do DTO.
     * Recebe as entidades já resolvidas pelo service.
     */
    public void updateEntity(Relatorio relatorio, RelatorioRequestDTO dto,
                             Aluno aluno, Professor professor, SolicitacaoRelatorio solicitacao) {
        StatusRelatorio status = dto.status() != null ? dto.status() : relatorio.getStatus();

        relatorio.setTitulo(dto.titulo());
        relatorio.setTipo(dto.tipo());
        relatorio.setStatus(status);
        relatorio.setConteudo(dto.conteudo());
        relatorio.setAluno(aluno);
        relatorio.setProfessor(professor);
        relatorio.setSolicitacao(solicitacao);

        // Se mudou pra ENVIADO e ainda não tinha dataEnvio, marca agora
        if (status == StatusRelatorio.ENVIADO && relatorio.getDataEnvio() == null) {
            relatorio.setDataEnvio(LocalDateTime.now());
        }
    }

    /** Entidade -> DTO de resposta. */
    public RelatorioResponseDTO toResponse(Relatorio relatorio) {
        return new RelatorioResponseDTO(relatorio);
    }

    /** Lista de entidades -> lista de DTOs. */
    public List<RelatorioResponseDTO> toResponseList(List<Relatorio> relatorios) {
        return relatorios.stream().map(this::toResponse).toList();
    }
}
