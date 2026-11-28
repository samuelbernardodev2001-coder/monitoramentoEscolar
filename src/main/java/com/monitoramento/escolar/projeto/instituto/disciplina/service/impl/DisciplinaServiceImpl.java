package com.monitoramento.escolar.projeto.instituto.disciplina.service.impl;

import com.monitoramento.escolar.projeto.exceptions.RecursoNaoEncontradoException;
import com.monitoramento.escolar.projeto.exceptions.RegraNegocioException;
import com.monitoramento.escolar.projeto.instituto.disciplina.dto.DisciplinaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.disciplina.dto.DisciplinaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.disciplina.mapper.DisciplinaMapper;
import com.monitoramento.escolar.projeto.instituto.disciplina.model.Disciplina;
import com.monitoramento.escolar.projeto.instituto.disciplina.repository.DisciplinaRepository;
import com.monitoramento.escolar.projeto.instituto.disciplina.service.DisciplinaService;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.model.Serie;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.repository.SerieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementação do DisciplinaService — regra de negócio de Disciplina.
 *
 * RESPONSABILIDADE:
 * - Receber DisciplinaRequestDTO (com serieId) do controller
 * - Resolver serieId -> Serie no banco
 * - Validar unicidade: nome + série não pode repetir
 * - Chamar mapper e repository
 * - Devolver DisciplinaResponseDTO
 *
 * POR QUE 2 REPOSITORIES?
 * - DisciplinaRepository -> CRUD da disciplina
 * - SerieRepository      -> buscar a série dona da disciplina
 *
 * ANOTAÇÕES:
 * - @Service -> bean de negócio do Spring
 * - @RequiredArgsConstructor -> injeta os 3 campos 'final' via construtor
 */
@Service
@RequiredArgsConstructor
public class DisciplinaServiceImpl implements DisciplinaService {

    private final DisciplinaRepository disciplinaRepository; // CRUD de disciplina
    private final SerieRepository serieRepository;           // buscar a série
    private final DisciplinaMapper mapper;                   // conversões DTO <-> Entity

    /**
     * Cria uma disciplina.
     *
     * FLUXO:
     * 1. buscarSerie -> resolve serieId em entidade (404 se não achar)
     * 2. existsByNomeAndSerieId -> rejeita duplicata
     * 3. mapper.toEntity -> monta a Disciplina com o vínculo
     * 4. repository.save -> INSERT
     * 5. mapper.toResponse -> entity vira DTO
     */
    @Override
    @Transactional
    public DisciplinaResponseDTO criar(DisciplinaRequestDTO dto) {
        Serie serie = buscarSerie(dto.serieId()); // 1. resolve a série

        // 2. Regra: mesmo nome + mesma série = duplicata
        if (disciplinaRepository.existsByNomeAndSerieId(dto.nome(), dto.serieId())) {
            throw new RegraNegocioException(
                    "Já existe uma disciplina '" + dto.nome() + "' cadastrada nessa série");
        }

        Disciplina salva = disciplinaRepository.save(mapper.toEntity(dto, serie)); // 3+4
        return mapper.toResponse(salva); // 5
    }

    /** Busca disciplina por id. readOnly = true -> otimização de leitura. */
    @Transactional(readOnly = true)
    public DisciplinaResponseDTO buscarPorId(Long id) {
        Disciplina disciplina = disciplinaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada: id " + id));
        return mapper.toResponse(disciplina); // acessa serie lazy dentro da transação
    }

    /** Lista todas as disciplinas. */
    @Transactional(readOnly = true)
    public List<DisciplinaResponseDTO> listar() {
        return mapper.toResponseList(disciplinaRepository.findAll());
    }

    /** Lista disciplinas de uma série específica. */
    @Transactional(readOnly = true)
    public List<DisciplinaResponseDTO> listarPorSerie(Long serieId) {
        return mapper.toResponseList(disciplinaRepository.findBySerieId(serieId));
    }

    /**
     * Atualiza uma disciplina.
     *
     * FLUXO:
     * 1. Carrega a disciplina do banco (ou 404)
     * 2. Resolve a série do DTO
     * 3. existsByNomeAndSerieIdAndIdNot -> rejeita se OUTRA disciplina usa nome+série
     * 4. mapper.updateEntity -> copia campos
     * 5. save -> UPDATE
     */
    @Transactional
    public DisciplinaResponseDTO atualizar(Long id, DisciplinaRequestDTO dto) {
        Disciplina disciplina = disciplinaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada: id " + id));

        Serie serie = buscarSerie(dto.serieId());

        // IdNot = ignora a própria disciplina na verificação de duplicata
        if (disciplinaRepository.existsByNomeAndSerieIdAndIdNot(dto.nome(), dto.serieId(), id)) {
            throw new RegraNegocioException(
                    "Já existe uma disciplina '" + dto.nome() + "' cadastrada nessa série");
        }

        mapper.updateEntity(disciplina, dto, serie);
        return mapper.toResponse(disciplinaRepository.save(disciplina));
    }

    /** Exclui uma disciplina do banco. */
    @Transactional
    public void excluir(Long id) {
        Disciplina disciplina = disciplinaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada: id " + id));
        disciplinaRepository.delete(disciplina); // DELETE
    }

    // ---------- método auxiliar ----------

    /** Busca a Série pelo id ou lança 404. */
    private Serie buscarSerie(Long serieId) {
        return serieRepository.findById(serieId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Série não encontrada: id " + serieId));
    }
}
