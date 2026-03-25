package clinica.med.api.service;

import clinica.med.api.exceptions.ValidacaoException;
import clinica.med.api.model.Medico;
import clinica.med.api.model.dto.request.DadosAtualizacaoMedico;
import clinica.med.api.model.dto.request.DadosCadastroMedico;
import clinica.med.api.model.dto.response.DadosDetalhamentoMedico;
import clinica.med.api.model.dto.request.DadosListagemMedico;
import clinica.med.api.repository.MedicoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MedicoService {

    @Autowired
    private MedicoRepository repository;

    @Transactional
    public DadosDetalhamentoMedico cadastrar(DadosCadastroMedico dados) {
        var medico = new Medico(dados);
        repository.save(medico);
        return new DadosDetalhamentoMedico(medico);
    }

    public Page<DadosListagemMedico> listar(Pageable paginacao) {
        return repository.findAllByAtivoTrue(paginacao)
                .map(DadosListagemMedico::new);
    }

    @Transactional
    public DadosDetalhamentoMedico atualizar(DadosAtualizacaoMedico dados) {
        var medico = repository.findById(dados.id())
                .orElseThrow(() -> new ValidacaoException("Médico não encontrado!"));
        medico.atualizarInformacoes(dados);
        return new DadosDetalhamentoMedico(medico);
    }

    @Transactional
    public void excluir(Long id) {
        var medico = repository.findById(id)
                .orElseThrow(() -> new ValidacaoException("Médico não encontrado!"));
        medico.inativar();
    }

    public DadosDetalhamentoMedico detalhar(Long id) {
        var medico = repository.findById(id)
                .orElseThrow(() -> new ValidacaoException("Médico não encontrado!"));
        return new DadosDetalhamentoMedico(medico);
    }
}
