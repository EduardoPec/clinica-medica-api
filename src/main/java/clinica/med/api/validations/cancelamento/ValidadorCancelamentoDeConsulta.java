package clinica.med.api.validations.cancelamento;

import clinica.med.api.model.dto.request.DadosCancelamentoConsulta;

public interface ValidadorCancelamentoDeConsulta {

    void validar(DadosCancelamentoConsulta dados);
}
