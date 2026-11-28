package com.monitoramento.escolar.projeto.instituto.disciplina.repository;

import com.monitoramento.escolar.projeto.instituto.disciplina.model.Disciplina;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository de Disciplina — acesso ao banco (tabela "disciplina").
 *
 * extends JpaRepository<Disciplina, Long> já entrega de graça:
 * save, findById, findAll, delete, count etc.
 *
 * Os métodos abaixo são DERIVED QUERIES: o Spring Data gera o SQL
 * automaticamente a partir do nome do método.
 */
public interface DisciplinaRepository extends JpaRepository<Disciplina, Long> {

    /**
     * Regra de unicidade: não pode existir duas disciplinas com o
     * mesmo nome DENTRO da mesma série.
     * ("Matemática" pode existir no 1º e no 2º ano, mas não duas vezes no 1º)
     *
     * O service usa isso pra rejeitar duplicatas antes do INSERT.
     */
    boolean existsByNomeAndSerieId(String nome, Long serieId);

    /** Mesma regra, ignorando a própria disciplina (usado no UPDATE). */
    boolean existsByNomeAndSerieIdAndIdNot(String nome, Long serieId, Long id);

    /** Lista todas as disciplinas de uma série específica. */
    List<Disciplina> findBySerieId(Long serieId);
}
