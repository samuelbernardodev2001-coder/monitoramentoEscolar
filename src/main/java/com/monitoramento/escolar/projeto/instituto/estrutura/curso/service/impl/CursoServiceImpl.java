package com.monitoramento.escolar.projeto.instituto.estrutura.curso.service.impl;

import com.monitoramento.escolar.projeto.exceptions.RecursoNaoEncontradoException;
import com.monitoramento.escolar.projeto.exceptions.RegraNegocioException;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.dto.CursoRequestDTO;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.dto.CursoResponseDTO;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.mapper.CursoMapper;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.model.Curso;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.repository.CursoRepository;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.service.CursoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementação do CursoService — onde mora a REGRA DE NEGÓCIO de Curso.
 *
 * RESPONSABILIDADE:
 * - Receber DTOs do controller
 * - Validar regras (nome duplicado)
 * - Chamar repository (banco) e mapper (conversões)
 * - Devolver DTOs pro controller
 *
 * ANOTAÇÕES:
 * - @Service -> Spring registra como bean de negócio
 * - @RequiredArgsConstructor -> gera construtor com campos 'final',
 *   é assim que repository e mapper são injetados (injeção por construtor)
 */
@Service
@RequiredArgsConstructor
public class CursoServiceImpl implements CursoService {

    private final CursoRepository repository; // Acesso ao banco
    private final CursoMapper mapper;         // Conversões DTO <-> Entity

    /**
     * Cria um novo curso.
     *
     * @Transactional -> ou salva tudo ou nada.
     *
     * FLUXO:
     * 1. existsByNome -> rejeita nome duplicado
     * 2. mapper.toEntity -> DTO vira entidade
     * 3. repository.save -> INSERT no banco
     * 4. mapper.toResponse -> entity vira DTO e retorna
     */
    @Override
    @Transactional
    public CursoResponseDTO criar(CursoRequestDTO dto) {
        if (repository.existsByNome(dto.nome())) { // Regra: nome não pode repetir
            throw new RegraNegocioException("Já existe um curso cadastrado com o nome: " + dto.nome());
        }

        Curso salvo = repository.save(mapper.toEntity(dto)); // INSERT
        return mapper.toResponse(salvo); // entity -> DTO
    }

    /**
     * Busca curso por id.
     *
     * ATENÇÃO: o response inclui a lista de séries (CursoResponseDTO.series).
     * Por isso usamos findById dentro da transação — o lazy loading de
     * 'series' funciona porque ainda estamos na sessão do Hibernate.
     */
    @Transactional(readOnly = true)
    public CursoResponseDTO buscarPorId(Long id) {
        Curso curso = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Curso não encontrado: id " + id));
        return mapper.toResponse(curso); // Converte já com as séries carregadas
    }

    /**
     * Lista todos os cursos COM as séries.
     *
     * Usa findAllWithSeries() (JOIN FETCH) em vez de findAll():
     * - findAll() traria só os cursos; ao acessar getSeries() no mapper
     *   daria LazyInitializationException (sessão já fechada)
     *   ou N+1 (uma query por curso)
     * - findAllWithSeries() traz tudo numa query só
     */
    @Transactional(readOnly = true)
    public List<CursoResponseDTO> listar() {
        return mapper.toResponseList(repository.findAllWithSeries());
    }

    /**
     * Lista paginado.
     * ATENÇÃO: findAll(pageable) NÃO usa JOIN FETCH — as séries virão
     * lazy e podem falhar ao converter. Se precisar das séries na
     * paginação, crie uma query paginada com JOIN FETCH no repository.
     */
    @Transactional(readOnly = true)
    public Page<CursoResponseDTO> listarPaginado(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toResponse);
    }

    /**
     * Atualiza um curso existente.
     *
     * FLUXO:
     * 1. buscarEntidade -> carrega do banco ou 404
     * 2. existsByNomeAndIdNot -> rejeita se OUTRO curso usa o nome
     * 3. mapper.updateEntity -> copia campos do DTO
     * 4. repository.save -> UPDATE
     */
    @Transactional
    public CursoResponseDTO atualizar(Long id, CursoRequestDTO dto) {
        Curso curso = buscarEntidade(id); // carrega ou lança 404

        if (repository.existsByNomeAndIdNot(dto.nome(), id)) { // outro curso com mesmo nome?
            throw new RegraNegocioException("Já existe um curso cadastrado com o nome: " + dto.nome());
        }

        mapper.updateEntity(curso, dto); // atualiza campos
        return mapper.toResponse(repository.save(curso)); // UPDATE + converte
    }

    /**
     * Exclui um curso.
     *
     * ATENÇÃO: como Curso tem cascade = CascadeType.ALL + orphanRemoval,
     * deletar o curso DELETA todas as séries vinculadas automaticamente.
     * Isso é intencional — série sem curso não faz sentido.
     */
    @Transactional
    public void excluir(Long id) {
        Curso curso = buscarEntidade(id);
        repository.delete(curso); // DELETE — cascata remove as séries junto
    }

    // ---------- método auxiliar ----------

    /**
     * Busca a entidade pelo id ou lança 404.
     * Centraliza o findById + orElseThrow pra não repetir.
     */
    private Curso buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Curso não encontrado: id " + id));
    }
}
