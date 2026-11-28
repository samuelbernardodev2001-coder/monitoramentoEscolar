package com.monitoramento.escolar.projeto.instituto.ocorrencia.repository;

import com.monitoramento.escolar.projeto.instituto.ocorrencia.model.Ocorrencia;
import com.monitoramento.escolar.projeto.instituto.ocorrencia.model.TipoOcorrencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository de Ocorrencia — acesso ao banco (tabela "ocorrencia").
 *
 * extends JpaRepository<Ocorrencia, Long> já entrega de graça:
 * save, findById, findAll, delete, count etc.
 *
 * Os métodos abaixo são DERIVED QUERIES: o Spring Data gera o SQL
 * automaticamente a partir do nome do método.
 * Note que "MatriculaTurmaId" atravessa o relacionamento:
 * ocorrencia -> matricula -> turma.
 */
public interface OcorrenciaRepository extends JpaRepository<Ocorrencia, Long> {

    /** Lista todas as ocorrências de uma matrícula (histórico do aluno). */
    List<Ocorrencia> findByMatriculaId(Long matriculaId);

    /** Lista todas as ocorrências de um tipo específico (ex: só as GRAVE). */
    List<Ocorrencia> findByTipo(TipoOcorrencia tipo);

    /** Lista todas as ocorrências de uma data específica. */
    List<Ocorrencia> findByData(LocalDate data);

    /** Lista todas as ocorrências registradas por um professor. */
    List<Ocorrencia> findByProfessorId(Long professorId);

    /**
     * Lista ocorrências de uma turma.
     * Útil pra relatório disciplinar da turma.
     * Atravessa ocorrencia -> matricula -> turma.
     */
    List<Ocorrencia> findByMatriculaTurmaId(Long turmaId);
}
