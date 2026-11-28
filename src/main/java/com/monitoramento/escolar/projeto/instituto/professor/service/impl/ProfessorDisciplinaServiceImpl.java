package com.monitoramento.escolar.projeto.instituto.professor.service.impl;

import com.monitoramento.escolar.projeto.exceptions.RecursoNaoEncontradoException;
import com.monitoramento.escolar.projeto.exceptions.RegraNegocioException;
import com.monitoramento.escolar.projeto.instituto.disciplina.model.TurmaDisciplina;
import com.monitoramento.escolar.projeto.instituto.disciplina.repository.TurmaDisciplinaRepository;
import com.monitoramento.escolar.projeto.instituto.professor.dto.ProfessorDisciplinaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.professor.dto.ProfessorDisciplinaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.professor.mapper.ProfessorDisciplinaMapper;
import com.monitoramento.escolar.projeto.instituto.professor.model.Professor;
import com.monitoramento.escolar.projeto.instituto.professor.model.ProfessorDisciplina;
import com.monitoramento.escolar.projeto.instituto.professor.repository.ProfessorDisciplinaRepository;
import com.monitoramento.escolar.projeto.instituto.professor.repository.ProfessorRepository;
import com.monitoramento.escolar.projeto.instituto.professor.service.ProfessorDisciplinaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementação do ProfessorDisciplinaService — regra de negócio do vínculo.
 *
 * RESPONSABILIDADE:
 * - Receber ProfessorDisciplinaRequestDTO (com professorId + turmaDisciplinaId)
 * - Resolver professorId -> Professor e turmaDisciplinaId -> TurmaDisciplina
 * - Validar unicidade: professor + turma-disciplina não pode repetir
 * - Chamar mapper e repository
 * - Devolver ProfessorDisciplinaResponseDTO
 *
 * POR QUE 3 REPOSITORIES?
 * - ProfessorDisciplinaRepository -> CRUD do vínculo
 * - ProfessorRepository           -> buscar o professor
 * - TurmaDisciplinaRepository     -> buscar o vínculo turma-disciplina
 *
 * ANOTAÇÕES:
 * - @Service -> bean de negócio do Spring
 * - @RequiredArgsConstructor -> injeta os 4 campos 'final' via construtor
 */
@Service
@RequiredArgsConstructor
public class ProfessorDisciplinaServiceImpl implements ProfessorDisciplinaService {

    private final ProfessorDisciplinaRepository vinculoRepository; // CRUD do vínculo
    private final ProfessorRepository professorRepository;         // buscar o professor
    private final TurmaDisciplinaRepository turmaDisciplinaRepository; // buscar o vínculo turma-disciplina
    private final ProfessorDisciplinaMapper mapper;                // conversões DTO <-> Entity

    /**
     * Vincula um professor a uma disciplina de turma.
     *
     * FLUXO:
     * 1. buscarProfessor + buscarTurmaDisciplina -> resolve os IDs (404 se não achar)
     * 2. existsByProfessorIdAndTurmaDisciplinaId -> rejeita duplicata
     * 3. mapper.toEntity -> monta o vínculo
     * 4. repository.save -> INSERT
     * 5. mapper.toResponse -> entity vira DTO
     */
    @Override
    @Transactional
    public ProfessorDisciplinaResponseDTO criar(ProfessorDisciplinaRequestDTO dto) {
        Professor professor = buscarProfessor(dto.professorId());                 // 1a. resolve o professor
        TurmaDisciplina turmaDisciplina = buscarTurmaDisciplina(dto.turmaDisciplinaId()); // 1b. resolve o vínculo

        // 2. Regra: mesmo professor + mesmo turma-disciplina = duplicata
        if (vinculoRepository.existsByProfessorIdAndTurmaDisciplinaId(
                dto.professorId(), dto.turmaDisciplinaId())) {
            throw new RegraNegocioException(
                    "Esse professor já está vinculado a essa disciplina nessa turma");
        }

        ProfessorDisciplina salvo = vinculoRepository.save(
                mapper.toEntity(dto, professor, turmaDisciplina)); // 3+4
        return mapper.toResponse(salvo); // 5
    }

    /** Lista as disciplinas/turmas que um professor leciona. */
    @Transactional(readOnly = true)
    public List<ProfessorDisciplinaResponseDTO> listarPorProfessor(Long professorId) {
        return mapper.toResponseList(vinculoRepository.findByProfessorId(professorId));
    }

    /** Lista os professores de um vínculo turma-disciplina. */
    @Transactional(readOnly = true)
    public List<ProfessorDisciplinaResponseDTO> listarPorTurmaDisciplina(Long turmaDisciplinaId) {
        return mapper.toResponseList(vinculoRepository.findByTurmaDisciplinaId(turmaDisciplinaId));
    }

    /** Remove um vínculo professor-disciplina do banco. */
    @Transactional
    public void excluir(Long id) {
        ProfessorDisciplina vinculo = vinculoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Vínculo não encontrado: id " + id));
        vinculoRepository.delete(vinculo); // DELETE
    }

    // ---------- métodos auxiliares ----------

    /** Busca o Professor pelo id ou lança 404. */
    private Professor buscarProfessor(Long professorId) {
        return professorRepository.findById(professorId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor não encontrado: id " + professorId));
    }

    /** Busca o TurmaDisciplina pelo id ou lança 404. */
    private TurmaDisciplina buscarTurmaDisciplina(Long turmaDisciplinaId) {
        return turmaDisciplinaRepository.findById(turmaDisciplinaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Vínculo turma-disciplina não encontrado: id " + turmaDisciplinaId));
    }
}
