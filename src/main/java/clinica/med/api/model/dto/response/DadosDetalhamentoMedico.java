package clinica.med.api.model.dto.response;

import clinica.med.api.model.Endereco;
import clinica.med.api.model.Medico;
import clinica.med.api.model.enums.Especialidade;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "DTO Detalhes do Médico", description = "DTO com detalhes do médico")
public record DadosDetalhamentoMedico(Long id, String nome, String email, String crm, String telefone, Especialidade especialidade, Endereco endereco) {

    public DadosDetalhamentoMedico(Medico medico) {
        this(medico.getId(), medico.getNome(), medico.getEmail(), medico.getCrm(), medico.getTelefone(), medico.getEspecialidade(), medico.getEndereco());
    }
}
