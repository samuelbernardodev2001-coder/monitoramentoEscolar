package com.monitoramento.escolar.projeto.instituto.professor.repository;

import com.monitoramento.escolar.projeto.instituto.professor.model.ProfessorDisciplina;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository de ProfessorDisciplina — acesso ao banco (tabela "professor_disciplina").
 *
 * extends JpaRepository<ProfessorDisciplina, Long> já entrega de graça:
 * save, findById, findAll, delete, count etc.
 *
 * Os métodos abaixo são DERIVED QUERIES: o Spring Data gera o SQL
 * automaticamente a partir do nome do método.
 */
public interface ProfessorDisciplinaRepository extends JpaRepository<ProfessorDisciplina, Long> {

    /**
     * Regra de unicidade: não pode existir dois vínculos iguais
     * (mesmo professor + mesmo turma-disciplina).
     */
    boolean existsByProfessorIdAndTurmaDisciplinaId(Long professorId, Long turmaDisciplinaId);

    /** Lista todas as disciplinas/turmas que um professor leciona. */
    List<ProfessorDisciplina> findByProfessorId(Long professorId);

    /** Lista todos os professores de um vínculo turma-disciplina. */
    List<ProfessorDisciplina> findByTurmaDisciplinaId(Long turmaDisciplinaId);
}
