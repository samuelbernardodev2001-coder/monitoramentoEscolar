package com.monitoramento.escolar.projeto.instituto.estrutura.curso.service;

import com.monitoramento.escolar.projeto.instituto.estrutura.curso.dto.SerieResponseDTO;

import java.util.List;

/**
 * Interface do service de Série — o "contrato" das operações.
 *
 * POR QUE INTERFACE?
 * - Separa a REGRA da IMPLEMENTAÇÃO.
 * - Facilita troca de implementação e testes com mock.
 *
 * QUEM IMPLEMENTA? -> SerieServiceImpl
 * QUEM USA?        -> SerieController (ou CursoController, se séries
 *                    forem gerenciadas dentro do curso)
 *
 * DIFERENÇA do CursoService:
 * - Série SEMPRE pertence a um curso -> os métodos de criação/listagem
 *   recebem cursoId, não um DTO com entidade.
 * - Isso evita que o cliente tente enviar um objeto Curso no JSON.
 */
public interface SerieService {

    /**
     * Cria uma série dentro de um curso.
     *
     * @param cursoId ID do curso dono da série (o service busca a entidade)
     * @param nome    Nome da série ("1º Ano", "2º Ano"...)
     */
    SerieResponseDTO criar(Long cursoId, String nome);

    /** Busca uma série pelo id. Lança 404 se não existir. */
    SerieResponseDTO buscarPorId(Long id);

    /** Lista todas as séries de um curso específico. */
    List<SerieResponseDTO> listarPorCurso(Long cursoId);

    /**
     * Atualiza uma série.
     *
     * @param id      ID da série a atualizar
     * @param cursoId Novo curso (permite "mover" a série de curso); null mantém o atual
     * @param nome    Novo nome
     */
    SerieResponseDTO atualizar(Long id, Long cursoId, String nome);

    /** Exclui uma série. */
    void excluir(Long id);
}
