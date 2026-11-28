package com.monitoramento.escolar.projeto.instituto.relatorio.service.impl;

import com.monitoramento.escolar.projeto.exceptions.RecursoNaoEncontradoException;
import com.monitoramento.escolar.projeto.instituto.aluno.model.Aluno;
import com.monitoramento.escolar.projeto.instituto.aluno.repository.AlunoRepository;
import com.monitoramento.escolar.projeto.instituto.professor.model.Professor;
import com.monitoramento.escolar.projeto.instituto.professor.repository.ProfessorRepository;
import com.monitoramento.escolar.projeto.instituto.relatorio.dto.RelatorioRequestDTO;
import com.monitoramento.escolar.projeto.instituto.relatorio.dto.RelatorioResponseDTO;
import com.monitoramento.escolar.projeto.instituto.relatorio.mapper.RelatorioMapper;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.Relatorio;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.SolicitacaoRelatorio;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.StatusRelatorio;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.TipoRelatorio;
import com.monitoramento.escolar.projeto.instituto.relatorio.repository.RelatorioRepository;
import com.monitoramento.escolar.projeto.instituto.relatorio.repository.SolicitacaoRelatorioRepository;
import com.monitoramento.escolar.projeto.instituto.relatorio.service.RelatorioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementação do RelatorioService — regra de negócio de Relatório.
 *
 * RESPONSABILIDADE:
 * - Receber RelatorioRequestDTO do controller
 * - Resolver alunoId -> Aluno, professorId -> Professor (opcional),
 *   solicitacaoId -> SolicitacaoRelatorio (opcional)
 * - Chamar mapper e repository
 * - Devolver RelatorioResponseDTO
 *
 * POR QUE 4 REPOSITORIES?
 * - RelatorioRepository          -> CRUD do relatório
 * - AlunoRepository              -> buscar o aluno
 * - ProfessorRepository          -> buscar o professor (opcional)
 * - SolicitacaoRelatorioRepository -> buscar a solicitação (opcional)
 *
 * ANOTAÇÕES:
 * - @Service -> bean de negócio do Spring
 * - @RequiredArgsConstructor -> injeta os 5 campos 'final' via construtor
 */
@Service
@RequiredArgsConstructor
public class RelatorioServiceImpl implements RelatorioService {

    private final RelatorioRepository relatorioRepository;             // CRUD de relatório
    private final AlunoRepository alunoRepository;                     // buscar o aluno
    private final ProfessorRepository professorRepository;             // buscar o professor (opcional)
    private final SolicitacaoRelatorioRepository solicitacaoRepository; // buscar a solicitação (opcional)
    private final RelatorioMapper mapper;                              // conversões DTO <-> Entity

    /**
     * Cria um relatório.
     *
     * FLUXO:
     * 1. buscarAluno -> resolve alunoId (404 se não achar)
     * 2. buscarProfessor -> resolve professorId SE informado (null = sistema)
     * 3. buscarSolicitacao -> resolve solicitacaoId SE informado (null = iniciativa própria)
     * 4. mapper.toEntity -> monta o Relatorio com dataGeracao=hoje, status=RASCUNHO
     * 5. repository.save -> INSERT
     * 6. mapper.toResponse -> entity vira DTO
     */
    @Override
    @Transactional
    public RelatorioResponseDTO criar(RelatorioRequestDTO dto) {
        Aluno aluno = buscarAluno(dto.alunoId()); // 1. resolve o aluno

        // 2. professorId é opcional — null = relatório gerado pelo sistema
        Professor professor = dto.professorId() != null
                ? buscarProfessor(dto.professorId()) : null;

        // 3. solicitacaoId é opcional — null = iniciativa do professor
        SolicitacaoRelatorio solicitacao = dto.solicitacaoId() != null
                ? buscarSolicitacao(dto.solicitacaoId()) : null;

        Relatorio salvo = relatorioRepository.save(
                mapper.toEntity(dto, aluno, professor, solicitacao)); // 4+5
        return mapper.toResponse(salvo); // 6
    }

    /** Busca relatório por id. readOnly = true -> otimização de leitura. */
    @Transactional(readOnly = true)
    public RelatorioResponseDTO buscarPorId(Long id) {
        Relatorio relatorio = relatorioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Relatório não encontrado: id " + id));
        return mapper.toResponse(relatorio); // acessa lazy dentro da transação
    }

    /** Lista todos os relatórios de um aluno. */
    @Transactional(readOnly = true)
    public List<RelatorioResponseDTO> listarPorAluno(Long alunoId) {
        return mapper.toResponseList(relatorioRepository.findByAlunoId(alunoId));
    }

    /** Lista todos os relatórios de um tipo. */
    @Transactional(readOnly = true)
    public List<RelatorioResponseDTO> listarPorTipo(TipoRelatorio tipo) {
        return mapper.toResponseList(relatorioRepository.findByTipo(tipo));
    }

    /** Lista todos os relatórios com um status. */
    @Transactional(readOnly = true)
    public List<RelatorioResponseDTO> listarPorStatus(StatusRelatorio status) {
        return mapper.toResponseList(relatorioRepository.findByStatus(status));
    }

    /** Lista relatórios de um aluno filtrados por status. */
    @Transactional(readOnly = true)
    public List<RelatorioResponseDTO> listarPorAlunoEStatus(Long alunoId, StatusRelatorio status) {
        return mapper.toResponseList(relatorioRepository.findByAlunoIdAndStatus(alunoId, status));
    }

    /**
     * Atualiza um relatório.
     *
     * FLUXO:
     * 1. Carrega o relatório do banco (ou 404)
     * 2. Resolve aluno, professor e solicitação do DTO
     * 3. mapper.updateEntity -> copia campos (marca dataEnvio se virou ENVIADO)
     * 4. save -> UPDATE
     */
    @Transactional
    public RelatorioResponseDTO atualizar(Long id, RelatorioRequestDTO dto) {
        Relatorio relatorio = relatorioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Relatório não encontrado: id " + id));

        Aluno aluno = buscarAluno(dto.alunoId());
        Professor professor = dto.professorId() != null
                ? buscarProfessor(dto.professorId()) : null;
        SolicitacaoRelatorio solicitacao = dto.solicitacaoId() != null
                ? buscarSolicitacao(dto.solicitacaoId()) : null;

        mapper.updateEntity(relatorio, dto, aluno, professor, solicitacao);
        return mapper.toResponse(relatorioRepository.save(relatorio));
    }

    /** Exclui um relatório do banco. */
    @Transactional
    public void excluir(Long id) {
        Relatorio relatorio = relatorioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Relatório não encontrado: id " + id));
        relatorioRepository.delete(relatorio); // DELETE
    }

    // ---------- métodos auxiliares ----------

    /** Busca o Aluno pelo id ou lança 404. */
    private Aluno buscarAluno(Long alunoId) {
        return alunoRepository.findById(alunoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado: id " + alunoId));
    }

    /** Busca o Professor pelo id ou lança 404. */
    private Professor buscarProfessor(Long professorId) {
        return professorRepository.findById(professorId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor não encontrado: id " + professorId));
    }

    /** Busca a SolicitacaoRelatorio pelo id ou lança 404. */
    private SolicitacaoRelatorio buscarSolicitacao(Long solicitacaoId) {
        return solicitacaoRepository.findById(solicitacaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Solicitação não encontrada: id " + solicitacaoId));
    }
}
