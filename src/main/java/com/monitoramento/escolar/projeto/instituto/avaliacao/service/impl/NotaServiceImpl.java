package com.monitoramento.escolar.projeto.instituto.avaliacao.service.impl;

import com.monitoramento.escolar.projeto.exceptions.RecursoNaoEncontradoException;
import com.monitoramento.escolar.projeto.exceptions.RegraNegocioException;
import com.monitoramento.escolar.projeto.instituto.avaliacao.dto.NotaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.avaliacao.dto.NotaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.avaliacao.mapper.NotaMapper;
import com.monitoramento.escolar.projeto.instituto.avaliacao.model.Avaliacao;
import com.monitoramento.escolar.projeto.instituto.avaliacao.model.Nota;
import com.monitoramento.escolar.projeto.instituto.avaliacao.repository.AvaliacaoRepository;
import com.monitoramento.escolar.projeto.instituto.avaliacao.repository.NotaRepository;
import com.monitoramento.escolar.projeto.instituto.avaliacao.service.NotaService;
import com.monitoramento.escolar.projeto.instituto.matricula.model.Matricula;
import com.monitoramento.escolar.projeto.instituto.matricula.repository.MatriculaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementação do NotaService — regra de negócio de Nota.
 *
 * RESPONSABILIDADE:
 * - Receber NotaRequestDTO (com matriculaId + avaliacaoId) do controller
 * - Resolver matriculaId -> Matricula e avaliacaoId -> Avaliacao no banco
 * - Validar unicidade: matrícula + avaliação não pode repetir
 * - Chamar mapper e repository
 * - Devolver NotaResponseDTO
 *
 * POR QUE 3 REPOSITORIES?
 * - NotaRepository      -> CRUD da nota
 * - MatriculaRepository -> buscar a matrícula do aluno
 * - AvaliacaoRepository -> buscar a avaliação
 *
 * ANOTAÇÕES:
 * - @Service -> bean de negócio do Spring
 * - @RequiredArgsConstructor -> injeta os 4 campos 'final' via construtor
 */
@Service
@RequiredArgsConstructor
public class NotaServiceImpl implements NotaService {

    private final NotaRepository notaRepository;           // CRUD de nota
    private final MatriculaRepository matriculaRepository; // buscar a matrícula
    private final AvaliacaoRepository avaliacaoRepository; // buscar a avaliação
    private final NotaMapper mapper;                       // conversões DTO <-> Entity

    /**
     * Lança uma nota.
     *
     * FLUXO:
     * 1. buscarMatricula + buscarAvaliacao -> resolve os IDs (404 se não achar)
     * 2. existsByMatriculaIdAndAvaliacaoId -> rejeita duplicata
     * 3. mapper.toEntity -> monta a Nota com os vínculos
     * 4. repository.save -> INSERT
     * 5. mapper.toResponse -> entity vira DTO
     */
    @Override
    @Transactional
    public NotaResponseDTO criar(NotaRequestDTO dto) {
        Matricula matricula = buscarMatricula(dto.matriculaId());   // 1a. resolve a matrícula
        Avaliacao avaliacao = buscarAvaliacao(dto.avaliacaoId());   // 1b. resolve a avaliação

        // 2. Regra: mesmo aluno + mesma avaliação = duplicata
        if (notaRepository.existsByMatriculaIdAndAvaliacaoId(dto.matriculaId(), dto.avaliacaoId())) {
            throw new RegraNegocioException(
                    "Já existe uma nota desse aluno nessa avaliação");
        }

        Nota salva = notaRepository.save(mapper.toEntity(dto, matricula, avaliacao)); // 3+4
        return mapper.toResponse(salva); // 5
    }

    /** Busca nota por id. readOnly = true -> otimização de leitura. */
    @Transactional(readOnly = true)
    public NotaResponseDTO buscarPorId(Long id) {
        Nota nota = notaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Nota não encontrada: id " + id));
        return mapper.toResponse(nota); // acessa lazy dentro da transação
    }

    /** Lista as notas de uma matrícula (boletim do aluno). */
    @Transactional(readOnly = true)
    public List<NotaResponseDTO> listarPorMatricula(Long matriculaId) {
        return mapper.toResponseList(notaRepository.findByMatriculaId(matriculaId));
    }

    /** Lista as notas de uma avaliação. */
    @Transactional(readOnly = true)
    public List<NotaResponseDTO> listarPorAvaliacao(Long avaliacaoId) {
        return mapper.toResponseList(notaRepository.findByAvaliacaoId(avaliacaoId));
    }

    /**
     * Atualiza uma nota.
     *
     * FLUXO:
     * 1. Carrega a nota do banco (ou 404)
     * 2. Resolve matrícula e avaliação do DTO
     * 3. existsByMatriculaIdAndAvaliacaoIdAndIdNot -> rejeita se OUTRA nota usa a combinação
     * 4. mapper.updateEntity -> copia campos
     * 5. save -> UPDATE
     */
    @Transactional
    public NotaResponseDTO atualizar(Long id, NotaRequestDTO dto) {
        Nota nota = notaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Nota não encontrada: id " + id));

        Matricula matricula = buscarMatricula(dto.matriculaId());
        Avaliacao avaliacao = buscarAvaliacao(dto.avaliacaoId());

        // IdNot = ignora a própria nota na verificação de duplicata
        if (notaRepository.existsByMatriculaIdAndAvaliacaoIdAndIdNot(
                dto.matriculaId(), dto.avaliacaoId(), id)) {
            throw new RegraNegocioException(
                    "Já existe uma nota desse aluno nessa avaliação");
        }

        mapper.updateEntity(nota, dto, matricula, avaliacao);
        return mapper.toResponse(notaRepository.save(nota));
    }

    /** Exclui uma nota do banco. */
    @Transactional
    public void excluir(Long id) {
        Nota nota = notaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Nota não encontrada: id " + id));
        notaRepository.delete(nota); // DELETE
    }

    // ---------- métodos auxiliares ----------

    /** Busca a Matricula pelo id ou lança 404. */
    private Matricula buscarMatricula(Long matriculaId) {
        return matriculaRepository.findById(matriculaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matrícula não encontrada: id " + matriculaId));
    }

    /** Busca a Avaliacao pelo id ou lança 404. */
    private Avaliacao buscarAvaliacao(Long avaliacaoId) {
        return avaliacaoRepository.findById(avaliacaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Avaliação não encontrada: id " + avaliacaoId));
    }
}
