package com.monitoramento.escolar.projeto.instituto.avaliacao.repository;

import com.monitoramento.escolar.projeto.instituto.avaliacao.model.Nota;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository de Nota — acesso ao banco (tabela "nota").
 *
 * extends JpaRepository<Nota, Long> já entrega de graça:
 * save, findById, findAll, delete, count etc.
 *
 * Os métodos abaixo são DERIVED QUERIES: o Spring Data gera o SQL
 * automaticamente a partir do nome do método.
 */
public interface NotaRepository extends JpaRepository<Nota, Long> {

    /**
     * Regra de unicidade: não pode existir duas notas do mesmo aluno
     * (matrícula) na mesma avaliação.
     */
    boolean existsByMatriculaIdAndAvaliacaoId(Long matriculaId, Long avaliacaoId);

    /** Mesma regra, ignorando a própria nota (usado no UPDATE). */
    boolean existsByMatriculaIdAndAvaliacaoIdAndIdNot(Long matriculaId, Long avaliacaoId, Long id);

    /** Lista todas as notas de uma matrícula (boletim do aluno). */
    List<Nota> findByMatriculaId(Long matriculaId);

    /** Lista todas as notas de uma avaliação (quem tirou o quê). */
    List<Nota> findByAvaliacaoId(Long avaliacaoId);
}
