package com.monitoramento.escolar.projeto.instituto.avaliacao.service.impl;

import com.monitoramento.escolar.projeto.exceptions.RecursoNaoEncontradoException;
import com.monitoramento.escolar.projeto.exceptions.RegraNegocioException;
import com.monitoramento.escolar.projeto.instituto.avaliacao.dto.AvaliacaoRequestDTO;
import com.monitoramento.escolar.projeto.instituto.avaliacao.dto.AvaliacaoResponseDTO;
import com.monitoramento.escolar.projeto.instituto.avaliacao.mapper.AvaliacaoMapper;
import com.monitoramento.escolar.projeto.instituto.avaliacao.model.Avaliacao;
import com.monitoramento.escolar.projeto.instituto.avaliacao.repository.AvaliacaoRepository;
import com.monitoramento.escolar.projeto.instituto.avaliacao.service.AvaliacaoService;
import com.monitoramento.escolar.projeto.instituto.disciplina.model.TurmaDisciplina;
import com.monitoramento.escolar.projeto.instituto.disciplina.repository.TurmaDisciplinaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementação do AvaliacaoService — regra de negócio de Avaliação.
 *
 * RESPONSABILIDADE:
 * - Receber AvaliacaoRequestDTO (com turmaDisciplinaId) do controller
 * - Resolver turmaDisciplinaId -> TurmaDisciplina no banco
 * - Validar unicidade: título+tipo+data+vínculo não pode repetir
 * - Chamar mapper e repository
 * - Devolver AvaliacaoResponseDTO
 *
 * POR QUE TurmaDisciplinaRepository?
 * - A avaliação pertence a um vínculo turma-disciplina, não
 *   diretamente a turma ou disciplina. Isso garante que a disciplina
 *   realmente faz parte daquela turma.
 *
 * ANOTAÇÕES:
 * - @Service -> bean de negócio do Spring
 * - @RequiredArgsConstructor -> injeta os 3 campos 'final' via construtor
 */
@Service
@RequiredArgsConstructor
public class AvaliacaoServiceImpl implements AvaliacaoService {

    private final AvaliacaoRepository avaliacaoRepository;       // CRUD de avaliação
    private final TurmaDisciplinaRepository vinculoRepository;   // buscar o vínculo turma-disciplina
    private final AvaliacaoMapper mapper;                        // conversões DTO <-> Entity

    /**
     * Cria uma avaliação.
     *
     * FLUXO:
     * 1. buscarVinculo -> resolve turmaDisciplinaId (404 se não achar)
     * 2. existsByTituloAndTipoAndDataAndTurmaDisciplinaId -> rejeita duplicata
     * 3. mapper.toEntity -> monta a Avaliacao com o vínculo
     * 4. repository.save -> INSERT
     * 5. mapper.toResponse -> entity vira DTO
     */
    @Override
    @Transactional
    public AvaliacaoResponseDTO criar(AvaliacaoRequestDTO dto) {
        TurmaDisciplina vinculo = buscarVinculo(dto.turmaDisciplinaId()); // 1. resolve o vínculo

        // 2. Regra: mesmo título+tipo+data+vínculo = duplicata
        if (avaliacaoRepository.existsByTituloAndTipoAndDataAndTurmaDisciplinaId(
                dto.titulo(), dto.tipo(), dto.data(), dto.turmaDisciplinaId())) {
            throw new RegraNegocioException(
                    "Já existe uma avaliação '" + dto.titulo() + "' com esses dados nesse vínculo");
        }

        Avaliacao salva = avaliacaoRepository.save(mapper.toEntity(dto, vinculo)); // 3+4
        return mapper.toResponse(salva); // 5
    }

    /** Busca avaliação por id. readOnly = true -> otimização de leitura. */
    @Transactional(readOnly = true)
    public AvaliacaoResponseDTO buscarPorId(Long id) {
        Avaliacao avaliacao = avaliacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Avaliação não encontrada: id " + id));
        return mapper.toResponse(avaliacao); // acessa lazy dentro da transação
    }

    /** Lista avaliações de um vínculo turma-disciplina. */
    @Transactional(readOnly = true)
    public List<AvaliacaoResponseDTO> listarPorTurmaDisciplina(Long turmaDisciplinaId) {
        return mapper.toResponseList(avaliacaoRepository.findByTurmaDisciplinaId(turmaDisciplinaId));
    }

    /** Lista avaliações de uma disciplina (através dos vínculos). */
    @Transactional(readOnly = true)
    public List<AvaliacaoResponseDTO> listarPorDisciplina(Long disciplinaId) {
        return mapper.toResponseList(avaliacaoRepository.findByTurmaDisciplinaDisciplinaId(disciplinaId));
    }

    /**
     * Atualiza uma avaliação.
     *
     * FLUXO:
     * 1. Carrega a avaliação do banco (ou 404)
     * 2. Resolve o vínculo do DTO
     * 3. existsBy... -> rejeita se OUTRA avaliação usa a combinação
     * 4. mapper.updateEntity -> copia campos
     * 5. save -> UPDATE
     */
    @Transactional
    public AvaliacaoResponseDTO atualizar(Long id, AvaliacaoRequestDTO dto) {
        Avaliacao avaliacao = avaliacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Avaliação não encontrada: id " + id));

        TurmaDisciplina vinculo = buscarVinculo(dto.turmaDisciplinaId());

        // Verifica se OUTRA avaliação já usa título+tipo+data+vínculo.
        // O Optional permite ignorar a própria avaliação sendo atualizada.
        avaliacaoRepository.findByTituloAndTipoAndDataAndTurmaDisciplinaId(
                dto.titulo(), dto.tipo(), dto.data(), dto.turmaDisciplinaId())
                .filter(existente -> !existente.getId().equals(id)) // ignora a si mesma
                .ifPresent(existente -> {
                    throw new RegraNegocioException(
                            "Já existe uma avaliação '" + dto.titulo() + "' com esses dados nesse vínculo");
                });

        mapper.updateEntity(avaliacao, dto, vinculo);
        return mapper.toResponse(avaliacaoRepository.save(avaliacao));
    }

    /** Exclui uma avaliação do banco. */
    @Transactional
    public void excluir(Long id) {
        Avaliacao avaliacao = avaliacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Avaliação não encontrada: id " + id));
        avaliacaoRepository.delete(avaliacao); // DELETE
    }

    // ---------- método auxiliar ----------

    /** Busca o vínculo TurmaDisciplina pelo id ou lança 404. */
    private TurmaDisciplina buscarVinculo(Long turmaDisciplinaId) {
        return vinculoRepository.findById(turmaDisciplinaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Vínculo turma-disciplina não encontrado: id " + turmaDisciplinaId));
    }
}
