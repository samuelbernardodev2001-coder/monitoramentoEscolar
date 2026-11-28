package com.monitoramento.escolar.projeto.instituto.avaliacao.repository;

import com.monitoramento.escolar.projeto.instituto.avaliacao.model.Avaliacao;
import com.monitoramento.escolar.projeto.instituto.avaliacao.model.TipoAvaliacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository de Avaliacao — acesso ao banco (tabela "avaliacao").
 *
 * extends JpaRepository<Avaliacao, Long> já entrega de graça:
 * save, findById, findAll, delete, count etc.
 *
 * Os métodos abaixo são DERIVED QUERIES: o Spring Data gera o SQL
 * automaticamente a partir do nome do método.
 */
public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Long> {

    /**
     * Regra de unicidade: não pode existir duas avaliações com mesmo
     * título+tipo+data no mesmo vínculo turma-disciplina.
     */
    boolean existsByTituloAndTipoAndDataAndTurmaDisciplinaId(
            String titulo, TipoAvaliacao tipo, LocalDate data, Long turmaDisciplinaId);

    /**
     * Busca uma avaliação pela combinação título+tipo+data+vínculo.
     * Usado no update pra verificar se a duplicata é a própria entidade.
     */
    Optional<Avaliacao> findByTituloAndTipoAndDataAndTurmaDisciplinaId(
            String titulo, TipoAvaliacao tipo, LocalDate data, Long turmaDisciplinaId);

    /** Lista todas as avaliações de um vínculo turma-disciplina. */
    List<Avaliacao> findByTurmaDisciplinaId(Long turmaDisciplinaId);

    /** Lista todas as avaliações de uma disciplina (através dos vínculos). */
    List<Avaliacao> findByTurmaDisciplinaDisciplinaId(Long disciplinaId);
}
