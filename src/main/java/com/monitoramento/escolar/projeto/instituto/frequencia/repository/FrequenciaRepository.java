package com.monitoramento.escolar.projeto.instituto.frequencia.repository;

import com.monitoramento.escolar.projeto.instituto.frequencia.model.Frequencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository de Frequencia — acesso ao banco (tabela "frequencia").
 *
 * extends JpaRepository<Frequencia, Long> já entrega de graça:
 * save, findById, findAll, delete, count etc.
 *
 * Os métodos abaixo são DERIVED QUERIES: o Spring Data gera o SQL
 * automaticamente a partir do nome do método.
 * Note que "MatriculaTurmaId" atravessa o relacionamento:
 * frequencia -> matricula -> turma.
 */
public interface FrequenciaRepository extends JpaRepository<Frequencia, Long> {

    /**
     * Regra de unicidade: não pode existir dois registros de frequência
     * pro mesmo aluno (matrícula) na mesma data.
     *
     * O service usa isso pra rejeitar duplicatas antes do INSERT.
     */
    boolean existsByMatriculaIdAndData(Long matriculaId, LocalDate data);

    /** Mesma regra, ignorando o próprio registro (usado no UPDATE). */
    boolean existsByMatriculaIdAndDataAndIdNot(Long matriculaId, LocalDate data, Long id);

    /** Lista todas as frequências de uma matrícula (histórico do aluno). */
    List<Frequencia> findByMatriculaId(Long matriculaId);

    /** Lista todas as frequências de uma data específica (chamada do dia). */
    List<Frequencia> findByData(LocalDate data);

    /**
     * Lista frequências de uma turma numa data específica.
     * Útil pra chamada: "quem faltou hoje na turma X".
     * Atravessa frequencia -> matricula -> turma.
     */
    List<Frequencia> findByMatriculaTurmaIdAndData(Long turmaId, LocalDate data);
}
