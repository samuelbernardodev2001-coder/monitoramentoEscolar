package com.monitoramento.escolar.projeto.instituto.professor.service.impl;

import com.monitoramento.escolar.projeto.exceptions.RecursoNaoEncontradoException;
import com.monitoramento.escolar.projeto.exceptions.RegraNegocioException;
import com.monitoramento.escolar.projeto.instituto.professor.dto.ProfessorRequestDTO;
import com.monitoramento.escolar.projeto.instituto.professor.dto.ProfessorResponseDTO;
import com.monitoramento.escolar.projeto.instituto.professor.mapper.ProfessorMapper;
import com.monitoramento.escolar.projeto.instituto.professor.model.Professor;
import com.monitoramento.escolar.projeto.instituto.professor.repository.ProfessorRepository;
import com.monitoramento.escolar.projeto.instituto.professor.service.ProfessorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementação do ProfessorService — regra de negócio de Professor.
 *
 * RESPONSABILIDADE:
 * - Receber ProfessorRequestDTO do controller
 * - Validar CPF duplicado
 * - Chamar mapper e repository
 * - Devolver ProfessorResponseDTO
 *
 * ANOTAÇÕES:
 * - @Service -> bean de negócio do Spring
 * - @RequiredArgsConstructor -> injeta os 2 campos 'final' via construtor
 */
@Service
@RequiredArgsConstructor
public class ProfessorServiceImpl implements ProfessorService {

    private final ProfessorRepository repository; // Acesso ao banco
    private final ProfessorMapper mapper;         // Conversões DTO <-> Entity

    /**
     * Cria um professor.
     *
     * FLUXO:
     * 1. existsByCpf -> rejeita CPF duplicado (se informado)
     * 2. mapper.toEntity -> DTO vira entidade
     * 3. repository.save -> INSERT
     * 4. mapper.toResponse -> entity vira DTO
     */
    @Override
    @Transactional
    public ProfessorResponseDTO criar(ProfessorRequestDTO dto) {
        // Só valida CPF se foi informado (campo é opcional)
        if (dto.cpf() != null && !dto.cpf().isBlank() && repository.existsByCpf(dto.cpf())) {
            throw new RegraNegocioException("Já existe um professor cadastrado com o CPF: " + dto.cpf());
        }

        Professor salvo = repository.save(mapper.toEntity(dto)); // INSERT
        return mapper.toResponse(salvo); // entity -> DTO
    }

    /** Busca professor por id. readOnly = true -> otimização de leitura. */
    @Transactional(readOnly = true)
    public ProfessorResponseDTO buscarPorId(Long id) {
        Professor professor = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor não encontrado: id " + id));
        return mapper.toResponse(professor);
    }

    /** Lista todos os professores. */
    @Transactional(readOnly = true)
    public List<ProfessorResponseDTO> listar() {
        return mapper.toResponseList(repository.findAll());
    }

    /**
     * Atualiza um professor.
     *
     * FLUXO:
     * 1. buscarEntidade -> carrega do banco ou 404
     * 2. existsByCpfAndIdNot -> rejeita se OUTRO professor usa o CPF
     * 3. mapper.updateEntity -> copia campos do DTO
     * 4. repository.save -> UPDATE
     */
    @Transactional
    public ProfessorResponseDTO atualizar(Long id, ProfessorRequestDTO dto) {
        Professor professor = buscarEntidade(id); // carrega ou lança 404

        if (dto.cpf() != null && !dto.cpf().isBlank()
                && repository.existsByCpfAndIdNot(dto.cpf(), id)) {
            throw new RegraNegocioException("Já existe um professor cadastrado com o CPF: " + dto.cpf());
        }

        mapper.updateEntity(professor, dto); // atualiza campos
        return mapper.toResponse(repository.save(professor)); // UPDATE + converte
    }

    /** Exclui um professor do banco. */
    @Transactional
    public void excluir(Long id) {
        Professor professor = buscarEntidade(id);
        repository.delete(professor); // DELETE
    }

    // ---------- método auxiliar ----------

    /**
     * Busca a entidade pelo id ou lança 404.
     * Centraliza o findById + orElseThrow pra não repetir.
     */
    private Professor buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor não encontrado: id " + id));
    }
}
