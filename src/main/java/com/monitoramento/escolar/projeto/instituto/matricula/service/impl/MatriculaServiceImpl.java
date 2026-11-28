package com.monitoramento.escolar.projeto.instituto.matricula.service.impl;

import com.monitoramento.escolar.projeto.exceptions.RecursoNaoEncontradoException;
import com.monitoramento.escolar.projeto.exceptions.RegraNegocioException;
import com.monitoramento.escolar.projeto.instituto.aluno.model.Aluno;
import com.monitoramento.escolar.projeto.instituto.aluno.repository.AlunoRepository;
import com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.model.AnoLetivo;
import com.monitoramento.escolar.projeto.instituto.matricula.dto.MatriculaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.matricula.dto.MatriculaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.matricula.mapper.MatriculaMapper;
import com.monitoramento.escolar.projeto.instituto.matricula.model.Matricula;
import com.monitoramento.escolar.projeto.instituto.matricula.model.StatusMatricula;
import com.monitoramento.escolar.projeto.instituto.matricula.repository.MatriculaRepository;
import com.monitoramento.escolar.projeto.instituto.matricula.service.MatriculaService;
import com.monitoramento.escolar.projeto.instituto.turma.model.Turma;
import com.monitoramento.escolar.projeto.instituto.turma.repository.TurmaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementação do MatriculaService — regra de negócio de Matrícula.
 *
 * RESPONSABILIDADE:
 * - Receber MatriculaRequestDTO (com alunoId + turmaId) do controller
 * - Resolver alunoId -> Aluno e turmaId -> Turma no banco
 * - Derivar anoLetivo da turma (turma.getAnoLetivo())
 * - Validar unicidade: aluno + turma + status não pode repetir
 * - Chamar mapper e repository
 * - Devolver MatriculaResponseDTO
 *
 * POR QUE 3 REPOSITORIES?
 * - MatriculaRepository -> CRUD da matrícula
 * - AlunoRepository     -> buscar o aluno
 * - TurmaRepository     -> buscar a turma (e dela extrai o ano letivo)
 *
 * ANOTAÇÕES:
 * - @Service -> bean de negócio do Spring
 * - @RequiredArgsConstructor -> injeta os 4 campos 'final' via construtor
 */
@Service
@RequiredArgsConstructor
public class MatriculaServiceImpl implements MatriculaService {

    private final MatriculaRepository matriculaRepository; // CRUD de matrícula
    private final AlunoRepository alunoRepository;         // buscar o aluno
    private final TurmaRepository turmaRepository;         // buscar a turma
    private final MatriculaMapper mapper;                  // conversões DTO <-> Entity

    /**
     * Cria uma matrícula.
     *
     * FLUXO:
     * 1. buscarAluno + buscarTurma -> resolve os IDs em entidades (404 se não achar)
     * 2. anoLetivo = turma.getAnoLetivo() -> deriva o ano letivo da turma
     * 3. existsByAlunoIdAndTurmaIdAndStatus -> rejeita duplicata
     * 4. mapper.toEntity -> monta a Matricula com os vínculos
     * 5. repository.save -> INSERT
     * 6. mapper.toResponse -> entity vira DTO
     */
    @Override
    @Transactional
    public MatriculaResponseDTO criar(MatriculaRequestDTO dto) {
        Aluno aluno = buscarAluno(dto.alunoId());   // 1a. resolve o aluno
        Turma turma = buscarTurma(dto.turmaId());   // 1b. resolve a turma

        // 2. O ano letivo vem da turma — não do DTO
        AnoLetivo anoLetivo = turma.getAnoLetivo();

        // 3. Regra: mesmo aluno + mesma turma + mesmo status = duplicata
        if (matriculaRepository.existsByAlunoIdAndTurmaIdAndStatus(
                dto.alunoId(), dto.turmaId(), dto.status())) {
            throw new RegraNegocioException(
                    "Já existe uma matrícula com status " + dto.status() +
                    " para esse aluno nessa turma");
        }

        Matricula salva = matriculaRepository.save(
                mapper.toEntity(dto, aluno, turma, anoLetivo)); // 4+5
        return mapper.toResponse(salva); // 6
    }

