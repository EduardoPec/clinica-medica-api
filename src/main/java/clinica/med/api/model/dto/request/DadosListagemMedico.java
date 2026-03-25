package clinica.med.api.model.dto.request;

import clinica.med.api.model.enums.Especialidade;
import clinica.med.api.model.Medico;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "DTO Listagem de Médico", description = "DTO para listagem de médico")
public record DadosListagemMedico(Long id, String nome, String email, String crm, Especialidade especialidade) {

    public DadosListagemMedico(Medico medico) {
        this(medico.getId(), medico.getNome(), medico.getEmail(), medico.getCrm(), medico.getEspecialidade());
    }
}
