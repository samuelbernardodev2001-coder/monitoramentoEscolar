package com.monitoramento.escolar.projeto.instituto.disciplina.repository;

import com.monitoramento.escolar.projeto.instituto.disciplina.model.TurmaDisciplina;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository de TurmaDisciplina — acesso ao banco (tabela "turma_disciplina").
 *
 * extends JpaRepository<TurmaDisciplina, Long> já entrega de graça:
 * save, findById, findAll, delete, count etc.
 *
 * Os métodos abaixo são DERIVED QUERIES: o Spring Data gera o SQL
 * automaticamente a partir do nome do método.
 */
public interface TurmaDisciplinaRepository extends JpaRepository<TurmaDisciplina, Long> {

    /**
     * Regra de unicidade: não pode existir dois vínculos iguais
     * (mesma turma + mesma disciplina).
     *
     * O service usa isso pra rejeitar duplicatas antes do INSERT.
     */
    boolean existsByTurmaIdAndDisciplinaId(Long turmaId, Long disciplinaId);

    /** Lista todos os vínculos de uma turma (suas disciplinas). */
    List<TurmaDisciplina> findByTurmaId(Long turmaId);

    /** Lista todos os vínculos de uma disciplina (turmas que a têm). */
    List<TurmaDisciplina> findByDisciplinaId(Long disciplinaId);
}
