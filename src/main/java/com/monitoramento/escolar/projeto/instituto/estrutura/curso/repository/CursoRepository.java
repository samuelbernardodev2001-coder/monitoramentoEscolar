package com.monitoramento.escolar.projeto.instituto.estrutura.curso.repository;

import com.monitoramento.escolar.projeto.instituto.estrutura.curso.model.Curso; // Entidade que esse repository manipula
import org.springframework.data.jpa.repository.JpaRepository; // Interface base do Spring Data: já traz save, findById, findAll, delete etc. de graça
import org.springframework.data.jpa.repository.Query;        // Anotação pra escrever queries JPQL customizadas

import java.util.List; // Retorno das consultas que trazem vários cursos

/**
 * Repository (camada de acesso a dados) da entidade Curso.
 *
 * POR QUE REPOSITORY?
 * - É a "ponte" entre o service e o banco de dados.
 * - Estende JpaRepository<Curso, Long>: o Spring gera automaticamente a
 *   implementação (CRUD completo) em runtime — você NÃO implementa nada.
 * - <Curso, Long> = entidade gerenciada + tipo do ID (Long).
 *
 * QUEM USA? -> CursoService (injeta via @Autowired ou construtor).
 */
public interface CursoRepository extends JpaRepository<Curso, Long> {

    /**
     * Verifica se já existe um curso com esse nome.
     *
     * COMO FUNCIONA? -> "Derived Query": o Spring Data interpreta o nome do método
     * e gera o SQL sozinho: SELECT COUNT(*) FROM curso WHERE nome = ?
     * Retorna true se existir, false se não.
     *
     * PRA QUE? -> Validar nome duplicado antes de salvar (no service).
     */
    boolean existsByNome(String nome);

    /**
     * Verifica se existe curso com esse nome EXCETO o que tem esse id.
     * Usado na ATUALIZAÇÃO: você quer saber se OUTRO curso já usa o nome,
     * sem contar o próprio curso sendo editado.
     *
     * "AndIdNot" = "e o id NÃO seja esse".
     */
    boolean existsByNomeAndIdNot(String nome, Long id);

    /**
     * Busca TODOS os cursos JÁ COM as séries carregadas (JOIN FETCH).
     *
     * POR QUE @Query? -> O método findAll() padrão do JpaRepository NÃO traz
     * as séries junto — ele traz só o curso, e 'series' fica "lazy"
     * (carregado sob demanda, fora de transação = LazyInitializationException).
     *
     * O que a query faz:
     * - "SELECT c FROM Curso c" -> seleciona a entidade Curso com alias 'c'
     * - "LEFT JOIN FETCH c.series" -> faz JOIN na lista de séries E já carrega
     *   os dados delas na mesma consulta (sem N+1, sem lazy loading)
     * - LEFT JOIN (não INNER) -> cursos SEM séries também aparecem, com lista vazia
     *
     * QUEM USA? -> Service, quando for montar CursoResponseDTO (que precisa das séries).
     */
    @Query("SELECT c FROM Curso c LEFT JOIN FETCH c.series")
    List<Curso> findAllWithSeries();
}
