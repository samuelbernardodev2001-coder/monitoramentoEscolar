package com.monitoramento.escolar.projeto.instituto.aluno.repository;

import com.monitoramento.escolar.projeto.instituto.aluno.model.Aluno;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository de Aluno — acesso ao banco (tabela "aluno").
 *
 * extends JpaRepository<Aluno, Long> já entrega de graça:
 * save, findById, findAll, delete, count etc.
 *
 * Os métodos abaixo são DERIVED QUERIES: o Spring Data gera o SQL
 * automaticamente a partir do nome do método.
 */
public interface AlunoRepository extends JpaRepository<Aluno, Long> {

    /**
     * Verifica se já existe aluno com esse CPF.
     * Usado na criação pra rejeitar duplicata.
     */
    boolean existsByCpf(String cpf);

    /**
     * Mesma verificação, ignorando o próprio aluno (usado no UPDATE).
     */
    boolean existsByCpfAndIdNot(String cpf, Long id);

    /**
     * Busca aluno por CPF — útil pra consulta rápida.
     * Retorna Optional porque pode não existir.
     */
    Optional<Aluno> findByCpf(String cpf);
}