    /** Busca matrícula por id. readOnly = true -> otimização de leitura. */
    @Transactional(readOnly = true)
    public MatriculaResponseDTO buscarPorId(Long id) {
        Matricula matricula = matriculaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matrícula não encontrada: id " + id));
        return mapper.toResponse(matricula); // acessa lazy dentro da transação
    }

    /** Lista todas as matrículas. */
    @Transactional(readOnly = true)
    public List<MatriculaResponseDTO> listar() {
        return mapper.toResponseList(matriculaRepository.findAll());
    }

    /** Lista matrículas de um aluno. */
    @Transactional(readOnly = true)
    public List<MatriculaResponseDTO> listarPorAluno(Long alunoId) {
        return mapper.toResponseList(matriculaRepository.findByAlunoId(alunoId));
    }

    /** Lista matrículas de uma turma. */
    @Transactional(readOnly = true)
    public List<MatriculaResponseDTO> listarPorTurma(Long turmaId) {
        return mapper.toResponseList(matriculaRepository.findByTurmaId(turmaId));
    }

    /** Lista matrículas ATIVAS de uma turma. */
    @Transactional(readOnly = true)
    public List<MatriculaResponseDTO> listarAtivasPorTurma(Long turmaId) {
        return mapper.toResponseList(
                matriculaRepository.findByTurmaIdAndStatus(turmaId, StatusMatricula.ATIVO));
    }

    /** Lista matrículas de um ano letivo. */
    @Transactional(readOnly = true)
    public List<MatriculaResponseDTO> listarPorAnoLetivo(Long anoLetivoId) {
        return mapper.toResponseList(matriculaRepository.findByAnoLetivoId(anoLetivoId));
    }

    /**
     * Atualiza uma matrícula.
     *
     * FLUXO:
     * 1. Carrega a matrícula do banco (ou 404)
     * 2. Resolve aluno e turma do DTO
     * 3. Deriva anoLetivo da turma
     * 4. existsBy...AndIdNot -> rejeita se OUTRA matrícula usa a combinação
     * 5. mapper.updateEntity -> copia campos
     * 6. save -> UPDATE
     */
    @Transactional
    public MatriculaResponseDTO atualizar(Long id, MatriculaRequestDTO dto) {
        Matricula matricula = matriculaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matrícula não encontrada: id " + id));

        Aluno aluno = buscarAluno(dto.alunoId());
        Turma turma = buscarTurma(dto.turmaId());
        AnoLetivo anoLetivo = turma.getAnoLetivo();

        // IdNot = ignora a própria matrícula na verificação de duplicata
        if (matriculaRepository.existsByAlunoIdAndTurmaIdAndStatusAndIdNot(
                dto.alunoId(), dto.turmaId(), dto.status(), id)) {
            throw new RegraNegocioException(
                    "Já existe uma matrícula com status " + dto.status() +
                    " para esse aluno nessa turma");
        }

        mapper.updateEntity(matricula, dto, aluno, turma, anoLetivo);
        return mapper.toResponse(matriculaRepository.save(matricula));
    }

    /** Exclui uma matrícula do banco. */
    @Transactional
    public void excluir(Long id) {
        Matricula matricula = matriculaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matrícula não encontrada: id " + id));
        matriculaRepository.delete(matricula); // DELETE
    }

    // ---------- métodos auxiliares ----------

    /** Busca o Aluno pelo id ou lança 404. */
    private Aluno buscarAluno(Long alunoId) {
        return alunoRepository.findById(alunoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado: id " + alunoId));
    }

    /** Busca a Turma pelo id ou lança 404. */
    private Turma buscarTurma(Long turmaId) {
        return turmaRepository.findById(turmaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Turma não encontrada: id " + turmaId));
    }
}
