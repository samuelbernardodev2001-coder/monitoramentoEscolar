package com.monitoramento.escolar.projeto.instituto.professor.repository;

import com.monitoramento.escolar.projeto.instituto.professor.model.Professor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository de Professor — acesso ao banco (tabela "professor").
 *
 * extends JpaRepository<Professor, Long> já entrega de graça:
 * save, findById, findAll, delete, count etc.
 *
 * Os métodos abaixo são DERIVED QUERIES: o Spring Data gera o SQL
 * automaticamente a partir do nome do método.
 */
public interface ProfessorRepository extends JpaRepository<Professor, Long> {

    /**
     * Verifica se já existe professor com esse CPF.
     * Usado na criação pra rejeitar duplicata.
     */
    boolean existsByCpf(String cpf);

    /**
     * Mesma verificação, ignorando o próprio professor (usado no UPDATE).
     */
    boolean existsByCpfAndIdNot(String cpf, Long id);

    /**
     * Busca professor por CPF — útil pra login ou consulta rápida.
     * Retorna Optional porque pode não existir.
     */
    Optional<Professor> findByCpf(String cpf);
}
