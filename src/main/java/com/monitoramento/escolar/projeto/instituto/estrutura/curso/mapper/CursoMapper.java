package com.monitoramento.escolar.projeto.instituto.estrutura.curso.mapper;

import com.monitoramento.escolar.projeto.instituto.estrutura.curso.dto.CursoRequestDTO;  // DTO de entrada (o que o cliente envia)
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.dto.CursoResponseDTO; // DTO de saída (o que devolvemos pro cliente)
import com.monitoramento.escolar.projeto.instituto.estrutura.curso.model.Curso;          // Entidade JPA (o que vai pro banco)
import org.springframework.stereotype.Component; // Anotação Spring: registra como bean no container (pode ser injetado nos services)

import java.util.List; // Pra converter listas de entidades em listas de DTOs

/**
 * Mapper da entidade Curso.
 *
 * POR QUE MAPPER?
 * - Converte entre 3 "formatos" do mesmo dado:
 *     DTO Request -> Entity  (entrada do cliente vira objeto pro banco)
 *     Entity -> DTO Response (dado do banco vira JSON pro cliente)
 * - Sem ele, o service misturaria regra de negócio com cópia de campos.
 *
 * POR QUE @Component?
 * - O Spring cria UMA instância e injeta onde precisar (ex: CursoService).
 * - Não guarda estado entre chamadas, então instância única é segura.
 */
@Component
public class CursoMapper {


    /**
     * Converte DTO de entrada -> nova entidade Curso.
     * QUEM CHAMA? -> CursoService, na CRIAÇÃO (POST).
     * Cria objeto vazio, copia nome/descricao. NÃO copia id (banco gera)
     * nem series (tratado separadamente). Retorna pronta pro save().
     */
    public Curso toEntity(CursoRequestDTO cursoRequestDTO) {
        Curso curso = new Curso();              // Instancia entidade vazia
        curso.setNome(cursoRequestDTO.nome());  // Copia nome do DTO
        curso.setDescricao(cursoRequestDTO.descricao()); // Copia descrição
        return curso;                           // Pronta pra repository.save()
    }

    /**
     * Atualiza entidade Curso EXISTENTE com dados do DTO.
     * QUEM CHAMA? -> CursoService, na ATUALIZAÇÃO (PUT/PATCH).
     * DIFERENTE do toEntity: recebe a entidade já carregada do banco
     * e só troca os campos do request (preserva id e series).
     */
    public void updateEntity(Curso curso, CursoRequestDTO dto){

        curso.setNome(dto.nome());          // Atualiza nome
        curso.setDescricao(dto.descricao()); // Atualiza descrição
    }

    /**
     * Converte entidade Curso -> DTO de resposta.
     * QUEM CHAMA? -> CursoService (create/update/findById) e toResponseList.
     * Delega pro construtor CursoResponseDTO(Curso), que já converte as séries.
     */
    public CursoResponseDTO toResponse (Curso curso){
        return new CursoResponseDTO(curso);
    }

    /**
     * Converte LISTA de entidades -> lista de DTOs.
     * QUEM CHAMA? -> CursoService, ao listar todos os cursos (GET).
     * stream() + map(this::toResponse) aplica a conversão em cada item;
     * ::toResponse é referência ao método (equivale a c -> toResponse(c)).
     */
    public List<CursoResponseDTO> toResponseList(List<Curso> cursos) {
        return cursos.stream().map(this::toResponse).toList();
    }
}
