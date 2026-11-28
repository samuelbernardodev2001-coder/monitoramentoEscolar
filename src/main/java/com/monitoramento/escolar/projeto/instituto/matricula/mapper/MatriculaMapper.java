package com.monitoramento.escolar.projeto.instituto.matricula.mapper;

import com.monitoramento.escolar.projeto.instituto.aluno.model.Aluno;
import com.monitoramento.escolar.projeto.instituto.estrutura.anoletivo.model.AnoLetivo;
import com.monitoramento.escolar.projeto.instituto.matricula.dto.MatriculaRequestDTO;
import com.monitoramento.escolar.projeto.instituto.matricula.dto.MatriculaResponseDTO;
import com.monitoramento.escolar.projeto.instituto.matricula.model.Matricula;
import com.monitoramento.escolar.projeto.instituto.turma.model.Turma;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * Mapper de Matricula — converte entre DTOs e a entidade.
 *
 * @Component -> Spring gerencia como bean, pode ser injetado.
 *
 * DIFERENÇA dos outros mappers:
 * - MatriculaRequestDTO tem IDs (alunoId, turmaId), não entidades.
 * - Então toEntity/updateEntity recebem as entidades Aluno, Turma e
 *   AnoLetivo já buscadas pelo service como parâmetros extras.
 */
@Component
public class MatriculaMapper {

    /**
     * DTO + entidades relacionadas -> nova Matricula (ainda sem id).
     * Chamado pelo service ANTES do repository.save().
     *
     * dataMatricula é setada automaticamente pra hoje (LocalDate.now()).
     */
    public Matricula toEntity(MatriculaRequestDTO dto, Aluno aluno, Turma turma, AnoLetivo anoLetivo) {
        return Matricula.builder() // Lombok @Builder monta o objeto
                .dataMatricula(LocalDate.now()) // data da matrícula = hoje
                .status(dto.status())
                .aluno(aluno)         // vínculo com o aluno
                .turma(turma)         // vínculo com a turma
                .anoLetivo(anoLetivo) // vínculo com o ano letivo
                .build();
    }

    /**
     * Atualiza uma Matricula existente com os dados do DTO.
     * Recebe as entidades já resolvidas pelo service.
     */
    public void updateEntity(Matricula matricula, MatriculaRequestDTO dto, Aluno aluno, Turma turma, AnoLetivo anoLetivo) {
        matricula.setStatus(dto.status());
        matricula.setAluno(aluno);
        matricula.setTurma(turma);
        matricula.setAnoLetivo(anoLetivo);
    }

    /** Entidade -> DTO de resposta. */
    public MatriculaResponseDTO toResponse(Matricula matricula) {
        return new MatriculaResponseDTO(matricula); // usa o construtor do record
    }

    /** Lista de entidades -> lista de DTOs. */
    public List<MatriculaResponseDTO> toResponseList(List<Matricula> matriculas) {
        return matriculas.stream().map(this::toResponse).toList();
    }
}
