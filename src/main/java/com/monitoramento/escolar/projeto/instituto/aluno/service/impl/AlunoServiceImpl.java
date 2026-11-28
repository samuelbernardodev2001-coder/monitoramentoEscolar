package com.monitoramento.escolar.projeto.instituto.aluno.service.impl;

import com.monitoramento.escolar.projeto.exceptions.RecursoNaoEncontradoException;
import com.monitoramento.escolar.projeto.exceptions.RegraNegocioException;
import com.monitoramento.escolar.projeto.instituto.aluno.dto.AlunoRequestDTO;
import com.monitoramento.escolar.projeto.instituto.aluno.dto.AlunoResponseDTO;
import com.monitoramento.escolar.projeto.instituto.aluno.mapper.AlunoMapper;
import com.monitoramento.escolar.projeto.instituto.aluno.model.Aluno;
import com.monitoramento.escolar.projeto.instituto.aluno.repository.AlunoRepository;
import com.monitoramento.escolar.projeto.instituto.aluno.service.AlunoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementação do AlunoService — regra de negócio de Aluno.
 *
 * RESPONSABILIDADE:
 * - Receber AlunoRequestDTO do controller
 * - Validar CPF duplicado (só quando informado — aluno menor pode não ter)
 * - Chamar mapper e repository
 * - Devolver AlunoResponseDTO
 *
 * ANOTAÇÕES:
 * - @Service -> bean de negócio do Spring
 * - @RequiredArgsConstructor -> injeta os 2 campos 'final' via construtor
 */
@Service
@RequiredArgsConstructor
public class AlunoServiceImpl implements AlunoService {

    private final AlunoRepository repository; // Acesso ao banco
    private final AlunoMapper mapper;         // Conversões DTO <-> Entity

    /**
     * Cria um aluno.
     *
     * FLUXO:
     * 1. existsByCpf -> rejeita CPF duplicado (se informado)
     * 2. mapper.toEntity -> DTO vira entidade
     * 3. repository.save -> INSERT
     * 4. mapper.toResponse -> entity vira DTO
     */
    @Override
    @Transactional
    public AlunoResponseDTO criar(AlunoRequestDTO dto) {
        // Só valida CPF se foi informado (campo é opcional)
        if (dto.cpf() != null && !dto.cpf().isBlank() && repository.existsByCpf(dto.cpf())) {
            throw new RegraNegocioException("Já existe um aluno cadastrado com o CPF: " + dto.cpf());
        }

        Aluno salvo = repository.save(mapper.toEntity(dto)); // INSERT
        return mapper.toResponse(salvo); // entity -> DTO
    }

    /** Busca aluno por id. readOnly = true -> otimização de leitura. */
    @Transactional(readOnly = true)
    public AlunoResponseDTO buscarPorId(Long id) {
        Aluno aluno = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado: id " + id));
        return mapper.toResponse(aluno);
    }

    /** Lista todos os alunos. */
    @Transactional(readOnly = true)
    public List<AlunoResponseDTO> listar() {
        return mapper.toResponseList(repository.findAll());
    }

    /**
     * Atualiza um aluno.
     *
     * FLUXO:
     * 1. buscarEntidade -> carrega do banco ou 404
     * 2. existsByCpfAndIdNot -> rejeita se OUTRO aluno usa o CPF
     * 3. mapper.updateEntity -> copia campos do DTO
     * 4. repository.save -> UPDATE
     */
    @Transactional
    public AlunoResponseDTO atualizar(Long id, AlunoRequestDTO dto) {
        Aluno aluno = buscarEntidade(id); // carrega ou lança 404

        if (dto.cpf() != null && !dto.cpf().isBlank()
                && repository.existsByCpfAndIdNot(dto.cpf(), id)) {
            throw new RegraNegocioException("Já existe um aluno cadastrado com o CPF: " + dto.cpf());
        }

        mapper.updateEntity(aluno, dto); // atualiza campos
        return mapper.toResponse(repository.save(aluno)); // UPDATE + converte
    }

    /** Exclui um aluno do banco. */
    @Transactional
    public void excluir(Long id) {
        Aluno aluno = buscarEntidade(id);
        repository.delete(aluno); // DELETE
    }

    // ---------- método auxiliar ----------

    /**
     * Busca a entidade pelo id ou lança 404.
     * Centraliza o findById + orElseThrow pra não repetir.
     */
    private Aluno buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado: id " + id));
    }
}
