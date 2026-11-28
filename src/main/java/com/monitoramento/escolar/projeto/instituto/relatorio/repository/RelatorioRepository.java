package com.monitoramento.escolar.projeto.instituto.relatorio.repository;

import com.monitoramento.escolar.projeto.instituto.relatorio.model.Relatorio;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.StatusRelatorio;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.TipoRelatorio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository de Relatorio — acesso ao banco (tabela "relatorio").
 *
 * extends JpaRepository<Relatorio, Long> já entrega de graça:
 * save, findById, findAll, delete, count etc.
 *
 * Os métodos abaixo são DERIVED QUERIES: o Spring Data gera o SQL
 * automaticamente a partir do nome do método.
 */
public interface RelatorioRepository extends JpaRepository<Relatorio, Long> {

    /** Lista todos os relatórios de um aluno. */
    List<Relatorio> findByAlunoId(Long alunoId);

    /** Lista todos os relatórios de um tipo (ex: só DESEMPENHO). */
    List<Relatorio> findByTipo(TipoRelatorio tipo);

    /** Lista todos os relatórios com um status (ex: só ENVIADO). */
    List<Relatorio> findByStatus(StatusRelatorio status);

    /** Lista relatórios de um aluno filtrados por status. */
    List<Relatorio> findByAlunoIdAndStatus(Long alunoId, StatusRelatorio status);

    /** Lista relatórios gerados por um professor. */
    List<Relatorio> findByProfessorId(Long professorId);

    /** Lista relatórios que atendem a uma solicitação. */
    List<Relatorio> findBySolicitacaoId(Long solicitacaoId);
}
