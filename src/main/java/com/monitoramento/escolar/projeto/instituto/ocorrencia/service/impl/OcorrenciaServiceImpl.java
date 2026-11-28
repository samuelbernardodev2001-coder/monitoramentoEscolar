package com.monitoramento.escolar.projeto.instituto.ocorrencia.service.impl;

import com.monitoramento.escolar.projeto.exceptions.RecursoNaoEncontradoException;
import com.monitoramento.escolar.projeto.instituto.matricula.model.Matricula;
import com.monitoramento.escolar.projeto.instituto.matricula.repository.MatriculaRepository;
import com.monitoramento.escolar.projeto.instituto.ocorrencia.dto.OcorrenciaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.ocorrencia.dto.OcorrenciaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.ocorrencia.mapper.OcorrenciaMapper;
import com.monitoramento.escolar.projeto.instituto.ocorrencia.model.Ocorrencia;
import com.monitoramento.escolar.projeto.instituto.ocorrencia.model.TipoOcorrencia;
import com.monitoramento.escolar.projeto.instituto.ocorrencia.repository.OcorrenciaRepository;
import com.monitoramento.escolar.projeto.instituto.ocorrencia.service.OcorrenciaService;
import com.monitoramento.escolar.projeto.instituto.professor.model.Professor;
import com.monitoramento.escolar.projeto.instituto.professor.repository.ProfessorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Implementação do OcorrenciaService — regra de negócio de Ocorrência.
 *
 * RESPONSABILIDADE:
 * - Receber OcorrenciaRequestDTO (com matriculaId + professorId) do controller
 * - Resolver matriculaId -> Matricula e professorId -> Professor no banco
 * - Chamar mapper e repository
 * - Devolver OcorrenciaResponseDTO
 *
 * DIFERENÇA DAS OUTRAS: não tem validação de duplicata —
 * ocorrências são eventos livres (um aluno pode ter várias no mesmo dia).
 *
 * POR QUE 3 REPOSITORIES?
 * - OcorrenciaRepository -> CRUD da ocorrência
 * - MatriculaRepository  -> buscar a matrícula do aluno
 * - ProfessorRepository  -> buscar o professor que registrou
 *
 * ANOTAÇÕES:
 * - @Service -> bean de negócio do Spring
 * - @RequiredArgsConstructor -> injeta os 4 campos 'final' via construtor
 */
@Service
@RequiredArgsConstructor
public class OcorrenciaServiceImpl implements OcorrenciaService {

    private final OcorrenciaRepository ocorrenciaRepository; // CRUD de ocorrência
    private final MatriculaRepository matriculaRepository;   // buscar a matrícula
    private final ProfessorRepository professorRepository;   // buscar o professor
    private final OcorrenciaMapper mapper;                   // conversões DTO <-> Entity

    /**
     * Registra uma ocorrência.
     *
     * FLUXO:
     * 1. buscarMatricula + buscarProfessor -> resolve os IDs (404 se não achar)
     * 2. mapper.toEntity -> monta a Ocorrencia com os vínculos
     * 3. repository.save -> INSERT
     * 4. mapper.toResponse -> entity vira DTO
     */
    @Override
    @Transactional
    public OcorrenciaResponseDTO criar(OcorrenciaRequestDTO dto) {
        Matricula matricula = buscarMatricula(dto.matriculaId());   // 1a. resolve a matrícula
        Professor professor = buscarProfessor(dto.professorId());   // 1b. resolve o professor

        Ocorrencia salva = ocorrenciaRepository.save(
                mapper.toEntity(dto, matricula, professor)); // 2+3
        return mapper.toResponse(salva); // 4
    }

    /** Busca ocorrência por id. readOnly = true -> otimização de leitura. */
    @Transactional(readOnly = true)
    public OcorrenciaResponseDTO buscarPorId(Long id) {
        Ocorrencia ocorrencia = ocorrenciaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrência não encontrada: id " + id));
        return mapper.toResponse(ocorrencia); // acessa lazy dentro da transação
    }

    /** Lista as ocorrências de uma matrícula (histórico do aluno). */
    @Transactional(readOnly = true)
    public List<OcorrenciaResponseDTO> listarPorMatricula(Long matriculaId) {
        return mapper.toResponseList(ocorrenciaRepository.findByMatriculaId(matriculaId));
    }

    /** Lista as ocorrências de um tipo (ex: só as GRAVE). */
    @Transactional(readOnly = true)
    public List<OcorrenciaResponseDTO> listarPorTipo(TipoOcorrencia tipo) {
        return mapper.toResponseList(ocorrenciaRepository.findByTipo(tipo));
    }

    /** Lista as ocorrências de uma data. */
    @Transactional(readOnly = true)
    public List<OcorrenciaResponseDTO> listarPorData(LocalDate data) {
        return mapper.toResponseList(ocorrenciaRepository.findByData(data));
    }

    /** Lista as ocorrências de uma turma. */
    @Transactional(readOnly = true)
    public List<OcorrenciaResponseDTO> listarPorTurma(Long turmaId) {
        return mapper.toResponseList(ocorrenciaRepository.findByMatriculaTurmaId(turmaId));
    }

    /**
     * Atualiza uma ocorrência.
     *
     * FLUXO:
     * 1. Carrega a ocorrência do banco (ou 404)
     * 2. Resolve matrícula e professor do DTO
     * 3. mapper.updateEntity -> copia campos
     * 4. save -> UPDATE
     */
    @Transactional
    public OcorrenciaResponseDTO atualizar(Long id, OcorrenciaRequestDTO dto) {
        Ocorrencia ocorrencia = ocorrenciaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrência não encontrada: id " + id));

        Matricula matricula = buscarMatricula(dto.matriculaId());
        Professor professor = buscarProfessor(dto.professorId());

        mapper.updateEntity(ocorrencia, dto, matricula, professor);
        return mapper.toResponse(ocorrenciaRepository.save(ocorrencia));
    }

    /** Exclui uma ocorrência do banco. */
    @Transactional
    public void excluir(Long id) {
        Ocorrencia ocorrencia = ocorrenciaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrência não encontrada: id " + id));
        ocorrenciaRepository.delete(ocorrencia); // DELETE
    }

    // ---------- métodos auxiliares ----------

    /** Busca a Matricula pelo id ou lança 404. */
    private Matricula buscarMatricula(Long matriculaId) {
        return matriculaRepository.findById(matriculaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matrícula não encontrada: id " + matriculaId));
    }

    /** Busca o Professor pelo id ou lança 404. */
    private Professor buscarProfessor(Long professorId) {
        return professorRepository.findById(professorId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor não encontrado: id " + professorId));
    }
}
