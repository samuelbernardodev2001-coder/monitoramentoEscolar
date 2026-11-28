package com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.repository;

import com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.model.AnoLetivo; // Entidade gerenciada
import org.springframework.data.jpa.repository.JpaRepository; // CRUD automático do Spring Data

import java.util.List;   // Retorno de consultas com vários resultados
import java.util.Optional; // Retorno de consulta que pode não encontrar nada (evita null)

/**
 * Repository (acesso a dados) da entidade AnoLetivo.
 *
 * Estende JpaRepository<AnoLetivo, Long> -> ganha save(), findById(),
 * findAll(), delete() etc. automaticamente, sem implementar nada.
 *
 * QUEM USA? -> AnoLetivoServiceImpl.
 */
public interface AnoLetivoRepository extends JpaRepository<AnoLetivo, Long> {

    /**
     * Verifica se já existe ano letivo com esse nome de ano.
     * Derived Query: o Spring gera "SELECT COUNT(*) FROM ano_letivo WHERE ano = ?".
     * PRA QUE? -> Validar duplicidade antes de criar (no service).
     */
    boolean existsByAno(String ano);

    /**
     * Verifica se existe ano com esse nome EXCETO o de determinado id.
     * Usado na ATUALIZAÇÃO: checa se OUTRO registro já usa o ano,
     * sem contar o próprio que está sendo editado.
     */
    boolean existsByAnoAndIdNot(String ano, Long id);

    /**
     * Lista TODOS os anos letivos ativos.
     * Derived Query: "WHERE ativo = true".
     * PRA QUE? -> Usado por desativarOutros() no service pra garantir
     * que só exista um ativo por vez.
     */
    List<AnoLetivo> findAllByAtivoTrue();

    /**
     * Retorna O PRIMEIRO ano letivo ativo encontrado.
     *
     * POR QUE Optional? -> Pode não existir nenhum ativo; Optional evita
     * retornar null e força o caller a tratar o caso (orElseThrow no service).
     *
     * "First" -> se por bug houver mais de um ativo, pega só um.
     * PRA QUE? -> Endpoint "buscar ano letivo vigente".
     */
    Optional<AnoLetivo> findFirstByAtivoTrue();
}
