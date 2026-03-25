package clinica.med.api.service;

import clinica.med.api.exceptions.ValidacaoException;
import clinica.med.api.model.Paciente;
import clinica.med.api.model.dto.request.DadosAtualizacaoPaciente;
import clinica.med.api.model.dto.request.DadosCadastroPaciente;
import clinica.med.api.model.dto.request.DadosListagemPaciente;
import clinica.med.api.model.dto.response.DadosDetalhamentoPaciente;
import clinica.med.api.repository.PacienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PacienteService {

    @Autowired
    private PacienteRepository repository;

    @Transactional
    public DadosDetalhamentoPaciente cadastrar(DadosCadastroPaciente dados) {
        var paciente = new Paciente(dados);
        repository.save(paciente);
        return new DadosDetalhamentoPaciente(paciente);
    }

    public Page<DadosListagemPaciente> listar(Pageable paginacao) {
        return repository.findAllByAtivoTrue(paginacao)
                .map(DadosListagemPaciente::new);
    }

    @Transactional
    public DadosDetalhamentoPaciente atualizar(DadosAtualizacaoPaciente dados) {
        var paciente = repository.findById(dados.id())
                .orElseThrow(() -> new ValidacaoException("Paciente não encontrado!"));
        paciente.atualizarInformacoes(dados);
        return new DadosDetalhamentoPaciente(paciente);
    }

    @Transactional
    public void excluir(Long id) {
        var paciente = repository.findById(id)
                .orElseThrow(() -> new ValidacaoException("Paciente não encontrado!"));
        paciente.inativar();
    }

    public DadosDetalhamentoPaciente detalhar(Long id) {
        var paciente = repository.findById(id)
                .orElseThrow(() -> new ValidacaoException("Paciente não encontrado!"));
        return new DadosDetalhamentoPaciente(paciente);
    }
}
