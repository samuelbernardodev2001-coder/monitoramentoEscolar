package com.monitoramento.escolar.projeto.instituto.relatorio.repository;

import com.monitoramento.escolar.projeto.instituto.relatorio.model.SolicitacaoRelatorio;
import com.monitoramento.escolar.projeto.instituto.relatorio.model.StatusSolicitacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository de SolicitacaoRelatorio — acesso ao banco (tabela "solicitacao_relatorio").
 *
 * extends JpaRepository<SolicitacaoRelatorio, Long> já entrega de graça:
 * save, findById, findAll, delete, count etc.
 *
 * Os métodos abaixo são DERIVED QUERIES: o Spring Data gera o SQL
 * automaticamente a partir do nome do método.
 */
public interface SolicitacaoRelatorioRepository extends JpaRepository<SolicitacaoRelatorio, Long> {

    /** Lista todas as solicitações de um responsável. */
    List<SolicitacaoRelatorio> findByResponsavelId(Long responsavelId);

    /** Lista todas as solicitações de um aluno. */
    List<SolicitacaoRelatorio> findByAlunoId(Long alunoId);

    /** Lista todas as solicitações com um status (ex: só PENDENTE). */
    List<SolicitacaoRelatorio> findByStatus(StatusSolicitacao status);

    /** Lista solicitações pendentes de um responsável. */
    List<SolicitacaoRelatorio> findByResponsavelIdAndStatus(Long responsavelId, StatusSolicitacao status);
}
