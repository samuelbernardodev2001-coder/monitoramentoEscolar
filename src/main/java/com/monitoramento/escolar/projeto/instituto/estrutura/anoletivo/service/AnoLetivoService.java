package com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.service;

import com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.dto.AnoLetivoRequestDTO;
import com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.dto.AnoLetivoResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Interface do service de Ano Letivo — o "contrato" das operações.
 *
 * POR QUE INTERFACE?
 * - Separa a REGRA (o que o service faz) da IMPLEMENTAÇÃO (como faz).
 * - Permite trocar a implementação sem afetar quem usa (controller).
 * - Facilita testes: dá pra mockar a interface.
 *
 * QUEM IMPLEMENTA? -> AnoLetivoServiceImpl
 * QUEM USA?        -> AnoLetivoController
 *
 * Todos os métodos recebem/devolvem DTOs — nunca entidades.
 * Isso garante que a entidade não vaze pra camada web.
 */
public interface AnoLetivoService {

    /** Cria um novo ano letivo. Valida datas, duplicidade e regra do ativo único. */
    AnoLetivoResponseDTO criar(AnoLetivoRequestDTO dto);

    /** Busca um ano letivo pelo id. Lança RecursoNaoEncontradoException se não existir. */
    AnoLetivoResponseDTO buscarPorId(Long id);

    /** Busca o ano letivo atualmente ativo (o "vigente"). */
    AnoLetivoResponseDTO buscarAtivo();

    /** Lista todos os anos letivos (sem paginação). */
    List<AnoLetivoResponseDTO> listar();

    /** Lista anos letivos paginado (10 por página, ordenado por ano). */
    Page<AnoLetivoResponseDTO> listarPaginado(Pageable pageable);

    /** Atualiza um ano letivo existente. */
    AnoLetivoResponseDTO atualizar(Long id, AnoLetivoRequestDTO dto);

    /** Ativa um ano letivo — desativa todos os outros automaticamente. */
    AnoLetivoResponseDTO ativar(Long id);

    /** Desativa um ano letivo. */
    AnoLetivoResponseDTO desativar(Long id);

    /** Exclui um ano letivo — só permite se estiver desativado. */
    void excluir(Long id);
}