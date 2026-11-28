package com.monitoramento.escolar.projeto.instituto.estrutura.curso.repository;

import com.monitoramento.escolar.projeto.instituto.estrutura.curso.model.Serie; // Entidade gerenciada por esse repository
import org.springframework.data.jpa.repository.JpaRepository; // CRUD automático do Spring Data

import java.util.List; // Retorno: lista de séries

/**
 * Repository (acesso a dados) da entidade Serie.
 *
 * Estende JpaRepository<Serie, Long> -> ganha save(), findById(), findAll(),
 * delete() etc. automaticamente, sem escrever código.
 *
 * QUEM USA? -> SerieService.
 */
public interface SerieRepository extends JpaRepository<Serie, Long> {

    /**
     * Busca todas as séries de um curso específico.
     *
     * COMO FUNCIONA? -> Derived Query do Spring Data:
     * o nome "findByCursoId" é interpretado como
     * "SELECT s FROM Serie s WHERE s.curso.id = ?"
     *
     * Detalhe importante: "CursoId" navega pelo relacionamento —
     * o Spring entende que é o campo 'id' do objeto 'curso' da Serie.
     * Equivale a filtrar pela coluna curso_id da tabela serie.
     *
     * PRA QUE? -> Listar as turmas/séries de um curso (ex: endpoint
     * GET /cursos/{id}/series ou dentro do service de curso).
     */
    List<Serie> findByCursoId(Long cursoId);
}
