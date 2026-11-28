package com.monitoramento.escolar.projeto.instituto.responsavel.service.impl;

import com.monitoramento.escolar.projeto.exceptions.RecursoNaoEncontradoException;
import com.monitoramento.escolar.projeto.exceptions.RegraNegocioException;
import com.monitoramento.escolar.projeto.instituto.aluno.model.Aluno;
import com.monitoramento.escolar.projeto.instituto.aluno.repository.AlunoRepository;
import com.monitoramento.escolar.projeto.instituto.responsavel.dto.AlunoResponsavelRequestDTO;
import com.monitoramento.escolar.projeto.instituto.responsavel.dto.AlunoResponsavelResponseDTO;
import com.monitoramento.escolar.projeto.instituto.responsavel.mapper.AlunoResponsavelMapper;
import com.monitoramento.escolar.projeto.instituto.responsavel.model.AlunoResponsavel;
import com.monitoramento.escolar.projeto.instituto.responsavel.model.Responsavel;
import com.monitoramento.escolar.projeto.instituto.responsavel.repository.AlunoResponsavelRepository;
import com.monitoramento.escolar.projeto.instituto.responsavel.repository.ResponsavelRepository;
import com.monitoramento.escolar.projeto.instituto.responsavel.service.AlunoResponsavelService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementação do AlunoResponsavelService — regra de negócio do vínculo.
 *
 * RESPONSABILIDADE:
 * - Receber AlunoResponsavelRequestDTO (com alunoId + responsavelId + parentesco)
 * - Resolver alunoId -> Aluno e responsavelId -> Responsavel no banco
 * - Validar unicidade: aluno + responsável não pode repetir
 * - Chamar mapper e repository
 * - Devolver AlunoResponsavelResponseDTO
 *
 * POR QUE 3 REPOSITORIES?
 * - AlunoResponsavelRepository -> CRUD do vínculo
 * - AlunoRepository           -> buscar o aluno
 * - ResponsavelRepository     -> buscar o responsável
 *
 * ANOTAÇÕES:
 * - @Service -> bean de negócio do Spring
 * - @RequiredArgsConstructor -> injeta os 4 campos 'final' via construtor
 */
@Service
@RequiredArgsConstructor
public class AlunoResponsavelServiceImpl implements AlunoResponsavelService {

    private final AlunoResponsavelRepository vinculoRepository; // CRUD do vínculo
    private final AlunoRepository alunoRepository;             // buscar o aluno
    private final ResponsavelRepository responsavelRepository; // buscar o responsável
    private final AlunoResponsavelMapper mapper;               // conversões DTO <-> Entity

    /**
     * Vincula um responsável a um aluno.
     *
     * FLUXO:
     * 1. buscarAluno + buscarResponsavel -> resolve os IDs (404 se não achar)
     * 2. existsByAlunoIdAndResponsavelId -> rejeita duplicata
     * 3. mapper.toEntity -> monta o vínculo com o parentesco
     * 4. repository.save -> INSERT
     * 5. mapper.toResponse -> entity vira DTO
     */
    @Override
    @Transactional
    public AlunoResponsavelResponseDTO criar(AlunoResponsavelRequestDTO dto) {
        Aluno aluno = buscarAluno(dto.alunoId());                 // 1a. resolve o aluno
        Responsavel responsavel = buscarResponsavel(dto.responsavelId()); // 1b. resolve o responsável

        // 2. Regra: mesmo aluno + mesmo responsável = duplicata
        if (vinculoRepository.existsByAlunoIdAndResponsavelId(dto.alunoId(), dto.responsavelId())) {
            throw new RegraNegocioException(
                    "Esse responsável já está vinculado a esse aluno");
        }

        AlunoResponsavel salvo = vinculoRepository.save(
                mapper.toEntity(dto, aluno, responsavel)); // 3+4
        return mapper.toResponse(salvo); // 5
    }

    /** Lista os responsáveis de um aluno. */
    @Transactional(readOnly = true)
    public List<AlunoResponsavelResponseDTO> listarPorAluno(Long alunoId) {
        return mapper.toResponseList(vinculoRepository.findByAlunoId(alunoId));
    }

    /** Lista os alunos de um responsável. */
    @Transactional(readOnly = true)
    public List<AlunoResponsavelResponseDTO> listarPorResponsavel(Long responsavelId) {
        return mapper.toResponseList(vinculoRepository.findByResponsavelId(responsavelId));
    }

    /** Remove um vínculo aluno-responsável do banco. */
    @Transactional
    public void excluir(Long id) {
        AlunoResponsavel vinculo = vinculoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Vínculo não encontrado: id " + id));
        vinculoRepository.delete(vinculo); // DELETE
    }

    // ---------- métodos auxiliares ----------

    /** Busca o Aluno pelo id ou lança 404. */
    private Aluno buscarAluno(Long alunoId) {
        return alunoRepository.findById(alunoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado: id " + alunoId));
    }

    /** Busca o Responsavel pelo id ou lança 404. */
    private Responsavel buscarResponsavel(Long responsavelId) {
        return responsavelRepository.findById(responsavelId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Responsável não encontrado: id " + responsavelId));
    }
}
