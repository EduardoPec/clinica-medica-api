package clinica.med.api.validations.agendamento;

import clinica.med.api.model.dto.request.DadosAgendamentoConsulta;

public interface ValidadorAgendamentoDeConsulta {

    void validar(DadosAgendamentoConsulta dados);
}
