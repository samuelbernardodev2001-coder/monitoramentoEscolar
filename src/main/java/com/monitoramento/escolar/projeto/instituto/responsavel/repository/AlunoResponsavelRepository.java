package com.monitoramento.escolar.projeto.instituto.responsavel.repository;

import com.monitoramento.escolar.projeto.instituto.responsavel.model.AlunoResponsavel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository de AlunoResponsavel — acesso ao banco (tabela "aluno_responsavel").
 *
 * extends JpaRepository<AlunoResponsavel, Long> já entrega de graça:
 * save, findById, findAll, delete, count etc.
 *
 * Os métodos abaixo são DERIVED QUERIES: o Spring Data gera o SQL
 * automaticamente a partir do nome do método.
 */
public interface AlunoResponsavelRepository extends JpaRepository<AlunoResponsavel, Long> {

    /**
     * Regra de unicidade: não pode existir dois vínculos iguais
     * (mesmo aluno + mesmo responsável).
     */
    boolean existsByAlunoIdAndResponsavelId(Long alunoId, Long responsavelId);

    /** Lista todos os responsáveis de um aluno. */
    List<AlunoResponsavel> findByAlunoId(Long alunoId);

    /** Lista todos os alunos de um responsável. */
    List<AlunoResponsavel> findByResponsavelId(Long responsavelId);
}
