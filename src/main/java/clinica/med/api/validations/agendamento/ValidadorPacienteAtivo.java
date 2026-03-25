package clinica.med.api.validations.agendamento;

import clinica.med.api.exceptions.ValidacaoException;
import clinica.med.api.model.dto.request.DadosAgendamentoConsulta;
import clinica.med.api.repository.PacienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ValidadorPacienteAtivo implements ValidadorAgendamentoDeConsulta {

    @Autowired
    private PacienteRepository repository;

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var pacienteEstaAtivo = repository.findByAtivoById(dados.idPaciente());

        if (pacienteEstaAtivo == null) {
            throw new ValidacaoException("Paciente não encontrado!");
        }

        if (!pacienteEstaAtivo) {
            throw new ValidacaoException("Consulta não pode ser agendada com um paciente excluído ou inexistente!");
        }
    }
}
