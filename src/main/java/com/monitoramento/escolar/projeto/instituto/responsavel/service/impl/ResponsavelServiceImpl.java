package com.monitoramento.escolar.projeto.instituto.responsavel.service.impl;

import com.monitoramento.escolar.projeto.exceptions.RecursoNaoEncontradoException;
import com.monitoramento.escolar.projeto.exceptions.RegraNegocioException;
import com.monitoramento.escolar.projeto.instituto.responsavel.dto.ResponsavelRequestDTO;
import com.monitoramento.escolar.projeto.instituto.responsavel.dto.ResponsavelResponseDTO;
import com.monitoramento.escolar.projeto.instituto.responsavel.mapper.ResponsavelMapper;
import com.monitoramento.escolar.projeto.instituto.responsavel.model.Responsavel;
import com.monitoramento.escolar.projeto.instituto.responsavel.repository.ResponsavelRepository;
import com.monitoramento.escolar.projeto.instituto.responsavel.service.ResponsavelService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementação do ResponsavelService — regra de negócio de Responsável.
 *
 * RESPONSABILIDADE:
 * - Receber ResponsavelRequestDTO do controller
 * - Validar CPF duplicado (só quando informado)
 * - Chamar mapper e repository
 * - Devolver ResponsavelResponseDTO
 *
 * ANOTAÇÕES:
 * - @Service -> bean de negócio do Spring
 * - @RequiredArgsConstructor -> injeta os 2 campos 'final' via construtor
 */
@Service
@RequiredArgsConstructor
public class ResponsavelServiceImpl implements ResponsavelService {

    private final ResponsavelRepository repository; // Acesso ao banco
    private final ResponsavelMapper mapper;         // Conversões DTO <-> Entity

    /**
     * Cria um responsável.
     *
     * FLUXO:
     * 1. existsByCpf -> rejeita CPF duplicado (se informado)
     * 2. mapper.toEntity -> DTO vira entidade
     * 3. repository.save -> INSERT
     * 4. mapper.toResponse -> entity vira DTO
     */
    @Override
    @Transactional
    public ResponsavelResponseDTO criar(ResponsavelRequestDTO dto) {
        // Só valida CPF se foi informado
        if (dto.cpf() != null && !dto.cpf().isBlank() && repository.existsByCpf(dto.cpf())) {
            throw new RegraNegocioException("Já existe um responsável cadastrado com o CPF: " + dto.cpf());
        }

        Responsavel salvo = repository.save(mapper.toEntity(dto)); // INSERT
        return mapper.toResponse(salvo); // entity -> DTO
    }

    /** Busca responsável por id. readOnly = true -> otimização de leitura. */
    @Transactional(readOnly = true)
    public ResponsavelResponseDTO buscarPorId(Long id) {
        Responsavel responsavel = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Responsável não encontrado: id " + id));
        return mapper.toResponse(responsavel);
    }

    /** Lista todos os responsáveis. */
    @Transactional(readOnly = true)
    public List<ResponsavelResponseDTO> listar() {
        return mapper.toResponseList(repository.findAll());
    }

    /**
     * Atualiza um responsável.
     *
     * FLUXO:
     * 1. buscarEntidade -> carrega do banco ou 404
     * 2. existsByCpfAndIdNot -> rejeita se OUTRO responsável usa o CPF
     * 3. mapper.updateEntity -> copia campos do DTO
     * 4. repository.save -> UPDATE
     */
    @Transactional
    public ResponsavelResponseDTO atualizar(Long id, ResponsavelRequestDTO dto) {
        Responsavel responsavel = buscarEntidade(id); // carrega ou lança 404

        if (dto.cpf() != null && !dto.cpf().isBlank()
                && repository.existsByCpfAndIdNot(dto.cpf(), id)) {
            throw new RegraNegocioException("Já existe um responsável cadastrado com o CPF: " + dto.cpf());
        }

        mapper.updateEntity(responsavel, dto); // atualiza campos
        return mapper.toResponse(repository.save(responsavel)); // UPDATE + converte
    }

    /** Exclui um responsável do banco. */
    @Transactional
    public void excluir(Long id) {
        Responsavel responsavel = buscarEntidade(id);
        repository.delete(responsavel); // DELETE
    }

    // ---------- método auxiliar ----------

    /**
     * Busca a entidade pelo id ou lança 404.
     * Centraliza o findById + orElseThrow pra não repetir.
     */
    private Responsavel buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Responsável não encontrado: id " + id));
    }
}
