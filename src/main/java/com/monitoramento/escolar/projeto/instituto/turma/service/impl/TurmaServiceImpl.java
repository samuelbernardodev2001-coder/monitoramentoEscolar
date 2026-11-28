package com.monitoramento.escolar.projeto.instituto.turma.service.impl;

import com.monitoramento.escolar.projeto.exceptions.RecursoNaoEncontradoException;
import com.monitoramento.escolar.projeto.exceptions.RegraNegocioException;
import com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.model.AnoLetivo;
import com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.repository.AnoLetivoRepository;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.model.Serie;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.repository.SerieRepository;
import com.monitoramento.escolar.projeto.instituto.turma.dto.TurmaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.turma.dto.TurmaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.turma.mapper.TurmaMapper;
import com.monitoramento.escolar.projeto.instituto.turma.model.Turma;
import com.monitoramento.escolar.projeto.instituto.turma.repository.TurmaRepository;
import com.monitoramento.escolar.projeto.instituto.turma.service.TurmaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementação do TurmaService — regra de negócio de Turma.
 *
 * RESPONSABILIDADE:
 * - Receber TurmaRequestDTO (com IDs) do controller
 * - Resolver serieId -> Serie e anoLetivoId -> AnoLetivo no banco
 * - Validar unicidade: série + turno + ano letivo não pode repetir
 * - Chamar mapper e repository
 * - Devolver TurmaResponseDTO
 *
 * POR QUE 3 REPOSITORIES?
 * - TurmaRepository  -> CRUD da turma
 * - SerieRepository  -> buscar a série dona da turma
 * - AnoLetivoRepository -> buscar o ano letivo da turma
 *
 * ANOTAÇÕES:
 * - @Service -> bean de negócio do Spring
 * - @RequiredArgsConstructor -> injeta os 4 campos 'final' via construtor
 */
@Service
@RequiredArgsConstructor
public class TurmaServiceImpl implements TurmaService {

    private final TurmaRepository turmaRepository;       // CRUD de turma
    private final SerieRepository serieRepository;       // buscar a série
    private final AnoLetivoRepository anoLetivoRepository; // buscar o ano letivo
    private final TurmaMapper mapper;                    // conversões DTO <-> Entity

    /**
     * Cria uma turma.
     *
     * FLUXO:
     * 1. buscarSerie + buscarAnoLetivo -> resolve os IDs em entidades (404 se não achar)
     * 2. existsBySerieIdAndTurnoAndAnoLetivoId -> rejeita duplicata
     * 3. mapper.toEntity -> monta a Turma com os vínculos
     * 4. repository.save -> INSERT
     * 5. mapper.toResponse -> entity vira DTO
     */
    @Override
    @Transactional
    public TurmaResponseDTO criar(TurmaRequestDTO dto) {
        Serie serie = buscarSerie(dto.serieId());       // 1a. resolve série
        AnoLetivo anoLetivo = buscarAnoLetivo(dto.anoLetivoId()); // 1b. resolve ano letivo

        // 2. Regra: mesma série + mesmo turno + mesmo ano = duplicata
        if (turmaRepository.existsBySerieIdAndTurnoAndAnoLetivoId(
                dto.serieId(), dto.turno(), dto.anoLetivoId())) {
            throw new RegraNegocioException(
                    "Já existe uma turma de " + dto.turno() + " para essa série nesse ano letivo");
        }

        Turma salva = turmaRepository.save(mapper.toEntity(dto, serie, anoLetivo)); // 3+4
        return mapper.toResponse(salva); // 5
    }

    /** Busca turma por id. readOnly = true -> otimização de leitura. */
    @Transactional(readOnly = true)
    public TurmaResponseDTO buscarPorId(Long id) {
        Turma turma = turmaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Turma não encontrada: id " + id));
        return mapper.toResponse(turma); // acessa serie/anoLetivo lazy dentro da transação
    }

    /** Lista todas as turmas. */
    @Transactional(readOnly = true)
    public List<TurmaResponseDTO> listar() {
        return mapper.toResponseList(turmaRepository.findAll());
    }

    /** Lista turmas de uma série específica. */
    @Transactional(readOnly = true)
    public List<TurmaResponseDTO> listarPorSerie(Long serieId) {
        return mapper.toResponseList(turmaRepository.findBySerieId(serieId));
    }

    /** Lista turmas de um ano letivo específico. */
    @Transactional(readOnly = true)
    public List<TurmaResponseDTO> listarPorAnoLetivo(Long anoLetivoId) {
        return mapper.toResponseList(turmaRepository.findByAnoLetivoId(anoLetivoId));
    }

    /**
     * Atualiza uma turma.
     *
     * FLUXO:
     * 1. Carrega a turma do banco (ou 404)
     * 2. Resolve série e ano letivo do DTO
     * 3. existsBy...AndIdNot -> rejeita se OUTRA turma usa a combinação
     * 4. mapper.updateEntity -> copia campos
     * 5. save -> UPDATE
     */
    @Transactional
    public TurmaResponseDTO atualizar(Long id, TurmaRequestDTO dto) {
        Turma turma = turmaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Turma não encontrada: id " + id));

        Serie serie = buscarSerie(dto.serieId());
        AnoLetivo anoLetivo = buscarAnoLetivo(dto.anoLetivoId());

        // IdNot = ignora a própria turma na verificação de duplicata
        if (turmaRepository.existsBySerieIdAndTurnoAndAnoLetivoIdAndIdNot(
                dto.serieId(), dto.turno(), dto.anoLetivoId(), id)) {
            throw new RegraNegocioException(
                    "Já existe uma turma de " + dto.turno() + " para essa série nesse ano letivo");
        }

        mapper.updateEntity(turma, dto, serie, anoLetivo);
        return mapper.toResponse(turmaRepository.save(turma));
    }

    /** Exclui uma turma do banco. */
    @Transactional
    public void excluir(Long id) {
        Turma turma = turmaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Turma não encontrada: id " + id));
        turmaRepository.delete(turma); // DELETE
    }

    // ---------- métodos auxiliares ----------

    /** Busca a Série pelo id ou lança 404. */
    private Serie buscarSerie(Long serieId) {
        return serieRepository.findById(serieId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Série não encontrada: id " + serieId));
    }

    /** Busca o AnoLetivo pelo id ou lança 404. */
    private AnoLetivo buscarAnoLetivo(Long anoLetivoId) {
        return anoLetivoRepository.findById(anoLetivoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ano letivo não encontrado: id " + anoLetivoId));
    }
}
