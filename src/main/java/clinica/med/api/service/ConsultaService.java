package clinica.med.api.service;

import clinica.med.api.exceptions.ValidacaoException;
import clinica.med.api.model.Consulta;
import clinica.med.api.model.Medico;
import clinica.med.api.model.dto.request.DadosAgendamentoConsulta;
import clinica.med.api.model.dto.request.DadosCancelamentoConsulta;
import clinica.med.api.model.dto.response.DadosDetalhamentoConsulta;
import clinica.med.api.repository.ConsultaRepository;
import clinica.med.api.repository.MedicoRepository;
import clinica.med.api.repository.PacienteRepository;
import clinica.med.api.validations.agendamento.ValidadorAgendamentoDeConsulta;
import clinica.med.api.validations.cancelamento.ValidadorCancelamentoDeConsulta;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ConsultaService {

    @Autowired
    private ConsultaRepository consultaRepository;

    @Autowired
    private MedicoRepository medicoRepository;

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private List<ValidadorAgendamentoDeConsulta> validadoresAgendamento;

    @Autowired
    private List<ValidadorCancelamentoDeConsulta> validadoresCancelamento;

    @Transactional
    public DadosDetalhamentoConsulta agendar(DadosAgendamentoConsulta dados) {
        validadoresAgendamento.forEach(v -> v.validar(dados));

        Medico medico;
        if (dados.idMedico() != null) {
            medico = medicoRepository.findById(dados.idMedico())
                    .orElseThrow(() -> new ValidacaoException("Médico não encontrado!"));
        } else {
            medico = escolherMedico(dados);
        }

        var paciente = pacienteRepository.findById(dados.idPaciente())
                .orElseThrow(() -> new ValidacaoException("Paciente não encontrado!"));
        var consulta = new Consulta(null, medico, paciente, dados.data(), null);
        consultaRepository.save(consulta);

        return new DadosDetalhamentoConsulta(consulta);
    }

    @Transactional
    public void cancelar(DadosCancelamentoConsulta dados) {
        validadoresCancelamento.forEach(v -> v.validar(dados));

        var consulta = consultaRepository.findById(dados.idConsulta())
                .orElseThrow(() -> new ValidacaoException("Consulta não encontrada!"));

        consulta.cancelar(dados.motivo());
    }

    private Medico escolherMedico(DadosAgendamentoConsulta dados) {
        if (dados.especialidade() == null) {
            throw new ValidacaoException("Especialidade é obrigatória quando o médico não for escolhido!");
        }

        Pageable pageable = PageRequest.of(0, 1);
        Page<Medico> page = medicoRepository.escolherMedicoAleatorioLivreNaData(dados.especialidade(), dados.data(), pageable);

        return page.stream()
                .findFirst()
                .orElseThrow(() -> new ValidacaoException("Não há médicos disponiveis no momento!"));
    }
}
