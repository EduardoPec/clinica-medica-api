package clinica.med.api.validations.cancelamento;

import clinica.med.api.exceptions.ValidacaoException;
import clinica.med.api.model.dto.request.DadosCancelamentoConsulta;
import clinica.med.api.repository.ConsultaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

@Component
public class ValidadorHorarioAntecedenciaDoCancelamento implements ValidadorCancelamentoDeConsulta {

    @Autowired
    private ConsultaRepository repository;

    @Override
    public void validar(DadosCancelamentoConsulta dados) {
        var dataConsulta = repository.findDataById(dados.idConsulta());

        if (dataConsulta == null) {
            throw new ValidacaoException("Consulta não encontrada!");
        }

        var agora = LocalDateTime.now();
        var diferencaEmHoras = Duration.between(agora, dataConsulta).toHours();

        if (diferencaEmHoras < 24) {
            throw new ValidacaoException("Consulta so pode ser cancelada com antecedência mínima de 24h!");
        }
    }
}
