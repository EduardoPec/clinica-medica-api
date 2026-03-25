package clinica.med.api.model.dto.response;

import clinica.med.api.model.Consulta;
import clinica.med.api.model.enums.MotivoCancelamento;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(name = "DTO Detalhes da Consulta", description = "DTO com detalhes da consulta")
public record DadosDetalhamentoConsulta(Long id, Long idMedico, Long idPaciente, LocalDateTime data, MotivoCancelamento motivoCancelamento) {

    public DadosDetalhamentoConsulta(Consulta consulta) {
        this(consulta.getId(), consulta.getMedico().getId(), consulta.getPaciente().getId(), consulta.getData(), consulta.getMotivoCancelamento());
    }
}
