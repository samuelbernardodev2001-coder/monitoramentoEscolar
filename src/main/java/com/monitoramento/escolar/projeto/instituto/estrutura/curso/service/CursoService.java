package com.monitoramento.escolar.projeto.instituto.estrutura.curso.service;

import com.monitoramento.escolar.projeto.instituto.estrutura.curso.dto.CursoRequestDTO;
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.dto.CursoResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Interface do service de Curso — o "contrato" das operações.
 *
 * POR QUE INTERFACE?
 * - Separa a REGRA (o que o service faz) da IMPLEMENTAÇÃO (como faz).
 * - Permite trocar a implementação sem afetar quem usa (controller).
 * - Facilita testes: dá pra mockar a interface.
 *
 * QUEM IMPLEMENTA? -> CursoServiceImpl
 * QUEM USA?        -> CursoController
 *
 * Todos os métodos recebem/devolvem DTOs — nunca entidades.
 * Isso garante que a entidade não vaze pra camada web.
 */
public interface CursoService {

    /** Cria um novo curso. Valida nome duplicado antes de salvar. */
    CursoResponseDTO criar(CursoRequestDTO dto);

    /** Busca um curso pelo id, já com as séries. Lança 404 se não existir. */
    CursoResponseDTO buscarPorId(Long id);

    /** Lista todos os cursos com suas séries. */
    List<CursoResponseDTO> listar();

    /** Lista cursos paginado. */
    Page<CursoResponseDTO> listarPaginado(Pageable pageable);

    /** Atualiza um curso existente. */
    CursoResponseDTO atualizar(Long id, CursoRequestDTO dto);

    /** Exclui um curso — as séries vinculadas são removidas em cascata. */
    void excluir(Long id);
}
