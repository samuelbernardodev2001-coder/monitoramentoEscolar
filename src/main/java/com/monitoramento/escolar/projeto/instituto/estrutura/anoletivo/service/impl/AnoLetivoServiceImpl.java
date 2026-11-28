package com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.service.impl;

import com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.dto.AnoLetivoRequestDTO;
import com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.dto.AnoLetivoResponseDTO;
import com.monitoramento.escolar.projeto.exceptions.RecursoNaoEncontradoException;
import com.monitoramento.escolar.projeto.exceptions.RegraNegocioException;
import com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.mapper.AnoLetivoMapper;
import com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.model.AnoLetivo;
import com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.repository.AnoLetivoRepository;
import com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.service.AnoLetivoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * Implementação do AnoLetivoService — onde mora a REGRA DE NEGÓCIO.
 *
 * RESPONSABILIDADE:
 * - Receber DTOs do controller
 * - Validar regras (datas, duplicidade, ativo único)
 * - Chamar repository (banco) e mapper (conversões)
 * - Devolver DTOs pro controller
 *
 * ANOTAÇÕES:
 * - @Service -> Spring registra como bean (componente de negócio)
 * - @RequiredArgsConstructor (Lombok) -> gera construtor com os campos 'final'.
 *   É assim que o Spring injeta repository e mapper (injeção por construtor,
 *   o jeito recomendado — mais testável que @Autowired em campo).
 */
@Service
@RequiredArgsConstructor
public class AnoLetivoServiceImpl implements AnoLetivoService {

    private final AnoLetivoRepository repository; // Acesso ao banco de dados
    private final AnoLetivoMapper mapper;         // Conversões DTO <-> Entity

    /**
     * Cria um novo ano letivo.
     *
     * @Transactional -> tudo acontece numa transação: ou salva tudo ou nada.
     *                   Se der erro no meio, o banco desfaz automaticamente.
     *
     * FLUXO:
     * 1. validarDatas -> garante dataFim > dataInicio
     * 2. existsByAno -> rejeita ano duplicado
     * 3. se ativo -> desativaOutros(null) -> garante só UM ativo
     * 4. mapper.toEntity -> converte DTO pra entidade
     * 5. repository.save -> INSERT no banco
     * 6. mapper.toResponse -> converte de volta pra DTO e retorna
     */
    @Override
    @Transactional
    public AnoLetivoResponseDTO criar(AnoLetivoRequestDTO dto) {
        validarDatas(dto); // Regra 1: datas coerentes

        if (repository.existsByAno(dto.ano())) { // Regra 2: ano não pode repetir
            throw new RegraNegocioException("Já existe um ano letivo cadastrado para " + dto.ano());
        }

        if (dto.ativo()) { // Regra 3: se o novo é ativo, desativa os outros
            desativarOutros(null); // null = não ignora nenhum (criação, não tem id ainda)
        }

        AnoLetivo salvo = repository.save(mapper.toEntity(dto)); // INSERT no banco
        return mapper.toResponse(salvo); // Entity -> DTO pro cliente
    }

    /**
     * Busca ano letivo por id.
     * @Transactional(readOnly = true) -> transação só de leitura:
     * mais performática, o Hibernate não rastreia mudanças.
     */
    @Transactional(readOnly = true)
    public AnoLetivoResponseDTO buscarPorId(Long id) {
        return mapper.toResponse(buscarEntidade(id)); // busca entity -> converte -> retorna
    }

    /**
     * Busca o ano letivo ATIVO (o vigente).
     * Se não existir nenhum ativo, lança RecursoNaoEncontradoException (404).
     */
    @Transactional(readOnly = true)
    public AnoLetivoResponseDTO buscarAtivo() {
        AnoLetivo ativo = repository.findFirstByAtivoTrue()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Nenhum ano letivo ativo no momento"));
        return mapper.toResponse(ativo);
    }

    /** Lista todos os anos letivos, convertidos pra DTO. */
    @Transactional(readOnly = true)
    public List<AnoLetivoResponseDTO> listar() {
        return mapper.toResponseList(repository.findAll()); // findAll() -> todas as entidades -> converte lista
    }

