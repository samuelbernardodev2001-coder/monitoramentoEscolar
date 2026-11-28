package com.monitoramento.escolar.projeto.instituto.turma.repository;

import com.monitoramento.escolar.projeto.instituto.estrutura.turno.Turno;
import com.monitoramento.escolar.projeto.instituto.turma.model.Turma;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository de Turma — acesso ao banco (tabela "turma").
 *
 * extends JpaRepository<Turma, Long> já entrega de graça:
 * save, findById, findAll, delete, count etc.
 *
 * Os métodos abaixo são DERIVED QUERIES: o Spring Data gera o SQL
 * automaticamente a partir do nome do método.
 */
public interface TurmaRepository extends JpaRepository<Turma, Long> {

    /**
     * Regra de unicidade: não pode existir duas turmas com a mesma
     * combinação série + turno + ano letivo.
     *
     * O service usa isso pra rejeitar duplicatas antes do INSERT.
     */
    boolean existsBySerieIdAndTurnoAndAnoLetivoId(Long serieId, Turno turno, Long anoLetivoId);

    /** Mesma regra, ignorando a própria turma (usado no UPDATE). */
    boolean existsBySerieIdAndTurnoAndAnoLetivoIdAndIdNot(Long serieId, Turno turno, Long anoLetivoId, Long id);

    /** Lista todas as turmas de uma série específica. */
    List<Turma> findBySerieId(Long serieId);

    /** Lista todas as turmas de um ano letivo específico. */
    List<Turma> findByAnoLetivoId(Long anoLetivoId);
}
