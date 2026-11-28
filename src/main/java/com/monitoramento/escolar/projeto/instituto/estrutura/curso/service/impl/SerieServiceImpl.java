package com.monitoramento.escolar.projeto.instituto.estrutura.curso.service.impl;

import com.monitoramento.escolar.projeto.exceptions.RecursoNaoEncontradoException;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.dto.SerieRequestDTO;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.dto.SerieResponseDTO;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.mapper.SerieMapper;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.model.Curso;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.model.Serie;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.repository.CursoRepository;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.repository.SerieRepository;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.service.SerieService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementação do SerieService — regra de negócio de Série.
 *
 * RESPONSABILIDADE:
 * - Receber cursoId + nome do controller
 * - Buscar o Curso no banco (o DTO pede a entidade Curso)
 * - Montar o SerieRequestDTO internamente
 * - Chamar mapper e repository
 * - Devolver SerieResponseDTO
 *
 * POR QUE BUSCAR O CURSO AQUI?
 * - O SerieRequestDTO tem campo 'Curso curso' (entidade).
 * - O cliente HTTP não pode enviar uma entidade JPA no JSON —
 *   ele só manda o cursoId.
 * - Então o service faz a ponte: cursoId -> CursoRepository -> Curso -> DTO.
 *
 * ANOTAÇÕES:
 * - @Service -> bean de negócio do Spring
 * - @RequiredArgsConstructor -> injeta os 3 campos 'final' via construtor
 */
@Service
@RequiredArgsConstructor
public class SerieServiceImpl implements SerieService {

    private final SerieRepository serieRepository; // Acesso à tabela serie
    private final CursoRepository cursoRepository; // Pra buscar o curso dono
    private final SerieMapper mapper;              // Conversões DTO <-> Entity

    /**
     * Cria uma série dentro de um curso.
     *
     * FLUXO:
     * 1. buscarCurso(cursoId) -> carrega o Curso do banco (ou 404)
     * 2. Monta SerieRequestDTO(nome, curso) -> o DTO exige a entidade
     * 3. mapper.toEntity -> DTO vira Serie com o vínculo já setado
     * 4. serieRepository.save -> INSERT (a FK curso_id é gravada)
     * 5. mapper.toResponse -> entity vira DTO e retorna
     */
    @Override
    @Transactional
    public SerieResponseDTO criar(Long cursoId, String nome) {
        Curso curso = buscarCurso(cursoId); // 1. carrega o curso dono

        // 2. monta o DTO que o mapper espera (record: new SerieRequestDTO(nome, curso))
        SerieRequestDTO dto = new SerieRequestDTO(nome, curso);

        Serie salva = serieRepository.save(mapper.toEntity(dto)); // 3+4. INSERT
        return mapper.toResponse(salva); // 5. entity -> DTO
    }

    /**
     * Busca série por id.
     * @Transactional(readOnly = true) -> leitura, mais performático.
     */
    @Transactional(readOnly = true)
    public SerieResponseDTO buscarPorId(Long id) {
        Serie serie = serieRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Série não encontrada: id " + id));
        return mapper.toResponse(serie);
    }

    /**
     * Lista todas as séries de um curso.
     *
     * Usa findByCursoId (derived query) -> WHERE curso_id = ?
     * Depois converte cada entidade pro DTO.
     */
    @Transactional(readOnly = true)
    public List<SerieResponseDTO> listarPorCurso(Long cursoId) {
        return mapper.toResponseList(serieRepository.findByCursoId(cursoId));
    }

    /**
     * Atualiza uma série.
     *
     * FLUXO:
     * 1. Carrega a série do banco (ou 404)
     * 2. Se cursoId foi informado, busca o novo curso
     *    (permite "mover" a série de um curso pra outro)
     * 3. Monta DTO e chama mapper.updateEntity
     * 4. save -> UPDATE
     */
    @Transactional
    public SerieResponseDTO atualizar(Long id, Long cursoId, String nome) {
        Serie serie = serieRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Série não encontrada: id " + id));

        // Se o cliente mandou um cursoId diferente, busca o novo curso.
        // Se mandou null, mantém o curso atual da série.
        Curso curso = cursoId != null ? buscarCurso(cursoId) : serie.getCurso();

        SerieRequestDTO dto = new SerieRequestDTO(nome, curso);
        mapper.updateEntity(serie, dto); // copia nome + curso pra entidade

        return mapper.toResponse(serieRepository.save(serie)); // UPDATE
    }

    /** Exclui uma série do banco. */
    @Transactional
    public void excluir(Long id) {
        Serie serie = serieRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Série não encontrada: id " + id));
        serieRepository.delete(serie); // DELETE
    }

    // ---------- métodos auxiliares ----------

    /**
     * Busca o Curso pelo id ou lança 404.
     * Centraliza o findById + orElseThrow.
     */
    private Curso buscarCurso(Long cursoId) {
        return cursoRepository.findById(cursoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Curso não encontrado: id " + cursoId));
    }
}