    /**
     * Lista paginado. Pageable vem do controller (?page=0&size=10&sort=ano).
     * .map(mapper::toResponse) converte cada item da Page pra DTO,
     * mantendo os metadados de paginação (totalElements, totalPages...).
     */
    @Transactional(readOnly = true)
    public Page<AnoLetivoResponseDTO> listarPaginado(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toResponse);
    }

    /**
     * Atualiza um ano letivo existente.
     *
     * FLUXO:
     * 1. validarDatas -> datas coerentes
     * 2. buscarEntidade -> carrega a entidade do banco (ou 404)
     * 3. existsByAnoAndIdNot -> rejeita se OUTRO registro já usa o ano
     * 4. se ativo -> desativa os outros (ignorando o próprio id)
     * 5. mapper.updateEntity -> copia campos do DTO pra entidade
     * 6. repository.save -> UPDATE no banco
     */
    @Transactional
    public AnoLetivoResponseDTO atualizar(Long id, AnoLetivoRequestDTO dto) {
        validarDatas(dto);

        AnoLetivo anoLetivo = buscarEntidade(id); // carrega do banco ou lança 404

        if (repository.existsByAnoAndIdNot(dto.ano(), id)) { // outro registro com mesmo ano?
            throw new RegraNegocioException("Já existe um ano letivo cadastrado para " + dto.ano());
        }

        if (dto.ativo()) {
            desativarOutros(id); // id = ignora o próprio registro ao desativar outros
        }

        mapper.updateEntity(anoLetivo, dto); // copia campos do DTO pra entidade
        return mapper.toResponse(repository.save(anoLetivo)); // UPDATE + converte
    }

    /**
     * Ativa um ano letivo.
     * REGRA: só pode haver UM ativo -> primeiro desativa todos os outros,
     * depois ativa esse. Tudo na mesma transação.
     */
    @Transactional
    public AnoLetivoResponseDTO ativar(Long id) {
        AnoLetivo anoLetivo = buscarEntidade(id);
        desativarOutros(id);        // desativa todos exceto esse
        anoLetivo.setAtivo(true);   // ativa esse
        return mapper.toResponse(repository.save(anoLetivo));
    }

    /** Desativa um ano letivo (simplesmente seta ativo=false). */
    @Transactional
    public AnoLetivoResponseDTO desativar(Long id) {
        AnoLetivo anoLetivo = buscarEntidade(id);
        anoLetivo.setAtivo(false);
        return mapper.toResponse(repository.save(anoLetivo));
    }

    /**
     * Exclui um ano letivo.
     * REGRA DE NEGÓCIO: não pode excluir o ano ATIVO —
     * desative primeiro. Isso evita ficar sem ano vigente por acidente.
     */
    @Transactional
    public void excluir(Long id) {
        AnoLetivo anoLetivo = buscarEntidade(id);

        if (anoLetivo.isAtivo()) {
            throw new RegraNegocioException("Não é possível excluir o ano letivo ativo. Desative-o primeiro.");
        }

        repository.delete(anoLetivo); // DELETE no banco
    }

    // ---------- métodos auxiliares (privados, só uso interno) ----------

    /**
     * Busca a entidade pelo id ou lança exceção se não existir.
     * Centraliza o "findById + orElseThrow" pra não repetir em todo método.
     * findById retorna Optional -> orElseThrow converte "vazio" em erro 404.
     */
    private AnoLetivo buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ano letivo não encontrado: id " + id));
    }

    /**
     * Valida que a data de fim é posterior à data de início.
     * isAfter retorna false se dataFim <= dataInicio -> erro.
     * Lança RegraNegocioException (erro de negócio, não de sintaxe).
     */
    private void validarDatas(AnoLetivoRequestDTO dto) {
        if (!dto.dataFim().isAfter(dto.dataInicio())) {
            throw new RegraNegocioException("A data de fim deve ser posterior à data de início");
        }
    }

    /**
     * Desativa TODOS os anos letivos ativos, exceto o de id 'idIgnorado'.
     *
     * COMO FUNCIONA:
     * - findAllByAtivoTrue() -> pega todos que estão ativos
     * - .filter(a -> !Objects.equals(a.getId(), idIgnorado)) -> pula o ignorado
     *   (Objects.equals trata null com segurança — na criação idIgnorado é null)
     * - .forEach(a -> a.setAtivo(false)) -> desativa cada um
     *
     * POR QUE? -> Garante a regra "só um ano letivo ativo por vez".
     * Como está dentro de @Transactional, as mudanças são salvas juntas no commit.
     */
    private void desativarOutros(Long idIgnorado) {
        repository.findAllByAtivoTrue().stream()
                .filter(a -> !Objects.equals(a.getId(), idIgnorado))
                .forEach(a -> a.setAtivo(false));
    }
}