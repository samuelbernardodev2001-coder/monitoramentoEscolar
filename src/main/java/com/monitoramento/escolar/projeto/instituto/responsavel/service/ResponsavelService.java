package com.monitoramento.escolar.projeto.instituto.responsavel.service;

import com.monitoramento.escolar.projeto.instituto.responsavel.dto.ResponsavelRequestDTO;
import com.monitoramento.escolar.projeto.instituto.responsavel.dto.ResponsavelResponseDTO;

import java.util.List;

/**
 * Interface do service de Responsavel — o "contrato" das operações.
 *
 * QUEM IMPLEMENTA? -> ResponsavelServiceImpl
 * QUEM USA?        -> ResponsavelController
 *
 * Todos os métodos recebem/devolvem DTOs — nunca entidades.
 */
public interface ResponsavelService {

    /** Cria um responsável. Valida CPF duplicado (se informado). */
    ResponsavelResponseDTO criar(ResponsavelRequestDTO dto);

    /** Busca um responsável pelo id. Lança 404 se não existir. */
    ResponsavelResponseDTO buscarPorId(Long id);

    /** Lista todos os responsáveis. */
    List<ResponsavelResponseDTO> listar();

    /** Atualiza um responsável existente. */
    ResponsavelResponseDTO atualizar(Long id, ResponsavelRequestDTO dto);

    /** Exclui um responsável. */
    void excluir(Long id);
}
