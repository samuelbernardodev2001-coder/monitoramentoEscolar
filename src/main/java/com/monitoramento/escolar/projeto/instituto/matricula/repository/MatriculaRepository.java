package com.monitoramento.escolar.projeto.instituto.matricula.repository;

import com.monitoramento.escolar.projeto.instituto.matricula.model.Matricula;
import com.monitoramento.escolar.projeto.instituto.matricula.model.StatusMatricula;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository de Matricula — acesso ao banco (tabela "matricula").
 *
 * extends JpaRepository<Matricula, Long> já entrega de graça:
 * save, findById, findAll, delete, count etc.
 *
 * Os métodos abaixo são DERIVED QUERIES: o Spring Data gera o SQL
 * automaticamente a partir do nome do método.
 */
public interface MatriculaRepository extends JpaRepository<Matricula, Long> {

    /**
     * Regra de unicidade: não pode existir duas matrículas com o
     * mesmo status do mesmo aluno na mesma turma.
     *
     * O service usa isso pra rejeitar duplicatas antes do INSERT.
     * Ex: aluno não pode ter duas matrículas ATIVAS na mesma turma.
     */
    boolean existsByAlunoIdAndTurmaIdAndStatus(Long alunoId, Long turmaId, StatusMatricula status);

    /** Mesma regra, ignorando a própria matrícula (usado no UPDATE). */
    boolean existsByAlunoIdAndTurmaIdAndStatusAndIdNot(Long alunoId, Long turmaId, StatusMatricula status, Long id);

    /** Lista todas as matrículas de um aluno. */
    List<Matricula> findByAlunoId(Long alunoId);

    /** Lista todas as matrículas de uma turma. */
    List<Matricula> findByTurmaId(Long turmaId);

    /** Lista todas as matrículas de um ano letivo. */
    List<Matricula> findByAnoLetivoId(Long anoLetivoId);

    /** Lista todas as matrículas ATIVAS de uma turma. */
    List<Matricula> findByTurmaIdAndStatus(Long turmaId, StatusMatricula status);
}
