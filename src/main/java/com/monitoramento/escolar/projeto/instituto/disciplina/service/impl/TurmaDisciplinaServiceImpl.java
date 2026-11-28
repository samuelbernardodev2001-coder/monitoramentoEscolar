package com.monitoramento.escolar.projeto.instituto.disciplina.service.impl;

import com.monitoramento.escolar.projeto.exceptions.RecursoNaoEncontradoException;
import com.monitoramento.escolar.projeto.exceptions.RegraNegocioException;
import com.monitoramento.escolar.projeto.instituto.disciplina.dto.TurmaDisciplinaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.disciplina.dto.TurmaDisciplinaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.disciplina.mapper.TurmaDisciplinaMapper;
import com.monitoramento.escolar.projeto.instituto.disciplina.model.Disciplina;
import com.monitoramento.escolar.projeto.instituto.disciplina.model.TurmaDisciplina;
import com.monitoramento.escolar.projeto.instituto.disciplina.repository.DisciplinaRepository;
import com.monitoramento.escolar.projeto.instituto.disciplina.repository.TurmaDisciplinaRepository;
import com.monitoramento.escolar.projeto.instituto.disciplina.service.TurmaDisciplinaService;
import com.monitoramento.escolar.projeto.instituto.turma.model.Turma;
import com.monitoramento.escolar.projeto.instituto.turma.repository.TurmaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementação do TurmaDisciplinaService — regra de negócio do vínculo.
 *
 * RESPONSABILIDADE:
 * - Receber TurmaDisciplinaRequestDTO (com turmaId + disciplinaId)
 * - Resolver turmaId -> Turma e disciplinaId -> Disciplina no banco
 * - Validar unicidade: turma + disciplina não pode repetir
 * - Chamar mapper e repository
 * - Devolver TurmaDisciplinaResponseDTO
 *
 * POR QUE 3 REPOSITORIES?
 * - TurmaDisciplinaRepository -> CRUD do vínculo
 * - TurmaRepository           -> buscar a turma
 * - DisciplinaRepository      -> buscar a disciplina
 *
 * ANOTAÇÕES:
 * - @Service -> bean de negócio do Spring
 * - @RequiredArgsConstructor -> injeta os 4 campos 'final' via construtor
 */
@Service
@RequiredArgsConstructor
public class TurmaDisciplinaServiceImpl implements TurmaDisciplinaService {

    private final TurmaDisciplinaRepository vinculoRepository; // CRUD do vínculo
    private final TurmaRepository turmaRepository;             // buscar a turma
    private final DisciplinaRepository disciplinaRepository;   // buscar a disciplina
    private final TurmaDisciplinaMapper mapper;                // conversões DTO <-> Entity

    /**
     * Vincula uma disciplina a uma turma.
     *
     * FLUXO:
     * 1. buscarTurma + buscarDisciplina -> resolve os IDs (404 se não achar)
     * 2. existsByTurmaIdAndDisciplinaId -> rejeita duplicata
     * 3. mapper.toEntity -> monta o vínculo
     * 4. repository.save -> INSERT
     * 5. mapper.toResponse -> entity vira DTO
     */
    @Override
    @Transactional
    public TurmaDisciplinaResponseDTO criar(TurmaDisciplinaRequestDTO dto) {
        Turma turma = buscarTurma(dto.turmaId());           // 1a. resolve a turma
        Disciplina disciplina = buscarDisciplina(dto.disciplinaId()); // 1b. resolve a disciplina

        // 2. Regra: mesma turma + mesma disciplina = duplicata
        if (vinculoRepository.existsByTurmaIdAndDisciplinaId(dto.turmaId(), dto.disciplinaId())) {
            throw new RegraNegocioException(
                    "Essa disciplina já está vinculada a essa turma");
        }

        TurmaDisciplina salvo = vinculoRepository.save(
                mapper.toEntity(dto, turma, disciplina)); // 3+4
        return mapper.toResponse(salvo); // 5
    }

    /** Lista as disciplinas de uma turma. */
    @Transactional(readOnly = true)
    public List<TurmaDisciplinaResponseDTO> listarPorTurma(Long turmaId) {
        return mapper.toResponseList(vinculoRepository.findByTurmaId(turmaId));
    }

    /** Lista as turmas que têm uma disciplina. */
    @Transactional(readOnly = true)
    public List<TurmaDisciplinaResponseDTO> listarPorDisciplina(Long disciplinaId) {
        return mapper.toResponseList(vinculoRepository.findByDisciplinaId(disciplinaId));
    }

    /** Remove um vínculo turma-disciplina do banco. */
    @Transactional
    public void excluir(Long id) {
        TurmaDisciplina vinculo = vinculoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Vínculo não encontrado: id " + id));
        vinculoRepository.delete(vinculo); // DELETE
    }

    // ---------- métodos auxiliares ----------

    /** Busca a Turma pelo id ou lança 404. */
    private Turma buscarTurma(Long turmaId) {
        return turmaRepository.findById(turmaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Turma não encontrada: id " + turmaId));
    }

    /** Busca a Disciplina pelo id ou lança 404. */
    private Disciplina buscarDisciplina(Long disciplinaId) {
        return disciplinaRepository.findById(disciplinaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada: id " + disciplinaId));
    }
}
