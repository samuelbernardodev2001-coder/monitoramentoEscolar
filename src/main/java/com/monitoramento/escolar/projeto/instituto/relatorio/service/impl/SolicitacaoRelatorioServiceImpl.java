package com.monitoramento.escolar.projeto.instituto.relatorio.service.impl;

import com.monitoramento.escolar.projeto.exceptions.RecursoNaoEncontradoException;
import com.monitoramento.escolar.projeto.instituto.aluno.model.Aluno;
import com.monitoramento.escolar.projeto.instituto.aluno.repository.AlunoRepository;
import com.monitoramento.escolar.projeto.instituto.relatorio.dto.SolicitacaoRelatorioRequestDTO;
import com.monitoramento.escolar.projeto.instituto.relatorio.dto.SolicitacaoRelatorioResponseDTO;
import com.monitoramento.escolar.projeto.instituto.relatorio.mapper.SolicitacaoRelatorioMapper;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.SolicitacaoRelatorio;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.StatusSolicitacao;
import com.monitoramento.escolar.projeto.instituto.relatorio.repository.SolicitacaoRelatorioRepository;
import com.monitoramento.escolar.projeto.instituto.relatorio.service.SolicitacaoRelatorioService;
import com.monitoramento.escolar.projeto.instituto.responsavel.model.Responsavel;
import com.monitoramento.escolar.projeto.instituto.responsavel.repository.ResponsavelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementação do SolicitacaoRelatorioService — regra de negócio de Solicitação.
 *
 * RESPONSABILIDADE:
 * - Receber SolicitacaoRelatorioRequestDTO (com responsavelId + alunoId) do controller
 * - Resolver responsavelId -> Responsavel e alunoId -> Aluno no banco
 * - Chamar mapper e repository
 * - Devolver SolicitacaoRelatorioResponseDTO
 *
 * POR QUE 3 REPOSITORIES?
 * - SolicitacaoRelatorioRepository -> CRUD da solicitação
 * - ResponsavelRepository          -> buscar o responsável
 * - AlunoRepository                -> buscar o aluno
 *
 * ANOTAÇÕES:
 * - @Service -> bean de negócio do Spring
 * - @RequiredArgsConstructor -> injeta os 4 campos 'final' via construtor
 */
@Service
@RequiredArgsConstructor
public class SolicitacaoRelatorioServiceImpl implements SolicitacaoRelatorioService {

    private final SolicitacaoRelatorioRepository solicitacaoRepository; // CRUD de solicitação
    private final ResponsavelRepository responsavelRepository;         // buscar o responsável
    private final AlunoRepository alunoRepository;                     // buscar o aluno
    private final SolicitacaoRelatorioMapper mapper;                   // conversões DTO <-> Entity

    /**
     * Cria uma solicitação de relatório.
     *
     * FLUXO:
     * 1. buscarResponsavel + buscarAluno -> resolve os IDs (404 se não achar)
     * 2. mapper.toEntity -> monta a SolicitacaoRelatorio com status=PENDENTE
     * 3. repository.save -> INSERT
     * 4. mapper.toResponse -> entity vira DTO
     */
    @Override
    @Transactional
    public SolicitacaoRelatorioResponseDTO criar(SolicitacaoRelatorioRequestDTO dto) {
        Responsavel responsavel = buscarResponsavel(dto.responsavelId()); // 1a. resolve o responsável
        Aluno aluno = buscarAluno(dto.alunoId());                         // 1b. resolve o aluno

        SolicitacaoRelatorio salva = solicitacaoRepository.save(
                mapper.toEntity(dto, responsavel, aluno)); // 2+3
        return mapper.toResponse(salva); // 4
    }

    /** Busca solicitação por id. readOnly = true -> otimização de leitura. */
    @Transactional(readOnly = true)
    public SolicitacaoRelatorioResponseDTO buscarPorId(Long id) {
        SolicitacaoRelatorio solicitacao = solicitacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Solicitação não encontrada: id " + id));
        return mapper.toResponse(solicitacao); // acessa lazy dentro da transação
    }

    /** Lista todas as solicitações de um responsável. */
    @Transactional(readOnly = true)
    public List<SolicitacaoRelatorioResponseDTO> listarPorResponsavel(Long responsavelId) {
        return mapper.toResponseList(solicitacaoRepository.findByResponsavelId(responsavelId));
    }

    /** Lista todas as solicitações de um aluno. */
    @Transactional(readOnly = true)
    public List<SolicitacaoRelatorioResponseDTO> listarPorAluno(Long alunoId) {
        return mapper.toResponseList(solicitacaoRepository.findByAlunoId(alunoId));
    }

    /** Lista todas as solicitações com um status. */
    @Transactional(readOnly = true)
    public List<SolicitacaoRelatorioResponseDTO> listarPorStatus(StatusSolicitacao status) {
        return mapper.toResponseList(solicitacaoRepository.findByStatus(status));
    }

    /**
     * Atualiza o status de uma solicitação.
     *
     * Usado pra marcar como ATENDIDA quando o relatório é gerado,
     * ou CANCELADA se o responsável desistir.
     *
     * FLUXO:
     * 1. Carrega a solicitação do banco (ou 404)
     * 2. setStatus -> muda o status
     * 3. save -> UPDATE
     */
    @Transactional
    public SolicitacaoRelatorioResponseDTO atualizarStatus(Long id, StatusSolicitacao status) {
        SolicitacaoRelatorio solicitacao = solicitacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Solicitação não encontrada: id " + id));

        solicitacao.setStatus(status); // muda o status
        return mapper.toResponse(solicitacaoRepository.save(solicitacao)); // UPDATE
    }

    /** Exclui uma solicitação do banco. */
    @Transactional
    public void excluir(Long id) {
        SolicitacaoRelatorio solicitacao = solicitacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Solicitação não encontrada: id " + id));
        solicitacaoRepository.delete(solicitacao); // DELETE
    }

    // ---------- métodos auxiliares ----------

    /** Busca o Responsavel pelo id ou lança 404. */
    private Responsavel buscarResponsavel(Long responsavelId) {
        return responsavelRepository.findById(responsavelId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Responsável não encontrado: id " + responsavelId));
    }

    /** Busca o Aluno pelo id ou lança 404. */
    private Aluno buscarAluno(Long alunoId) {
        return alunoRepository.findById(alunoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado: id " + alunoId));
    }
}
