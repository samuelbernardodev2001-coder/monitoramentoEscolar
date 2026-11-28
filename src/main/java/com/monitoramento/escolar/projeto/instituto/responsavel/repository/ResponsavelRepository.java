package com.monitoramento.escolar.projeto.instituto.responsavel.repository;

import com.monitoramento.escolar.projeto.instituto.responsavel.model.Responsavel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository de Responsavel — acesso ao banco (tabela "responsavel").
 *
 * extends JpaRepository<Responsavel, Long> já entrega de graça:
 * save, findById, findAll, delete, count etc.
 *
 * Os métodos abaixo são DERIVED QUERIES: o Spring Data gera o SQL
 * automaticamente a partir do nome do método.
 */
public interface ResponsavelRepository extends JpaRepository<Responsavel, Long> {

    /**
     * Verifica se já existe responsável com esse CPF.
     * Usado na criação pra rejeitar duplicata.
     */
    boolean existsByCpf(String cpf);

    /**
     * Mesma verificação, ignorando o próprio responsável (usado no UPDATE).
     */
    boolean existsByCpfAndIdNot(String cpf, Long id);

    /**
     * Busca responsável por CPF — útil pra consulta rápida.
     * Retorna Optional porque pode não existir.
     */
    Optional<Responsavel> findByCpf(String cpf);
}
