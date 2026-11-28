package com.monitoramento.escolar.projeto.instituto.aluno.mapper;

import com.monitoramento.escolar.projeto.instituto.aluno.dto.AlunoRequestDTO;
import com.monitoramento.escolar.projeto.instituto.aluno.dto.AlunoResponseDTO;
import com.monitoramento.escolar.projeto.instituto.aluno.model.Aluno;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Mapper de Aluno — converte entre DTOs e a entidade.
 *
 * @Component -> Spring gerencia como bean, pode ser injetado.
 *
 * Como Aluno não tem relacionamentos, o mapper é direto:
 * DTO -> Entity e Entity -> DTO, sem parâmetros extras.
 */
@Component
public class AlunoMapper {

    /** DTO -> nova entidade Aluno (ainda sem id). */
    public Aluno toEntity(AlunoRequestDTO dto) {
        return Aluno.builder() // Lombok @Builder monta o objeto
                .nome(dto.nome())
                .dataNascimento(dto.dataNascimento())
                .cpf(dto.cpf())
                .email(dto.email())
                .telefone(dto.telefone())
                .build();
    }

    /** Atualiza uma entidade existente com os dados do DTO. */
    public void updateEntity(Aluno aluno, AlunoRequestDTO dto) {
        aluno.setNome(dto.nome());
        aluno.setDataNascimento(dto.dataNascimento());
        aluno.setCpf(dto.cpf());
        aluno.setEmail(dto.email());
        aluno.setTelefone(dto.telefone());
    }

    /** Entidade -> DTO de resposta. */
    public AlunoResponseDTO toResponse(Aluno aluno) {
        return new AlunoResponseDTO(aluno); // usa o construtor do record
    }

    /** Lista de entidades -> lista de DTOs. */
    public List<AlunoResponseDTO> toResponseList(List<Aluno> alunos) {
        return alunos.stream().map(this::toResponse).toList();
    }
}
