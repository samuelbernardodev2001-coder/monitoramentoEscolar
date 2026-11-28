package com.monitoramento.escolar.projeto.instituto.frequencia.service.impl;

import com.monitoramento.escolar.projeto.exceptions.RecursoNaoEncontradoException;
import com.monitoramento.escolar.projeto.exceptions.RegraNegocioException;
import com.monitoramento.escolar.projeto.instituto.frequencia.dto.FrequenciaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.frequencia.dto.FrequenciaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.frequencia.mapper.FrequenciaMapper;
import com.monitoramento.escolar.projeto.instituto.frequencia.model.Frequencia;
import com.monitoramento.escolar.projeto.instituto.frequencia.repository.FrequenciaRepository;
import com.monitoramento.escolar.projeto.instituto.frequencia.service.FrequenciaService;
import com.monitoramento.escolar.projeto.instituto.matricula.model.Matricula;
import com.monitoramento.escolar.projeto.instituto.matricula.repository.MatriculaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Implementação do FrequenciaService — regra de negócio de Frequência.
 *
 * RESPONSABILIDADE:
 * - Receber FrequenciaRequestDTO (com matriculaId) do controller
 * - Resolver matriculaId -> Matricula no banco
 * - Validar unicidade: matrícula + data não pode repetir
 * - Chamar mapper e repository
 * - Devolver FrequenciaResponseDTO
 *
 * POR QUE 2 REPOSITORIES?
 * - FrequenciaRepository -> CRUD da frequência
 * - MatriculaRepository  -> buscar a matrícula do aluno
 *
 * ANOTAÇÕES:
 * - @Service -> bean de negócio do Spring
 * - @RequiredArgsConstructor -> injeta os 3 campos 'final' via construtor
 */
@Service
@RequiredArgsConstructor
public class FrequenciaServiceImpl implements FrequenciaService {

    private final FrequenciaRepository frequenciaRepository; // CRUD de frequência
    private final MatriculaRepository matriculaRepository;   // buscar a matrícula
    private final FrequenciaMapper mapper;                  // conversões DTO <-> Entity

    /**
     * Registra uma frequência.
     *
     * FLUXO:
     * 1. buscarMatricula -> resolve matriculaId em entidade (404 se não achar)
     * 2. existsByMatriculaIdAndData -> rejeita duplicata (mesmo aluno, mesmo dia)
     * 3. mapper.toEntity -> monta a Frequencia com o vínculo
     * 4. repository.save -> INSERT
     * 5. mapper.toResponse -> entity vira DTO
     */
    @Override
    @Transactional
    public FrequenciaResponseDTO criar(FrequenciaRequestDTO dto) {
        Matricula matricula = buscarMatricula(dto.matriculaId()); // 1. resolve a matrícula

        // 2. Regra: mesmo aluno + mesma data = duplicata
        if (frequenciaRepository.existsByMatriculaIdAndData(dto.matriculaId(), dto.data())) {
            throw new RegraNegocioException(
                    "Já existe um registro de frequência para essa matrícula na data " + dto.data());
        }

        Frequencia salva = frequenciaRepository.save(mapper.toEntity(dto, matricula)); // 3+4
        return mapper.toResponse(salva); // 5
    }

    /** Busca frequência por id. readOnly = true -> otimização de leitura. */
    @Transactional(readOnly = true)
    public FrequenciaResponseDTO buscarPorId(Long id) {
        Frequencia frequencia = frequenciaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Frequência não encontrada: id " + id));
        return mapper.toResponse(frequencia); // acessa lazy dentro da transação
    }

    /** Lista o histórico de frequências de uma matrícula. */
    @Transactional(readOnly = true)
    public List<FrequenciaResponseDTO> listarPorMatricula(Long matriculaId) {
        return mapper.toResponseList(frequenciaRepository.findByMatriculaId(matriculaId));
    }

    /** Lista as frequências de uma data específica (chamada do dia). */
    @Transactional(readOnly = true)
    public List<FrequenciaResponseDTO> listarPorData(LocalDate data) {
        return mapper.toResponseList(frequenciaRepository.findByData(data));
    }

    /** Lista as frequências de uma turma numa data (quem faltou hoje). */
    @Transactional(readOnly = true)
    public List<FrequenciaResponseDTO> listarPorTurmaEData(Long turmaId, LocalDate data) {
        return mapper.toResponseList(
                frequenciaRepository.findByMatriculaTurmaIdAndData(turmaId, data));
    }

    /**
     * Atualiza uma frequência.
     *
     * FLUXO:
     * 1. Carrega a frequência do banco (ou 404)
     * 2. Resolve a matrícula do DTO
     * 3. existsByMatriculaIdAndDataAndIdNot -> rejeita se OUTRO registro usa a combinação
     * 4. mapper.updateEntity -> copia campos
     * 5. save -> UPDATE
     */
    @Transactional
    public FrequenciaResponseDTO atualizar(Long id, FrequenciaRequestDTO dto) {
        Frequencia frequencia = frequenciaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Frequência não encontrada: id " + id));

        Matricula matricula = buscarMatricula(dto.matriculaId());

        // IdNot = ignora o próprio registro na verificação de duplicata
        if (frequenciaRepository.existsByMatriculaIdAndDataAndIdNot(
                dto.matriculaId(), dto.data(), id)) {
            throw new RegraNegocioException(
                    "Já existe um registro de frequência para essa matrícula na data " + dto.data());
        }

        mapper.updateEntity(frequencia, dto, matricula);
        return mapper.toResponse(frequenciaRepository.save(frequencia));
    }

    /** Exclui uma frequência do banco. */
    @Transactional
    public void excluir(Long id) {
        Frequencia frequencia = frequenciaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Frequência não encontrada: id " + id));
        frequenciaRepository.delete(frequencia); // DELETE
    }

    // ---------- método auxiliar ----------

    /** Busca a Matricula pelo id ou lança 404. */
    private Matricula buscarMatricula(Long matriculaId) {
        return matriculaRepository.findById(matriculaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matrícula não encontrada: id " + matriculaId));
    }
}
